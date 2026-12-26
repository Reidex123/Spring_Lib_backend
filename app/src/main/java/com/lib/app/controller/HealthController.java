package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.SecurityDtos.HealthDto;
import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<HealthDto> health() {
        return ApiResponse.ok(new HealthDto(
                "UP",
                "university-library-system",
                "1.0.0",
                Instant.now()
        ));
    }
}
