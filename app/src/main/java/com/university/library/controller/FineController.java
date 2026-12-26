package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.FineDtos.FinesSummaryDto;
import com.university.library.dto.FineDtos.PaymentResultDto;
import com.university.library.security.SecurityUser;
import com.university.library.service.FineService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fines")
public class FineController {

    private final FineService fineService;

    public FineController(FineService fineService) {
        this.fineService = fineService;
    }

    @GetMapping("/my")
    public ApiResponse<FinesSummaryDto> myFines(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.ok(fineService.getMyFines(currentUser.getId()));
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<PaymentResultDto> payFine(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable Long id
    ) {
        PaymentResultDto result = fineService.payFine(currentUser.getId(), id, currentUser.getEmail());
        return ApiResponse.ok("Payment recorded (" + result.reference() + ").", result);
    }

    @PostMapping("/pay-all")
    public ApiResponse<PaymentResultDto> payAll(@AuthenticationPrincipal SecurityUser currentUser) {
        PaymentResultDto result = fineService.payAllUnpaidFines(currentUser.getId(), currentUser.getEmail());
        return ApiResponse.ok("All unpaid fines settled (" + result.reference() + ").", result);
    }
}
