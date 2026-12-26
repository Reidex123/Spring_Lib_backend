package com.university.library.controller;

import com.university.library.domain.enums.LoanStatus;
import com.university.library.dto.ApiResponse;
import com.university.library.dto.LoanDtos.LoanDto;
import com.university.library.dto.StaffDtos.ReminderResultDto;
import com.university.library.dto.StaffDtos.StaffDashboardDto;
import com.university.library.security.SecurityUser;
import com.university.library.service.StaffService;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class StaffController {

    private final StaffService staffService;

    public StaffController(StaffService staffService) {
        this.staffService = staffService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<StaffDashboardDto> dashboard() {
        return ApiResponse.ok(staffService.getDashboard());
    }

    @GetMapping("/loans")
    public ApiResponse<List<LoanDto>> allLoans(
            @RequestParam(name = "status", required = false) LoanStatus status
    ) {
        return ApiResponse.ok(staffService.getAllLoans(status));
    }

    @PostMapping("/loans/{id}/confirm-pickup")
    public ApiResponse<LoanDto> confirmPickup(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ApiResponse.ok("Pickup confirmed. Loan is now active.",
                staffService.confirmPickup(id, currentUser.getEmail()));
    }

    @PostMapping("/loans/{id}/return")
    public ApiResponse<LoanDto> processReturn(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        return ApiResponse.ok("Return processed and copy inventory updated.",
                staffService.processReturn(id, currentUser.getEmail()));
    }

    @PostMapping("/loans/{id}/remind")
    public ApiResponse<ReminderResultDto> remind(
            @PathVariable Long id,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        ReminderResultDto result = staffService.sendOverdueReminder(id, currentUser.getEmail());
        return ApiResponse.ok(result.message(), result);
    }
}
