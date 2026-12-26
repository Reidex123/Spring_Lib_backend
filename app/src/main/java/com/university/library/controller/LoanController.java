package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.LoanDtos.CreateLoanRequest;
import com.university.library.dto.LoanDtos.LoanDto;
import com.university.library.security.SecurityUser;
import com.university.library.service.LoanService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping("/my")
    public ApiResponse<List<LoanDto>> myLoans(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.ok(loanService.getMyLoans(currentUser.getId()));
    }

    @PostMapping("/request")
    public ResponseEntity<ApiResponse<LoanDto>> requestLoan(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody CreateLoanRequest request
    ) {
        LoanDto created = loanService.requestLoan(currentUser.getId(), request.bookId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Loan requested. Please pick up before the deadline.", created));
    }

    @PostMapping("/{id}/renew")
    public ApiResponse<LoanDto> renewLoan(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable Long id
    ) {
        return ApiResponse.ok("Loan renewed successfully.", loanService.renewLoan(currentUser.getId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> cancelRequest(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable Long id
    ) {
        loanService.cancelLoanRequest(currentUser.getId(), id);
        return ApiResponse.ok("Loan request cancelled.", null);
    }
}
