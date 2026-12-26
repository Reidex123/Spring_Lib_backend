package com.university.library.controller;

import com.university.library.domain.enums.Role;
import com.university.library.dto.ApiResponse;
import com.university.library.dto.SecurityDtos.AuditLogDto;
import com.university.library.dto.UserDtos.AdminUserDto;
import com.university.library.dto.UserDtos.CreateUserRequest;
import com.university.library.dto.UserDtos.UpdateUserStatusRequest;
import com.university.library.security.SecurityUser;
import com.university.library.service.AuditService;
import com.university.library.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;
    private final AuditService auditService;

    public AdminUserController(UserService userService, AuditService auditService) {
        this.userService = userService;
        this.auditService = auditService;
    }

    @GetMapping("/users")
    public ApiResponse<List<AdminUserDto>> listUsers(
            @RequestParam(name = "role", required = false) Role role
    ) {
        return ApiResponse.ok(userService.listUsers(role));
    }

    @GetMapping("/users/{id}")
    public ApiResponse<AdminUserDto> getUser(@PathVariable Long id) {
        return ApiResponse.ok(userService.getUser(id));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<AdminUserDto>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        AdminUserDto created = userService.createUser(request, currentUser.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Account created.", created));
    }

    @PatchMapping("/users/{id}/status")
    public ApiResponse<AdminUserDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal SecurityUser currentUser
    ) {
        AdminUserDto updated = userService.updateStatus(
                id, request.status(), currentUser.getId(), currentUser.getEmail());
        return ApiResponse.ok("Account status updated to " + updated.status() + ".", updated);
    }

    @GetMapping("/audit-logs")
    public ApiResponse<List<AuditLogDto>> auditLogs() {
        return ApiResponse.ok(auditService.getRecentLogs());
    }
}
