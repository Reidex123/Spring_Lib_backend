package com.university.library.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import com.university.library.repository.AuditLogRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDb() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        reservationRepository.deleteAll();
        auditLogRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerAlwaysAssignsStudentRoleAndReturnsJwt() throws Exception {
        Map<String, String> payload = Map.of(
                "fullName", "Ada Lovelace",
                "email", "ada@university.edu",
                "password", "StrongPass!2026",
                "role", "ADMIN"
        );

        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.user.role").value("STUDENT"))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = root.path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("ada@university.edu"))
                .andExpect(jsonPath("$.data.role").value("STUDENT"));
    }

    @Test
    void loginRejectsWrongPasswordAndSuspendedAccount() throws Exception {
        userRepository.save(new User(
                "Priya Nair", "priya@university.edu",
                passwordEncoder.encode("ValidPass!2026"), Role.STUDENT, AccountStatus.SUSPENDED
        ));
        userRepository.save(new User(
                "Active User", "active@university.edu",
                passwordEncoder.encode("ValidPass!2026"), Role.STUDENT, AccountStatus.ACTIVE
        ));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "active@university.edu",
                                "password", "WrongPassword!"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "priya@university.edu",
                                "password", "ValidPass!2026"
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("This library account is currently suspended. Contact library administration."));
    }

    @Test
    void forgotPasswordReturnsNeutralMessageForUnknownEmail() throws Exception {
        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "nobody@university.edu"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
