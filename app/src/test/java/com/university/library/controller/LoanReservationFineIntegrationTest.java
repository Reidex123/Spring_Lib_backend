package com.university.library.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.Fine;
import com.university.library.domain.User;
import com.university.library.domain.enums.AccountStatus;
import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.domain.enums.FineStatus;
import com.university.library.domain.enums.Role;
import com.university.library.repository.AuditLogRepository;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
import com.university.library.repository.UserRepository;
import com.university.library.security.JwtService;
import java.math.BigDecimal;
import java.time.LocalDate;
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
class LoanReservationFineIntegrationTest {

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

    private String studentToken;
    private String staffToken;
    private Book book;

    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        reservationRepository.deleteAll();
        copyRepository.deleteAll();
        bookRepository.deleteAll();
        auditLogRepository.deleteAll();
        userRepository.deleteAll();

        User student = userRepository.save(new User(
                "Maya Patel", "maya@university.edu", "hashed", Role.STUDENT, AccountStatus.ACTIVE));
        User staff = userRepository.save(new User(
                "Elena Martinez", "staff@university.edu", "hashed", Role.STAFF, AccountStatus.ACTIVE));

        studentToken = jwtService.generateToken(student);
        staffToken = jwtService.generateToken(staff);

        book = new Book();
        book.setTitle("Clean Code");
        book.setAuthor("Robert C. Martin");
        book.setIsbn("978-0132350884");
        book.setCategory("Software Engineering");
        book.setPickupLocation("Main Library");
        book.setLoanPeriodDays(14);
        book = bookRepository.save(book);
        copyRepository.save(new BookCopy(book, "LIB-CC-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "A14"));

        Fine unpaid = new Fine();
        unpaid.setUser(student);
        unpaid.setBook(book);
        unpaid.setReason("Overdue return");
        unpaid.setAmount(new BigDecimal("12.00"));
        unpaid.setStatus(FineStatus.UNPAID);
        unpaid.setIssuedDate(LocalDate.now().minusDays(2));
        fineRepository.save(unpaid);
    }

    @Test
    void unpaidFineBlocksLoanUntilSettledThenFullPickupAndReturnFlowWorks() throws Exception {
        // 1. Blocked while fine is unpaid
        mockMvc.perform(post("/api/v1/loans/request")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("bookId", book.getId()))))
                .andExpect(status().isConflict());

        // 2. Pay all fines
        MvcResult payResult = mockMvc.perform(post("/api/v1/fines/pay-all")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.borrowingPaused").value(false))
                .andReturn();
        String paidText = objectMapper.readTree(payResult.getResponse().getContentAsString())
                .path("data").path("amountPaid").asText();
        assertThat(new BigDecimal(paidText)).isEqualByComparingTo("12.00");

        // 3. Request loan succeeds
        MvcResult loanResult = mockMvc.perform(post("/api/v1/loans/request")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("bookId", book.getId()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("REQUESTED"))
                .andReturn();
        long loanId = objectMapper.readTree(loanResult.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 4. Staff confirms pickup
        mockMvc.perform(post("/api/v1/staff/loans/" + loanId + "/confirm-pickup")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        // 5. Staff processes return -> book copy becomes available again
        mockMvc.perform(post("/api/v1/staff/loans/" + loanId + "/return")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RETURNED"));

        mockMvc.perform(get("/api/v1/books/" + book.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.availableCopies").value(1));
    }
}
