package com.university.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.university.library.domain.Book;
import com.university.library.domain.Fine;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.Role;
import com.university.library.dto.FineDtos.PaymentResultDto;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ForbiddenException;
import com.university.library.repository.FineRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class FineServiceTest {

    @Mock private FineRepository fineRepository;
    @Mock private AuditService auditService;

    @InjectMocks private FineService fineService;

    private Fine buildFine(Long id, User owner, String amount, FineStatus status) {
        Book book = new Book();
        ReflectionTestUtils.setField(book, "id", 1L);
        book.setTitle("Clean Code");
        Fine f = new Fine();
        ReflectionTestUtils.setField(f, "id", id);
        f.setUser(owner);
        f.setBook(book);
        f.setAmount(new BigDecimal(amount));
        f.setStatus(status);
        f.setReason("Overdue return");
        return f;
    }

    @Test
    void payAllSettlesUnpaidFinesAndClearsPauseFlag() {
        User u = new User("Maya", "maya@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(u, "id", 1L);
        Fine f1 = buildFine(1L, u, "12.00", FineStatus.UNPAID);
        Fine f2 = buildFine(2L, u, "8.00", FineStatus.UNPAID);

        when(fineRepository.findByUserIdAndStatusOrderByIssuedDateAscIdAsc(1L, FineStatus.UNPAID))
                .thenReturn(List.of(f1, f2));
        when(fineRepository.save(any(Fine.class))).thenAnswer(inv -> inv.getArgument(0));

        PaymentResultDto res = fineService.payAllUnpaidFines(1L, "maya@university.edu");
        assertThat(res.paidCount()).isEqualTo(2);
        assertThat(res.amountPaid()).isEqualByComparingTo("20.00");
        assertThat(res.borrowingPaused()).isFalse();
        assertThat(f1.getStatus()).isEqualTo(FineStatus.PAID);
        assertThat(f2.getStatus()).isEqualTo(FineStatus.PAID);
    }

    @Test
    void payFinePreventsCrossUserAccessAndDoublePayment() {
        User owner = new User("Maya", "maya@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE);
        ReflectionTestUtils.setField(owner, "id", 1L);
        Fine unpaid = buildFine(1L, owner, "12.00", FineStatus.UNPAID);
        when(fineRepository.findById(1L)).thenReturn(Optional.of(unpaid));

        assertThatThrownBy(() -> fineService.payFine(2L, 1L, "other@university.edu"))
                .isInstanceOf(ForbiddenException.class);

        unpaid.setStatus(FineStatus.PAID);
        assertThatThrownBy(() -> fineService.payFine(1L, 1L, "maya@university.edu"))
                .isInstanceOf(ConflictException.class);
    }
}
