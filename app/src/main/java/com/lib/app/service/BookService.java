package com.university.library.service;

import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.ReservationStatus;
import com.university.library.dto.BookDtos.BookCopyDto;
import com.university.library.dto.BookDtos.BookDetailDto;
import com.university.library.dto.BookDtos.BookRequest;
import com.university.library.dto.BookDtos.BookSummaryDto;
import com.university.library.dto.BookDtos.CreateCopyRequest;
import com.university.library.dto.BookDtos.UpdateCopyRequest;
import com.university.library.exception.ConflictException;
import com.university.library.exception.ResourceNotFoundException;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.ReservationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private static final List<ReservationStatus> ACTIVE_RESERVATION_STATES =
            List.of(ReservationStatus.WAITING, ReservationStatus.READY_FOR_PICKUP);

    private final BookRepository bookRepository;
    private final BookCopyRepository copyRepository;
    private final ReservationRepository reservationRepository;
    private final AuditService auditService;

    public BookService(
            BookRepository bookRepository,
            BookCopyRepository copyRepository,
            ReservationRepository reservationRepository,
            AuditService auditService
    ) {
        this.bookRepository = bookRepository;
        this.copyRepository = copyRepository;
        this.reservationRepository = reservationRepository;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<BookSummaryDto> searchBooks(String query, String category) {
        String q = (query == null) ? "" : query.trim();
        String c = (category == null || category.equalsIgnoreCase("all")) ? "" : category.trim();
        return bookRepository.searchBooks(q, c).stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return bookRepository.findDistinctCategories();
    }

    @Transactional(readOnly = true)
    public BookDetailDto getBookDetail(Long id) {
        Book book = findBookOrThrow(id);
        return toDetailDto(book);
    }

    @Transactional(readOnly = true)
    public List<BookCopyDto> getCopiesForBook(Long bookId) {
        findBookOrThrow(bookId);
        return copyRepository.findByBookIdOrderByBarcodeAsc(bookId).stream()
                .map(this::toCopyDto)
                .toList();
    }

    @Transactional
    public BookDetailDto createBook(BookRequest request, String actorEmail) {
        if (bookRepository.existsByIsbn(request.isbn().trim())) {
            throw new ConflictException("A book with ISBN " + request.isbn().trim() + " already exists.");
        }
        Book book = new Book();
        applyBookFields(book, request);
        book = bookRepository.save(book);
        auditService.record(actorEmail, "BOOK_CREATE", "book:" + book.getId(), "SUCCESS",
                "Created title '" + book.getTitle() + "' (" + book.getIsbn() + ")");
        return toDetailDto(book);
    }

    @Transactional
    public BookDetailDto updateBook(Long id, BookRequest request, String actorEmail) {
        Book book = findBookOrThrow(id);
        String newIsbn = request.isbn().trim();
        if (!book.getIsbn().equalsIgnoreCase(newIsbn) && bookRepository.existsByIsbn(newIsbn)) {
            throw new ConflictException("Another book already uses ISBN " + newIsbn + ".");
        }
        applyBookFields(book, request);
        book = bookRepository.save(book);
        auditService.record(actorEmail, "BOOK_UPDATE", "book:" + book.getId(), "SUCCESS",
                "Updated title '" + book.getTitle() + "'");
        return toDetailDto(book);
    }

    @Transactional
    public void deleteBook(Long id, String actorEmail) {
        Book book = findBookOrThrow(id);
        String title = book.getTitle();
        bookRepository.delete(book);
        auditService.record(actorEmail, "BOOK_DELETE", "book:" + id, "SUCCESS",
                "Deleted title '" + title + "'");
    }

    @Transactional
    public BookCopyDto addCopy(Long bookId, CreateCopyRequest request, String actorEmail) {
        Book book = findBookOrThrow(bookId);
        String barcode = request.barcode().trim().toUpperCase();
        if (copyRepository.existsByBarcodeIgnoreCase(barcode)) {
            throw new ConflictException("A copy with barcode " + barcode + " already exists.");
        }
        CopyStatus status = request.status() == null ? CopyStatus.ON_SHELF : request.status();
        String shelf = (request.shelfLocation() == null || request.shelfLocation().isBlank())
                ? "Main Library · Stacks A"
                : request.shelfLocation().trim();
        BookCopy copy = copyRepository.save(new BookCopy(book, barcode, status, request.condition(), shelf));
        auditService.record(actorEmail, "COPY_CREATE", "copy:" + copy.getBarcode(), "SUCCESS",
                "Added copy to book '" + book.getTitle() + "'");
        return toCopyDto(copy);
    }

    @Transactional
    public BookCopyDto updateCopy(Long copyId, UpdateCopyRequest request, String actorEmail) {
        BookCopy copy = copyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("Copy not found."));
        copy.setStatus(request.status());
        copy.setCondition(request.condition());
        if (request.shelfLocation() != null && !request.shelfLocation().isBlank()) {
            copy.setShelfLocation(request.shelfLocation().trim());
        }
        copy = copyRepository.save(copy);
        auditService.record(actorEmail, "COPY_UPDATE", "copy:" + copy.getBarcode(), "SUCCESS",
                "Updated status=" + copy.getStatus() + ", condition=" + copy.getCondition());
        return toCopyDto(copy);
    }

    @Transactional
    public void deleteCopy(Long copyId, String actorEmail) {
        BookCopy copy = copyRepository.findById(copyId)
                .orElseThrow(() -> new ResourceNotFoundException("Copy not found."));
        if (copy.getStatus() == CopyStatus.ON_LOAN) {
            throw new ConflictException("Cannot remove a copy that is currently on loan.");
        }
        String barcode = copy.getBarcode();
        copyRepository.delete(copy);
        auditService.record(actorEmail, "COPY_DELETE", "copy:" + barcode, "SUCCESS", "Deleted copy");
    }

    private void applyBookFields(Book book, BookRequest request) {
        book.setTitle(request.title().trim());
        book.setSubtitle(trimOrNull(request.subtitle()));
        book.setAuthor(request.author().trim());
        book.setIsbn(request.isbn().trim());
        book.setCategory(request.category().trim());
        book.setEdition(trimOrNull(request.edition()));
        book.setPublisher(trimOrNull(request.publisher()));
        book.setPublicationYear(request.publicationYear());
        book.setForeword(trimOrNull(request.foreword()));
        book.setCallNumber(trimOrNull(request.callNumber()));
        book.setCoverAccent(
                (request.coverAccent() == null || request.coverAccent().isBlank())
                        ? "#1E4D3B"
                        : request.coverAccent().trim()
        );
        book.setPickupLocation(
                (request.pickupLocation() == null || request.pickupLocation().isBlank())
                        ? "Main Library"
                        : request.pickupLocation().trim()
        );
        book.setLoanPeriodDays(request.loanPeriodDays() == null ? 14 : request.loanPeriodDays());
        book.setDescription(trimOrNull(request.description()));
        book.setPullQuote(trimOrNull(request.pullQuote()));
    }

    private String trimOrNull(String val) {
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    public Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found."));
    }

    private BookSummaryDto toSummaryDto(Book book) {
        long total = copyRepository.countByBookId(book.getId());
        long available = copyRepository.countByBookIdAndStatus(book.getId(), CopyStatus.ON_SHELF);
        long queue = reservationRepository.countByBookIdAndStatusIn(book.getId(), ACTIVE_RESERVATION_STATES);
        return new BookSummaryDto(
                book.getId(), book.getTitle(), book.getSubtitle(), book.getAuthor(),
                book.getIsbn(), book.getCategory(), book.getEdition(), book.getPublisher(),
                book.getPublicationYear(), book.getCallNumber(), book.getCoverAccent(),
                book.getPickupLocation(), book.getLoanPeriodDays(), total, available, queue
        );
    }

    private BookDetailDto toDetailDto(Book book) {
        List<BookCopyDto> copies = copyRepository.findByBookIdOrderByBarcodeAsc(book.getId()).stream()
                .map(this::toCopyDto)
                .toList();
        long available = copies.stream().filter(c -> c.status() == CopyStatus.ON_SHELF).count();
        long queue = reservationRepository.countByBookIdAndStatusIn(book.getId(), ACTIVE_RESERVATION_STATES);
        return new BookDetailDto(
                book.getId(), book.getTitle(), book.getSubtitle(), book.getAuthor(),
                book.getIsbn(), book.getCategory(), book.getEdition(), book.getPublisher(),
                book.getPublicationYear(), book.getForeword(), book.getCallNumber(),
                book.getCoverAccent(), book.getPickupLocation(), book.getLoanPeriodDays(),
                book.getDescription(), book.getPullQuote(), copies.size(), available, queue, copies
        );
    }

    private BookCopyDto toCopyDto(BookCopy c) {
        return new BookCopyDto(
                c.getId(), c.getBook().getId(), c.getBarcode(),
                c.getStatus(), c.getCondition(), c.getShelfLocation()
        );
    }
}
