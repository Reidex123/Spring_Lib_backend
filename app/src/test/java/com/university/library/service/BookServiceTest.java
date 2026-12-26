package com.university.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.dto.BookDtos.BookCopyDto;
import com.university.library.dto.BookDtos.BookDetailDto;
import com.university.library.dto.BookDtos.BookRequest;
import com.university.library.dto.BookDtos.CreateCopyRequest;
import com.university.library.exception.ConflictException;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.ReservationRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock private BookRepository bookRepository;
    @Mock private BookCopyRepository copyRepository;
    @Mock private ReservationRepository reservationRepository;
    @Mock private AuditService auditService;

    @InjectMocks private BookService bookService;

    private BookRequest sampleRequest(String isbn) {
        return new BookRequest(
                "Clean Code", "Handbook", "Robert C. Martin", isbn, "Software Engineering",
                "1st edition", "Prentice Hall", 2008, "Foreword", "QA76", "#1E4D3B",
                "Main Library", 14, "Description", "Quote"
        );
    }

    @Test
    void createBookSucceedsWhenIsbnIsUnique() {
        when(bookRepository.existsByIsbn("978-0132350884")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            ReflectionTestUtils.setField(b, "id", 1L);
            return b;
        });
        when(copyRepository.findByBookIdOrderByBarcodeAsc(1L)).thenReturn(List.of());
        when(reservationRepository.countByBookIdAndStatusIn(any(), any())).thenReturn(0L);

        BookDetailDto created = bookService.createBook(sampleRequest("978-0132350884"), "admin@university.edu");
        assertThat(created.title()).isEqualTo("Clean Code");
        assertThat(created.isbn()).isEqualTo("978-0132350884");
        verify(auditService).record(any(), any(), any(), any(), any());
    }

    @Test
    void createBookThrowsConflictOnDuplicateIsbn() {
        when(bookRepository.existsByIsbn("978-0132350884")).thenReturn(true);
        assertThatThrownBy(() -> bookService.createBook(sampleRequest("978-0132350884"), "admin@university.edu"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void addCopyNormalizesBarcodeAndSaves() {
        Book book = new Book();
        ReflectionTestUtils.setField(book, "id", 1L);
        book.setTitle("Clean Code");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(copyRepository.existsByBarcodeIgnoreCase("LIB-CC-010")).thenReturn(false);
        when(copyRepository.save(any(BookCopy.class))).thenAnswer(inv -> {
            BookCopy c = inv.getArgument(0);
            ReflectionTestUtils.setField(c, "id", 99L);
            return c;
        });

        BookCopyDto dto = bookService.addCopy(
                1L,
                new CreateCopyRequest("lib-cc-010", CopyCondition.EXCELLENT, null, "Floor 2"),
                "staff@university.edu"
        );
        assertThat(dto.barcode()).isEqualTo("LIB-CC-010");
        assertThat(dto.status()).isEqualTo(CopyStatus.ON_SHELF);
    }

    @Test
    void deleteCopyBlocksCopyCurrentlyOnLoan() {
        Book book = new Book();
        BookCopy copy = new BookCopy(book, "LIB-CC-002", CopyStatus.ON_LOAN, CopyCondition.GOOD, "Stacks");
        ReflectionTestUtils.setField(copy, "id", 2L);
        when(copyRepository.findById(2L)).thenReturn(Optional.of(copy));

        assertThatThrownBy(() -> bookService.deleteCopy(2L, "admin@university.edu"))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("currently on loan");
    }
}
