package com.university.library.repository;

import com.university.library.domain.Reservation;
import com.university.library.domain.enums.ReservationStatus;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserIdOrderByReservedDateDescIdDesc(Long userId);
    List<Reservation> findByBookIdAndStatusInOrderByQueuePositionAscIdAsc(Long bookId, Collection<ReservationStatus> statuses);
    Optional<Reservation> findFirstByBookIdAndStatusOrderByQueuePositionAscIdAsc(Long bookId, ReservationStatus status);
    boolean existsByUserIdAndBookIdAndStatusIn(Long userId, Long bookId, Collection<ReservationStatus> statuses);
    long countByBookIdAndStatusIn(Long bookId, Collection<ReservationStatus> statuses);
}
