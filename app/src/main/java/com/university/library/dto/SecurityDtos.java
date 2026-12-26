package com.university.library.dto;

import java.time.Instant;
import java.util.List;

public final class SecurityDtos {
    private SecurityDtos() {}

    public record SecurityStatusDto(
            boolean requestIsSecure,
            String requestScheme,
            String serverProtocol,
            boolean sslConfigured,
            boolean httpsRedirectEnabled,
            String jwtAlgorithm,
            long jwtExpirationSeconds,
            String jwtIssuer,
            boolean csrfStatelessDisabled,
            List<String> activeHeaders,
            String note
    ) {}

    public record AuditLogDto(
            Long id,
            String actorEmail,
            String action,
            String target,
            String outcome,
            String details,
            Instant createdAt
    ) {}

    public record HealthDto(
            String status,
            String service,
            String version,
            Instant timestamp
    ) {}
}
