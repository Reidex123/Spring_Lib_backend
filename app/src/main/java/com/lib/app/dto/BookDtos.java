package com.university.library.dto;

import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class BookDtos {
    private BookDtos() {}

    public record BookSummaryDto(
            Long id,
            String title,
            String subtitle,
            String author,
            String isbn,
            String category,
            String edition,
            String publisher,
            Integer publicationYear,
            String callNumber,
            String coverAccent,
            String pickupLocation,
            Integer loanPeriodDays,
            long totalCopies,
            long availableCopies,
            long reservationQueueCount
    ) {}

    public record BookCopyDto(
            Long id,
            Long bookId,
            String barcode,
            CopyStatus status,
            CopyCondition condition,
            String shelfLocation
    ) {}

    public record BookDetailDto(
            Long id,
            String title,
            String subtitle,
            String author,
            String isbn,
            String category,
            String edition,
            String publisher,
            Integer publicationYear,
            String foreword,
            String callNumber,
            String coverAccent,
            String pickupLocation,
            Integer loanPeriodDays,
            String description,
            String pullQuote,
            long totalCopies,
            long availableCopies,
            long reservationQueueCount,
            List<BookCopyDto> copies
    ) {}

    public record BookRequest(
            @NotBlank(message = "Title is required") @Size(max = 200) String title,
            @Size(max = 220) String subtitle,
            @NotBlank(message = "Author is required") @Size(max = 240) String author,
            @NotBlank(message = "ISBN is required") @Size(max = 32) String isbn,
            @NotBlank(message = "Category is required") @Size(max = 80) String category,
            @Size(max = 80) String edition,
            @Size(max = 120) String publisher,
            @Min(1400) @Max(2100) Integer publicationYear,
            @Size(max = 160) String foreword,
            @Size(max = 40) String callNumber,
            @Size(max = 20) String coverAccent,
            @Size(max = 100) String pickupLocation,
            @Min(1) @Max(90) Integer loanPeriodDays,
            @Size(max = 1500) String description,
            @Size(max = 400) String pullQuote
    ) {}

    public record CreateCopyRequest(
            @NotBlank(message = "Barcode is required") @Size(max = 60) String barcode,
            @NotNull(message = "Condition is required") CopyCondition condition,
            CopyStatus status,
            @Size(max = 80) String shelfLocation
    ) {}

    public record UpdateCopyRequest(
            @NotNull(message = "Status is required") CopyStatus status,
            @NotNull(message = "Condition is required") CopyCondition condition,
            @Size(max = 80) String shelfLocation
    ) {}
}
