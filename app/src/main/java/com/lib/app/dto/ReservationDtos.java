package com.university.library.dto;

import com.university.library.domain.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public final class ReservationDtos {
    private ReservationDtos() {}

    public record CreateReservationRequest(
            @NotNull(message = "Book ID is required") Long bookId
    ) {}

    public record ReservationDto(
            Long id,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            String bookCategory,
            ReservationStatus status,
            int queuePosition,
            LocalDate reservedDate,
            LocalDate expiryDate
    ) {}
}
