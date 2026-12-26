package com.university.library.repository;

import com.university.library.domain.Fine;
import com.university.library.domain.enums.FineStatus;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FineRepository extends JpaRepository<Fine, Long> {
    List<Fine> findByUserIdOrderByIssuedDateDescIdDesc(Long userId);
    List<Fine> findByUserIdAndStatusOrderByIssuedDateAscIdAsc(Long userId, FineStatus status);
    long countByUserIdAndStatus(Long userId, FineStatus status);

    @Query("SELECT COALESCE(SUM(f.amount), 0) FROM Fine f WHERE f.user.id = :userId AND f.status = :status")
    BigDecimal sumAmountByUserIdAndStatus(@Param("userId") Long userId, @Param("status") FineStatus status);
}
