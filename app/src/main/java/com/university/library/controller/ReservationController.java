package com.university.library.controller;

import com.university.library.dto.ApiResponse;
import com.university.library.dto.ReservationDtos.CreateReservationRequest;
import com.university.library.dto.ReservationDtos.ReservationDto;
import com.university.library.security.SecurityUser;
import com.university.library.service.ReservationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/my")
    public ApiResponse<List<ReservationDto>> myReservations(@AuthenticationPrincipal SecurityUser currentUser) {
        return ApiResponse.ok(reservationService.getMyReservations(currentUser.getId()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationDto>> createReservation(
            @AuthenticationPrincipal SecurityUser currentUser,
            @Valid @RequestBody CreateReservationRequest request
    ) {
        ReservationDto created = reservationService.createReservation(currentUser.getId(), request.bookId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Reservation placed. You are #" + created.queuePosition() + " in queue.", created));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> cancelReservation(
            @AuthenticationPrincipal SecurityUser currentUser,
            @PathVariable Long id
    ) {
        reservationService.cancelReservation(currentUser.getId(), id);
        return ApiResponse.ok("Reservation cancelled.", null);
    }
}
