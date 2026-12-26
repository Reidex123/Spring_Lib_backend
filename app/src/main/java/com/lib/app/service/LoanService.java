package com.university.library.service;

import com.university.library.config.LibraryProperties;
import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.Loan;
import com.university.library.domain.User;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.LoanStatus;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.dto.LoanDtos.LoanDto;
import com.university.library.exception.BadRequestException;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final List<LoanStatus> OPEN_LOAN_STATUSES =
            List.of(LoanStatus.REQUESTED, LoanStatus.ACTIVE, LoanStatus.OVERDUE);

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final LibraryProperties libraryProperties;
    private final AuditService auditService;

    public LoanService(
            LoanRepository loanRepository,
            UserRepository userRepository,
            BookRepository bookRepository,
            BookCopyRepository copyRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            LibraryProperties libraryProperties,
            AuditService auditService
    ) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.libraryProperties = libraryProperties;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<LoanDto> getMyLoans(Long userId) {
        return loanRepository.findByUserIdOrderByRequestedDateDescIdDesc(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public LoanDto requestLoan(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found."));

        if (fineRepository.countByUserIdAndStatus(userId, FineStatus.UNPAID) > 0) {
            throw new ConflictException("Unpaid fines pause new loan requests. Please settle your balance first.");
        }
        if (loanRepository.existsByUserIdAndBookIdAndStatusIn(userId, bookId, OPEN_LOAN_STATUSES)) {
            throw new ConflictException("You already have an active or pending request for this title.");
        }

        BookCopy availableCopy = copyRepository
                .findFirstByBookIdAndStatusOrderByBarcodeAsc(bookId, CopyStatus.ON_SHELF)
                .orElseThrow(() -> new ConflictException(
                        "No copies are currently on the shelf. Please place a reservation to join the queue."));

        availableCopy.setStatus(CopyStatus.RESERVED);
        copyRepository.save(availableCopy);

        LocalDate today = LocalDate.now();
        Loan loan = new Loan();
        loan.setUser(user);
        loan.setBook(book);
        loan.setCopy(availableCopy);
        loan.setStatus(LoanStatus.REQUESTED);
        loan.setRequestedDate(today);
        loan.setPickupDeadline(today.plusDays(libraryProperties.getPickupWindowDays()));
        loan.setRenewCount(0);
        loan = loanRepository.save(loan);

        auditService.record(user.getEmail(), "LOAN_REQUEST", "loan:" + loan.getId(), "SUCCESS",
                "Requested '" + book.getTitle() + "' (copy " + availableCopy.getBarcode() + ")");
        return toDto(loan);
    }

    @Transactional
    public LoanDto renewLoan(Long userId, Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan record not found."));

        if (!loan.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only renew your own loans.");
        }
        if (loan.getStatus() == LoanStatus.OVERDUE) {
            throw new BadRequestException("Overdue loans cannot be renewed online. Please return the item.");
        }
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new BadRequestException("Only active loans can be renewed.");
        }
        if (fineRepository.countByUserIdAndStatus(userId, FineStatus.UNPAID) > 0) {
            throw new ConflictException("Please clear your unpaid fines before renewing loans.");
        }
        if (loan.getRenewCount() >= libraryProperties.getMaxRenewals()) {
            throw new ConflictException("Maximum renewal limit (" + libraryProperties.getMaxRenewals() + ") reached.");
        }
        boolean hasQueue = reservationRepository.countByBookIdAndStatusIn(
                loan.getBook().getId(), List.of(ReservationStatus.WAITING)) > 0;
        if (hasQueue) {
            throw new ConflictException("This title has waiting reservations and cannot be renewed.");
        }

        int extension = loan.getBook().getLoanPeriodDays() != null
                ? loan.getBook().getLoanPeriodDays()
                : libraryProperties.getLoanPeriodDays();
        loan.setDueDate(loan.getDueDate().plusDays(extension));
        loan.setRenewCount(loan.getRenewCount() + 1);
        loan = loanRepository.save(loan);

        auditService.record(loan.getUser().getEmail(), "LOAN_RENEW", "loan:" + loan.getId(), "SUCCESS",
                "Extended due date to " + loan.getDueDate());
        return toDto(loan);
    }

    @Transactional
    public void cancelLoanRequest(Long userId, Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan request not found."));
        if (!loan.getUser().getId().equals(userId)) {
            throw new ForbiddenException("You can only cancel your own loan requests.");
        }
        if (loan.getStatus() != LoanStatus.REQUESTED) {
            throw new BadRequestException("Only pending pickup requests can be cancelled.");
        }
        loan.setStatus(LoanStatus.CANCELLED);
        if (loan.getCopy() != null && loan.getCopy().getStatus() == CopyStatus.RESERVED) {
            BookCopy copy = loan.getCopy();
            copy.setStatus(CopyStatus.ON_SHELF);
            copyRepository.save(copy);
        }
        loanRepository.save(loan);
        auditService.record(loan.getUser().getEmail(), "LOAN_CANCEL", "loan:" + loan.getId(), "SUCCESS",
                "Cancelled pending pickup request");
    }

    public LoanDto toDto(Loan loan) {
        int maxRenewals = libraryProperties.getMaxRenewals();
        boolean canRenew = loan.getStatus() == LoanStatus.ACTIVE && loan.getRenewCount() < maxRenewals;
        return new LoanDto(
                loan.getId(),
                loan.getUser().getId(),
                loan.getUser().getFullName(),
                loan.getUser().getEmail(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBook().getAuthor(),
                loan.getBook().getCategory(),
                loan.getCopy() == null ? null : loan.getCopy().getBarcode(),
                loan.getStatus(),
                loan.getRequestedDate(),
                loan.getPickupDeadline(),
                loan.getBorrowedDate(),
                loan.getDueDate(),
                loan.getReturnedDate(),
                loan.getRenewCount(),
                maxRenewals,
                canRenew,
                loan.getReminderSentDate()
        );
    }
}
