package com.university.library.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.university.library.domain.Book;
import com.university.library.domain.BookCopy;
import com.university.library.domain.enums.CopyCondition;
import com.university.library.domain.enums.CopyStatus;
import com.university.library.repository.BookCopyRepository;
import com.university.library.repository.BookRepository;
import com.university.library.repository.FineRepository;
import com.university.library.repository.LoanRepository;
import com.university.library.repository.ReservationRepository;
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
class BookControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private BookRepository bookRepository;
    @Autowired private BookCopyRepository copyRepository;
    @Autowired private FineRepository fineRepository;
    @Autowired private LoanRepository loanRepository;
    @Autowired private ReservationRepository reservationRepository;

    private Book cleanCode;

    @BeforeEach
    void setUp() {
        fineRepository.deleteAll();
        loanRepository.deleteAll();
        reservationRepository.deleteAll();
        copyRepository.deleteAll();
        bookRepository.deleteAll();

        cleanCode = new Book();
        cleanCode.setTitle("Clean Code");
        cleanCode.setAuthor("Robert C. Martin");
        cleanCode.setIsbn("978-0132350884");
        cleanCode.setCategory("Software Engineering");
        cleanCode.setPickupLocation("Main Library");
        cleanCode.setLoanPeriodDays(14);
        cleanCode = bookRepository.save(cleanCode);

        copyRepository.save(new BookCopy(cleanCode, "LIB-CC-001", CopyStatus.ON_SHELF, CopyCondition.GOOD, "A14"));
        copyRepository.save(new BookCopy(cleanCode, "LIB-CC-002", CopyStatus.ON_LOAN, CopyCondition.GOOD, "A14"));
    }

    @Test
    void publicCatalogueSearchAndDetailReturnCorrectAvailability() throws Exception {
        mockMvc.perform(get("/api/v1/books").param("q", "Martin").param("category", "Software Engineering"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("Clean Code"))
                .andExpect(jsonPath("$.data[0].totalCopies").value(2))
                .andExpect(jsonPath("$.data[0].availableCopies").value(1));

        mockMvc.perform(get("/api/v1/books/" + cleanCode.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.copies.length()").value(2));

        mockMvc.perform(get("/api/v1/books/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0]").value("Software Engineering"));
    }
}
