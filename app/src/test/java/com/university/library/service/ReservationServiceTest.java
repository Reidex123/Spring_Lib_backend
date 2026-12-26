package com.university.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.university.library.config.LibraryProperties;
import com.university.library.domain.Book;
import com.university.library.domain.Reservation;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.domain.enums.Role;
import com.university.library.dto.ReservationDtos.ReservationDto;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.repository.BookRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock private ReservationRepository reservationRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private AuditService auditService;

    private ReservationService reservationService;
    private User user;
    private Book book;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                reservationRepository, userRepository, bookRepository, new LibraryProperties(), auditService
        );
        user = new User("Maya Patel", "maya.patel@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "id", 1L);
        book = new Book();
        ReflectionTestUtils.setField(book, "id", 5L);
        book.setTitle("Introduction to Algorithms");
        book.setAuthor("CLRS");
        book.setCategory("Algorithms");
    }

    @Test
    void createReservationAssignsNextQueuePosition() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));
        when(reservationRepository.existsByUserIdAndBookIdAndStatusIn(any(), any(), any())).thenReturn(false);
        when(reservationRepository.countByBookIdAndStatusIn(any(), any())).thenReturn(3L);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            ReflectionTestUtils.setField(r, "id", 50L);
            return r;
        });

        ReservationDto dto = reservationService.createReservation(1L, 5L);
        assertThat(dto.queuePosition()).isEqualTo(4);
        assertThat(dto.status()).isEqualTo(ReservationStatus.WAITING);
    }

    @Test
    void duplicateActiveReservationThrowsConflict() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(5L)).thenReturn(Optional.of(book));
        when(reservationRepository.existsByUserIdAndBookIdAndStatusIn(any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> reservationService.createReservation(1L, 5L))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void cancelReservationReindexesRemainingQueue() {
        Reservation target = new Reservation();
        ReflectionTestUtils.setField(target, "id", 10L);
        target.setUser(user);
        target.setBook(book);
        target.setStatus(ReservationStatus.WAITING);
        target.setQueuePosition(1);

        Reservation second = new Reservation();
        second.setQueuePosition(2);
        second.setStatus(ReservationStatus.WAITING);
        Reservation third = new Reservation();
        third.setQueuePosition(3);
        third.setStatus(ReservationStatus.WAITING);

        when(reservationRepository.findById(10L)).thenReturn(Optional.of(target));
        when(reservationRepository.findByBookIdAndStatusInOrderByQueuePositionAscIdAsc(any(), any()))
                .thenReturn(List.of(second, third));

        reservationService.cancelReservation(1L, 10L);
        assertThat(target.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(second.getQueuePosition()).isEqualTo(1);
        assertThat(third.getQueuePosition()).isEqualTo(2);
    }

    @Test
    void cancelReservationRejectsNonOwner() {
        User other = new User("Other", "other@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(other, "id", 99L);
        Reservation r = new Reservation();
        r.setUser(other);
        r.setBook(book);
        r.setStatus(ReservationStatus.WAITING);
        when(reservationRepository.findById(11L)).thenReturn(Optional.of(r));

        assertThatThrownBy(() -> reservationService.cancelReservation(1L, 11L))
                .isInstanceOf(ForbiddenException.class);
    }
}
