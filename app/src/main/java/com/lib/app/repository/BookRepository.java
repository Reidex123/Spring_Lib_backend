package com.university.library.repository;

import com.university.library.domain.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByIsbn(String isbn);
    boolean existsByIsbn(String isbn);

    @Query("""
            SELECT DISTINCT b FROM Book b
            WHERE (:category IS NULL OR :category = '' OR LOWER(b.category) = LOWER(:category))
              AND (:query IS NULL OR :query = ''
                   OR LOWER(b.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.author) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY b.title ASC
            """)
    List<Book> searchBooks(@Param("query") String query, @Param("category") String category);

    @Query("SELECT DISTINCT b.category FROM Book b ORDER BY b.category ASC")
    List<String> findDistinctCategories();
}
