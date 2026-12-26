package com.university.library;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class LibrarySystemApplicationTests {

    @Test
    void contextLoads() {
        // Verifies complete Spring context, JPA repositories, SecurityFilterChain, and beans wire cleanly.
    }
}
