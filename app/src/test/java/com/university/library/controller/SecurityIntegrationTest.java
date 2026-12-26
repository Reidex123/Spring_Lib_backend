package com.university.library.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import com.university.library.repository.AuditLogRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import com.university.library.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private JwtService jwtService;

    private String studentToken;
    private String staffToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        reservationRepository.deleteAll();
        auditLogRepository.deleteAll();
        userRepository.deleteAll();

        studentToken = jwtService.generateToken(userRepository.save(
                new User("Student", "student@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE)));
        staffToken = jwtService.generateToken(userRepository.save(
                new User("Staff", "staff@university.edu", "h", Role.STAFF, AccountStatus.ACTIVE)));
        adminToken = jwtService.generateToken(userRepository.save(
                new User("Admin", "admin@university.edu", "h", Role.ADMIN, AccountStatus.ACTIVE)));
    }

    @Test
    void securityHeadersArePresentOnPublicAndProtectedResponses() throws Exception {
        mockMvc.perform(get("/api/v1/security/status"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Security-Policy", containsString("default-src 'self'")))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("Permissions-Policy", containsString("camera=()")))
                .andExpect(header().string("Cross-Origin-Opener-Policy", "same-origin"))
                .andExpect(jsonPath("$.data.jwtAlgorithm").value("HS256 (JJWT 0.12.6)"));

        mockMvc.perform(get("/api/v1/loans/my")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString("no-store")));
    }

    @Test
    void rbacEnforcesLeastPrivilegeAcrossRoles() throws Exception {
        // Unauthenticated -> 401
        mockMvc.perform(get("/api/v1/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/loans/my")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/staff/dashboard")).andExpect(status().isUnauthorized());

        // Student -> 403 on Staff & Admin endpoints
        mockMvc.perform(get("/api/v1/staff/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Staff -> 200 on Staff dashboard, 403 on Admin-only endpoints
        mockMvc.perform(get("/api/v1/staff/dashboard")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/v1/admin/books/1")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());

        // Admin -> 200 on Admin endpoints
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/admin/audit-logs")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
