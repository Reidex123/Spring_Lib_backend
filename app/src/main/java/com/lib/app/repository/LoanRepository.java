package com.university.library.repository;

import com.university.library.domain.Loan;
import com.university.library.domain.enums.LoanStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByUserIdOrderByRequestedDateDescIdDesc(Long userId);
    List<Loan> findByStatusOrderByRequestedDateAscIdAsc(LoanStatus status);
    List<Loan> findByStatusInOrderByDueDateAscIdAsc(Collection<LoanStatus> statuses);
    List<Loan> findAllByOrderByRequestedDateDescIdDesc();
    long countByUserIdAndStatusIn(Long userId, Collection<LoanStatus> statuses);
    boolean existsByUserIdAndBookIdAndStatusIn(Long userId, Long bookId, Collection<LoanStatus> statuses);
    long countByStatus(LoanStatus status);
    long countByStatusAndDueDate(LoanStatus status, LocalDate dueDate);
}
