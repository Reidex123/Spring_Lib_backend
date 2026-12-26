package com.university.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.university.library.config.LibraryProperties;
import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.Loan;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.LoanStatus;
import com.university.library.domain.enums.Role;
import com.university.library.dto.LoanDtos.LoanDto;
import com.university.library.exception.BadRequestException;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock private LoanRepository loanRepository;
    @Mock private UserRepository userRepository;
    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository copyRepository;
    @Mock private FineRepository fineRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private AuditService auditService;

    private LoanService loanService;
    private User user;
    private Book book;

    @BeforeEach
    void setUp() {
        loanService = new LoanService(
                loanRepository, userRepository, bookRepository, copyRepository,
                fineRepository, reservationRepository, new LibraryProperties(), auditService
        );
        user = new User("Daniel Wu", "daniel.wu@university.edu", "hash", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(user, "id", 10L);
        book = new Book();
        ReflectionTestUtils.setField(book, "id", 20L);
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setCategory("Software Engineering");
        book.setLoanPeriodDays(14);
    }

    @Test
    void requestLoanBlockedWhenUserHasUnpaidFines() {
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(20L)).thenReturn(Optional.of(book));
        when(fineRepository.countByUserIdAndStatus(10L, FineStatus.UNPAID)).thenReturn(2L);

        assertThatThrownBy(() -> loanService.requestLoan(10L, 20L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Unpaid fines pause");
    }

    @Test
    void requestLoanReservesAvailableCopy() {
        BookCopy copy = new BookCopy(book, "LIB-CC-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "Stacks");
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(20L)).thenReturn(Optional.of(book));
        when(fineRepository.countByUserIdAndStatus(10L, FineStatus.UNPAID)).thenReturn(0L);
        when(loanRepository.existsByUserIdAndBookIdAndStatusIn(any(), any(), any())).thenReturn(false);
        when(copyRepository.findFirstByBookIdAndStatusOrderByBarcodeAsc(20L, CopyStatus.ON_SHELF))
                .thenReturn(Optional.of(copy));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan l = inv.getArgument(0);
            ReflectionTestUtils.setField(l, "id", 100L);
            return l;
        });

        LoanDto dto = loanService.requestLoan(10L, 20L);
        assertThat(dto.status()).isEqualTo(LoanStatus.REQUESTED);
        assertThat(dto.copyBarcode()).isEqualTo("LIB-CC-001");
        assertThat(copy.getStatus()).isEqualTo(CopyStatus.RESERVED);
    }

    @Test
    void renewLoanEnforcesOwnershipAndOverdueRules() {
        Loan otherUsersLoan = new Loan();
        User someoneElse = new User("Other", "other@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(someoneElse, "id", 999L);
        otherUsersLoan.setUser(someoneElse);
        otherUsersLoan.setBook(book);
        otherUsersLoan.setStatus(LoanStatus.ACTIVE);
        when(loanRepository.findById(5L)).thenReturn(Optional.of(otherUsersLoan));

        assertThatThrownBy(() -> loanService.renewLoan(10L, 5L))
                .isInstanceOf(ForbiddenException.class);

        Loan overdue = new Loan();
        overdue.setUser(user);
        overdue.setBook(book);
        overdue.setStatus(LoanStatus.OVERDUE);
        overdue.setDueDate(LocalDate.now().minusDays(2));
        when(loanRepository.findById(6L)).thenReturn(Optional.of(overdue));

        assertThatThrownBy(() -> loanService.renewLoan(10L, 6L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Overdue");
    }

    @Test
    void renewLoanExtendsDueDateWhenEligible() {
        LocalDate initialDue = LocalDate.now().plusDays(3);
        Loan active = new Loan();
        ReflectionTestUtils.setField(active, "id", 7L);
        active.setUser(user);
        active.setBook(book);
        active.setStatus(LoanStatus.ACTIVE);
        active.setDueDate(initialDue);
        active.setRenewCount(0);

        when(loanRepository.findById(7L)).thenReturn(Optional.of(active));
        when(fineRepository.countByUserIdAndStatus(10L, FineStatus.UNPAID)).thenReturn(0L);
        when(reservationRepository.countByBookIdAndStatusIn(any(), any())).thenReturn(0L);
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanDto renewed = loanService.renewLoan(10L, 7L);
        assertThat(renewed.dueDate()).isEqualTo(initialDue.plusDays(14));
        assertThat(renewed.renewCount()).isEqualTo(1);
    }
}
