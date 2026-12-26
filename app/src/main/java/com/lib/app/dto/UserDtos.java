package com.university.library.dto;

import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public final class UserDtos {
    private UserDtos() {}

    public record AdminUserDto(
            Long id,
            String fullName,
            String email,
            Role role,
            AccountStatus status,
            long activeLoansCount,
            BigDecimal unpaidFinesBalance,
            Instant createdAt
    ) {}

    public record CreateUserRequest(
            @NotBlank(message = "Full name is required") @Size(min = 2, max = 120) String fullName,
            @NotBlank(message = "Email is required") @Email @Size(max = 160) String email,
            @NotBlank(message = "Temporary password is required") @Size(min = 8, max = 72) String password,
            @NotNull(message = "Role is required") Role role
    ) {}

    public record UpdateUserStatusRequest(
            @NotNull(message = "Status is required") AccountStatus status
    ) {}
}
