package com.university.library.repository;

import com.university.library.domain.BookCopy;
import com.university.library.domain.enums.CopyStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {
    List<BookCopy> findByBookIdOrderByBarcodeAsc(Long bookId);
    Optional<BookCopy> findFirstByBookIdAndStatusOrderByBarcodeAsc(Long bookId, CopyStatus status);
    Optional<BookCopy> findByBarcodeIgnoreCase(String barcode);
    boolean existsByBarcodeIgnoreCase(String barcode);
    long countByBookId(Long bookId);
    long countByBookIdAndStatus(Long bookId, CopyStatus status);
}
