package com.university.library.service;

import com.university.library.config.LibraryProperties;
import com.university.library.domain.Book;
import com.university.library.domain.Reservation;
import com.university.library.domain.User;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.dto.ReservationDtos.ReservationDto;
import com.university.library.exception.BadRequestException;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.BookRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservationService {

    private static final List<ReservationStatus> ACTIVE_STATES =
            List.of(ReservationStatus.WAITING, ReservationStatus.READY_FOR_PICKUP);

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final LibraryProperties libraryProperties;
    private final AuditService auditService;

    public ReservationService(
            ReservationRepository reservationRepository,
            UserRepository userRepository,
            BookRepository bookRepository,
            LibraryProperties libraryProperties,
            AuditService auditService
    ) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.libraryProperties = libraryProperties;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getMyReservations(Long userId) {
        return reservationRepository.findByUserIdOrderByReservedDateDescIdDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public ReservationDto createReservation(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found."));

        if (reservationRepository.existsByUserIdAndBookIdAndStatusIn(userId, bookId, ACTIVE_STATES)) {
            throw new ConflictException("You already have an active reservation for this title.");
        }

        int queuePos = (int) reservationRepository.countByBookIdAndStatusIn(bookId, ACTIVE_STATES) + 1;
        LocalDate today = LocalDate.now();

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setStatus(ReservationStatus.WAITING);
        reservation.setQueuePosition(queuePos);
        reservation.setReservedDate(today);
        reservation.setExpiryDate(today.plusDays(libraryProperties.getReservationExpiryDays()));
        reservation = reservationRepository.save(reservation);

        auditService.record(user.getEmail(), "RESERVATION_CREATE", "reservation:" + reservation.getId(), "SUCCESS",
                "Reserved '" + book.getTitle() + "' at queue #" + queuePos);
        return toDto(reservation);
    }

    @Transactional
    public void cancelReservation(Long userId, Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found."));
        if (!reservation.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only cancel your own reservations.");
        }
        if (!ACTIVE_STATES.contains(reservation.getStatus())) {
            throw new BadRequestException("This reservation can no longer be cancelled.");
        }

        Long bookId = reservation.getBook().getId();
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservation.setQueuePosition(0);
        reservationRepository.save(reservation);

        // Re-index active queue positions cleanly starting at 1
        List<Reservation> remaining = reservationRepository
                .findByBookIdAndStatusInOrderByQueuePositionAscIdAsc(bookId, ACTIVE_STATES);
        for (int i = 0; i < remaining.size(); i++) {
            Reservation r = remaining.get(i);
            r.setQueuePosition(i + 1);
            reservationRepository.save(r);
        }

        auditService.record(reservation.getUser().getEmail(), "RESERVATION_CANCEL",
                "reservation:" + reservationId, "SUCCESS", "Cancelled reservation and re-indexed queue");
    }

    public ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getBook().getId(),
                r.getBook().getTitle(),
                r.getBook().getAuthor(),
                r.getBook().getCategory(),
                r.getStatus(),
                r.getQueuePosition(),
                r.getReservedDate(),
                r.getExpiryDate()
        );
    }
}
