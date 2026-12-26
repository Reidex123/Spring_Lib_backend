package com.university.library.dto;

import com.university.library.domain.enums.FineStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class FineDtos {
    private FineDtos() {}

    public record FineDto(
            Long id,
            Long bookId,
            String bookTitle,
            Long loanId,
            String reason,
            BigDecimal amount,
            FineStatus status,
            LocalDate issuedDate,
            Instant paidAt
    ) {}

    public record FinesSummaryDto(
            BigDecimal totalUnpaidBalance,
            long unpaidCount,
            boolean borrowingPaused,
            List<FineDto> fines
    ) {}

    public record PaymentResultDto(
            int paidCount,
            BigDecimal amountPaid,
            BigDecimal remainingBalance,
            boolean borrowingPaused,
            String reference
    ) {}
}
