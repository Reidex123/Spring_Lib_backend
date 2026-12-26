package com.university.library.dto;

import com.university.library.domain.enums.LoanStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public final class LoanDtos {
    private LoanDtos() {}

    public record CreateLoanRequest(
            @NotNull(message = "Book ID is required") Long bookId
    ) {}

    public record LoanDto(
            Long id,
            Long userId,
            String studentName,
            String studentEmail,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            String bookCategory,
            String copyBarcode,
            LoanStatus status,
            LocalDate requestedDate,
            LocalDate pickupDeadline,
            LocalDate borrowedDate,
            LocalDate dueDate,
            LocalDate returnedDate,
            int renewCount,
            int maxRenewals,
            boolean canRenew,
            LocalDate reminderSentDate
    ) {}
}
