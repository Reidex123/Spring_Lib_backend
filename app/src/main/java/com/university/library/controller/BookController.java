package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.BookDtos.BookDetailDto;
import com.university.library.dto.BookDtos.BookSummaryDto;
import com.university.library.service.BookService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public ApiResponse<List<BookSummaryDto>> listBooks(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "category", required = false) String category
    ) {
        return ApiResponse.ok(bookService.searchBooks(query, category));
    }

    @GetMapping("/books/{id}")
    public ApiResponse<BookDetailDto> getBook(@PathVariable Long id) {
        return ApiResponse.ok(bookService.getBookDetail(id));
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> categories() {
        return ApiResponse.ok(bookService.getCategories());
    }
}
