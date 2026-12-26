package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.BookDtos.BookCopyDto;
import com.university.library.dto.BookDtos.BookDetailDto;
import com.university.library.dto.BookDtos.BookRequest;
import com.university.library.dto.BookDtos.CreateCopyRequest;
import com.university.library.dto.BookDtos.UpdateCopyRequest;
import com.university.library.security.SecurityUser;
import com.university.library.service.BookService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class AdminBookController {

    private final BookService bookService;

    public AdminBookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping("/books")
    public ResponseEntity<ApiResponse<BookDetailDto>> createBook(
            @Valid @RequestBody BookRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Book added to catalogue.",
                        bookService.createBook(request, currentUser.getEmail())));
    }

    @PutMapping("/books/{id}")
    public ApiResponse<BookDetailDto> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ApiResponse.ok("Book details updated.",
                bookService.updateBook(id, request, currentUser.getEmail()));
    }

    @DeleteMapping("/books/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteBook(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        bookService.deleteBook(id, currentUser.getEmail());
        return ApiResponse.ok("Book removed from catalogue.", null);
    }

    @GetMapping("/books/{bookId}/copies")
    public ApiResponse<List<BookCopyDto>> listCopies(@PathVariable Long bookId) {
        return ApiResponse.ok(bookService.getCopiesForBook(bookId));
    }

    @PostMapping("/books/{bookId}/copies")
    public ResponseEntity<ApiResponse<BookCopyDto>> addCopy(
            @PathVariable Long bookId,
            @Valid @RequestBody CreateCopyRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Copy added.",
                        bookService.addCopy(bookId, request, currentUser.getEmail())));
    }

    @PutMapping("/copies/{copyId}")
    public ApiResponse<BookCopyDto> updateCopy(
            @PathVariable Long copyId,
            @Valid @RequestBody UpdateCopyRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ApiResponse.ok("Copy updated.",
                bookService.updateCopy(copyId, request, currentUser.getEmail()));
    }

    @DeleteMapping("/copies/{copyId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> deleteCopy(
            @PathVariable Long copyId,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        bookService.deleteCopy(copyId, currentUser.getEmail());
        return ApiResponse.ok("Copy deleted.", null);
    }
}
