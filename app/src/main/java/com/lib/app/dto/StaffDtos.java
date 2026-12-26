package com.university.library.dto;

import java.util.List;

public final class StaffDtos {
    private StaffDtos() {}

    public record StaffDashboardDto(
            long pendingPickupsCount,
            long returnsDueTodayCount,
            long overdueLoansCount,
            long activeLoansCount,
            long totalBooksCount,
            long totalCopiesCount,
            List<LoanDtos.LoanDto> pendingPickups,
            List<LoanDtos.LoanDto> overdueLoans,
            List<LoanDtos.LoanDto> dueTodayLoans
    ) {}

    public record ReminderResultDto(
            Long loanId,
            String recipientEmail,
            String message
    ) {}
}
