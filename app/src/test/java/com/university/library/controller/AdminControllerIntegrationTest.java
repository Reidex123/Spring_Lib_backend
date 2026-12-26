package com.university.library.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.Role;
import com.university.library.repository.AuditLogRepository;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import com.university.library.security.JwtService;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository copyRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private ReservationRepository reservationRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private JwtService jwtService;

    private User admin;
    private User student;
    private String adminToken;

    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        reservationRepository.deleteAll();
        copyRepository.deleteAll();
        bookRepository.deleteAll();
        auditLogRepository.deleteAll();
        userRepository.deleteAll();

        admin = userRepository.save(new User(
                "Samira Khan", "samira@university.edu", "h", Role.ADMIN, AccountStatus.ACTIVE));
        student = userRepository.save(new User(
                "Priya Nair", "priya@university.edu", "h", Role.STUDENT, AccountStatus.ACTIVE));
        adminToken = jwtService.generateToken(admin);
    }

    @Test
    void adminManagesBooksCopiesAndPreventsSelfSuspension() throws Exception {
        Map<String, Object> bookPayload = Map.of(
                "title", "Refactoring",
                "author", "Martin Fowler",
                "isbn", "978-0134757599",
                "category", "Software Engineering",
                "edition", "2nd edition",
                "publisher", "Addison-Wesley",
                "publicationYear", 2018,
                "loanPeriodDays", 14
        );

        MvcResult created = mockMvc.perform(post("/api/v1/admin/books")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Refactoring"))
                .andReturn();
        long bookId = objectMapper.readTree(created.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        mockMvc.perform(post("/api/v1/admin/books/" + bookId + "/copies")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "barcode", "LIB-RF-001",
                                "condition", "EXCELLENT"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.barcode").value("LIB-RF-001"));

        mockMvc.perform(patch("/api/v1/admin/users/" + admin.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "SUSPENDED"))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/admin/users/" + student.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "SUSPENDED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUSPENDED"));

        mockMvc.perform(delete("/api/v1/admin/books/" + bookId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }
}
