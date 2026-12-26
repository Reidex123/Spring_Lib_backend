package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.SecurityDtos.SecurityStatusDto;
import com.university.library.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/security")
public class SecurityStatusController {

    private final JwtService jwtService;
    private final boolean sslConfigured;
    private final boolean httpsRedirectEnabled;

    public SecurityStatusController(
            JwtService jwtService,
            @Value("${server.ssl.enabled:false}") boolean sslConfigured,
            @Value("${library.https.redirect-enabled:false}") boolean httpsRedirectEnabled
    ) {
        this.jwtService = jwtService;
        this.sslConfigured = sslConfigured;
        this.httpsRedirectEnabled = httpsRedirectEnabled;
    }

    @GetMapping("/status")
    public ApiResponse<SecurityStatusDto> status(HttpServletRequest request) {
        boolean isSecure = request.isSecure();
        String note = isSecure
                ? "Transport encrypted via HTTPS/TLS. HSTS active for browsers."
                : "Running on local HTTP dev profile. Activate profile 'https' (scripts/run-https.sh) for TLSv1.3 on port 8443.";

        return ApiResponse.ok(new SecurityStatusDto(
                isSecure,
                request.getScheme(),
                request.getProtocol(),
                sslConfigured,
                httpsRedirectEnabled,
                "HS256 (JJWT 0.12.6)",
                jwtService.getExpirationSeconds(),
                jwtService.getIssuer(),
                true,
                List.of(
                        "Content-Security-Policy",
                        "Strict-Transport-Security",
                        "X-Content-Type-Options: nosniff",
                        "X-Frame-Options",
                        "Referrer-Policy: strict-origin-when-cross-origin",
                        "Permissions-Policy",
                        "Cross-Origin-Opener-Policy: same-origin",
                        "Cache-Control: no-store (sensitive APIs)"
                ),
                note
        ));
    }
}
