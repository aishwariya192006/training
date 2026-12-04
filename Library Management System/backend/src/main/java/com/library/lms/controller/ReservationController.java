package com.library.lms.controller;

import com.library.lms.dto.CirculationDtos.ReservationDto;
import com.library.lms.dto.CirculationDtos.ReservationRequest;
import com.library.lms.enums.Role;
import com.library.lms.security.UserPrincipal;
import com.library.lms.service.ReservationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<ReservationDto> createReservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(principal.getId(), request.bookId()));
    }

    @GetMapping("/my")
    public ResponseEntity<List<ReservationDto>> myReservations(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(reservationService.listMyReservations(principal.getId()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<List<ReservationDto>> allReservations() {
        return ResponseEntity.ok(reservationService.listAllReservations());
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<ReservationDto> cancelReservation(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        boolean isStaff = principal.getRole() == Role.ADMIN || principal.getRole() == Role.LIBRARIAN;
        return ResponseEntity.ok(reservationService.cancelReservation(principal.getId(), isStaff, id));
    }
}
