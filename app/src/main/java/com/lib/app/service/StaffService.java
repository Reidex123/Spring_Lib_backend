package com.university.library.service;

import com.university.library.config.LibraryProperties;
import com.university.library.domain.BookCopy;
import com.university.library.domain.Fine;
import com.university.library.domain.Loan;
import com.university.library.domain.Reservation;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.LoanStatus;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.dto.LoanDtos.LoanDto;
import com.university.library.dto.StaffDtos.ReminderResultDto;
import com.university.library.dto.StaffDtos.StaffDashboardDto;
import com.university.library.exception.BadRequestException;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StaffService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final FineRepository fineRepository;
    private final ReservationRepository reservationRepository;
    private final LoanService loanService;
    private final LibraryProperties libraryProperties;
    private final AuditService auditService;

    public StaffService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            BookCopyRepository copyRepository,
            FineRepository fineRepository,
            ReservationRepository reservationRepository,
            LoanService loanService,
            LibraryProperties libraryProperties,
            AuditService auditService
    ) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.fineRepository = fineRepository;
        this.reservationRepository = reservationRepository;
        this.loanService = loanService;
        this.libraryProperties = libraryProperties;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public StaffDashboardDto getDashboard() {
        LocalDate today = LocalDate.now();
        List<LoanDto> pendingPickups = loanRepository
                .findByStatusOrderByRequestedDateAscIdAsc(LoanStatus.REQUESTED).stream()
                .map(loanService::toDto)
                .toList();
        List<LoanDto> overdueLoans = loanRepository
                .findByStatusOrderByRequestedDateAscIdAsc(LoanStatus.OVERDUE).stream()
                .map(loanService::toDto)
                .toList();
        List<LoanDto> dueTodayLoans = loanRepository
                .findByStatusInOrderByDueDateAscIdAsc(List.of(LoanStatus.ACTIVE)).stream()
                .filter(l -> today.equals(l.getDueDate()))
                .map(loanService::toDto)
                .toList();

        return new StaffDashboardDto(
                pendingPickups.size(),
                dueTodayLoans.size(),
                overdueLoans.size(),
                loanRepository.countByStatus(LoanStatus.ACTIVE),
                bookRepository.count(),
                copyRepository.count(),
                pendingPickups,
                overdueLoans,
                dueTodayLoans
        );
    }

    @Transactional(readOnly = true)
    public List<LoanDto> getAllLoans(LoanStatus statusFilter) {
        List<Loan> loans = (statusFilter == null)
                ? loanRepository.findAllByOrderByRequestedDateDescIdDesc()
                : loanRepository.findByStatusOrderByRequestedDateAscIdAsc(statusFilter);
        return loans.stream().map(loanService::toDto).toList();
    }

    @Transactional
    public LoanDto confirmPickup(Long loanId, String staffEmail) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan request not found."));
        if (loan.getStatus() != LoanStatus.REQUESTED) {
            throw new BadRequestException("Only REQUESTED loans can be confirmed for pickup.");
        }

        BookCopy copy = loan.getCopy();
        if (copy == null) {
            copy = copyRepository
                    .findFirstByBookIdAndStatusOrderByBarcodeAsc(loan.getBook().getId(), CopyStatus.ON_SHELF)
                    .orElseThrow(() -> new ConflictException("No physical copy is currently on the shelf to fulfill this pickup."));
            loan.setCopy(copy);
        }

        copy.setStatus(CopyStatus.ON_LOAN);
        copyRepository.save(copy);

        LocalDate today = LocalDate.now();
        int period = loan.getBook().getLoanPeriodDays() != null
                ? loan.getBook().getLoanPeriodDays()
                : libraryProperties.getLoanPeriodDays();
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setBorrowedDate(today);
        loan.setDueDate(today.plusDays(period));
        loan = loanRepository.save(loan);

        auditService.record(staffEmail, "STAFF_CONFIRM_PICKUP", "loan:" + loan.getId(), "SUCCESS",
                "Confirmed pickup for " + loan.getUser().getEmail() + ", copy " + copy.getBarcode());
        return loanService.toDto(loan);
    }

    @Transactional
    public LoanDto processReturn(Long loanId, String staffEmail) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan record not found."));
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.OVERDUE) {
            throw new BadRequestException("Only ACTIVE or OVERDUE loans can be returned.");
        }

        LocalDate today = LocalDate.now();
        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnedDate(today);
        loan = loanRepository.save(loan);

        // Calculate overdue fine if returned past due date
        if (loan.getDueDate() != null && today.isAfter(loan.getDueDate())) {
            long daysLate = ChronoUnit.DAYS.between(loan.getDueDate(), today);
            BigDecimal fineAmount = libraryProperties.getDailyOverdueFine()
                    .multiply(BigDecimal.valueOf(daysLate));
            Fine fine = new Fine();
            fine.setUser(loan.getUser());
            fine.setBook(loan.getBook());
            fine.setLoan(loan);
            fine.setReason("Overdue return (" + daysLate + " day(s) late)");
            fine.setAmount(fineAmount);
            fine.setStatus(FineStatus.UNPAID);
            fine.setIssuedDate(today);
            fineRepository.save(fine);
        }

        // Release copy or promote next waiting reservation
        BookCopy copy = loan.getCopy();
        if (copy != null) {
            Reservation nextWaiting = reservationRepository
                    .findFirstByBookIdAndStatusOrderByQueuePositionAscIdAsc(
                            loan.getBook().getId(), ReservationStatus.WAITING)
                    .orElse(null);

            if (nextWaiting != null) {
                copy.setStatus(CopyStatus.RESERVED);
                nextWaiting.setStatus(ReservationStatus.READY_FOR_PICKUP);
                nextWaiting.setExpiryDate(today.plusDays(libraryProperties.getPickupWindowDays()));
                reservationRepository.save(nextWaiting);
            } else {
                copy.setStatus(CopyStatus.ON_SHELF);
            }
            copyRepository.save(copy);
        }

        auditService.record(staffEmail, "STAFF_PROCESS_RETURN", "loan:" + loan.getId(), "SUCCESS",
                "Processed return of '" + loan.getBook().getTitle() + "'");
        return loanService.toDto(loan);
    }

    @Transactional
    public ReminderResultDto sendOverdueReminder(Long loanId, String staffEmail) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan record not found."));
        if (loan.getStatus() != LoanStatus.OVERDUE && loan.getStatus() != LoanStatus.ACTIVE) {
            throw new BadRequestException("Reminders can only be sent for active or overdue loans.");
        }
        loan.setReminderSentDate(LocalDate.now());
        loanRepository.save(loan);
        auditService.record(staffEmail, "STAFF_REMINDER", "loan:" + loan.getId(), "SUCCESS",
                "Sent reminder to " + loan.getUser().getEmail());
        return new ReminderResultDto(
                loan.getId(),
                loan.getUser().getEmail(),
                "Reminder logged for " + loan.getUser().getFullName() + " (" + loan.getBook().getTitle() + ")."
        );
    }
}
