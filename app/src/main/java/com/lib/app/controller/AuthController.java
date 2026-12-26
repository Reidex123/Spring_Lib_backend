package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.AuthDtos.AuthResponse;
import com.university.library.dto.AuthDtos.ForgotPasswordRequest;
import com.university.library.dto.AuthDtos.LoginRequest;
import com.university.library.dto.AuthDtos.RegisterRequest;
import com.university.library.dto.AuthDtos.UserProfileDto;
import com.university.library.security.SecurityUser;
import com.university.library.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Signed in successfully.", authService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student account created.", response));
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileDto> me(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.ok(authService.getProfile(currentUser.getId()));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String message = authService.requestPasswordReset(request.email());
        return ApiResponse.ok(message, null);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@AuthenticationPrincipal SecurityUser currentUser) {
        authService.recordLogout(currentUser.getEmail());
        return ApiResponse.ok("Signed out. Discard your bearer token on the client.", null);
    }
}
