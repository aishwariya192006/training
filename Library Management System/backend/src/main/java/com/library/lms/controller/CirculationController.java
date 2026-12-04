package com.library.lms.controller;

import com.library.lms.dto.CirculationDtos.*;
import com.library.lms.enums.LoanStatus;
import com.library.lms.enums.Role;
import com.library.lms.security.UserPrincipal;
import com.library.lms.service.CirculationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CirculationController {

    private final CirculationService circulationService;

    public CirculationController(CirculationService circulationService) {
        this.circulationService = circulationService;
    }

    @PostMapping("/loans/issue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BorrowRecordDto> issueLoan(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody IssueLoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(circulationService.issueLoan(principal.getId(), request));
    }

    @PostMapping("/loans/self-borrow/{bookId}")
    public ResponseEntity<BorrowRecordDto> selfBorrow(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long bookId) {
        IssueLoanRequest req = new IssueLoanRequest(principal.getId(), bookId, null, "Self-service checkout");
        return ResponseEntity.status(HttpStatus.CREATED).body(circulationService.issueLoan(principal.getId(), req));
    }

    @PostMapping("/loans/{id}/renew")
    public ResponseEntity<BorrowRecordDto> renewLoan(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        boolean isStaff = principal.getRole() == Role.ADMIN || principal.getRole() == Role.LIBRARIAN;
        return ResponseEntity.ok(circulationService.renewLoan(principal.getId(), isStaff, id));
    }

    @PostMapping("/loans/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<BorrowRecordDto> returnLoan(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestBody(required = false) ReturnLoanRequest request) {
        return ResponseEntity.ok(circulationService.returnLoan(principal.getId(), id, request));
    }

    @PostMapping("/loans/sync-overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<Map<String, Integer>> syncOverdue(@AuthenticationPrincipal UserPrincipal principal) {
        int updated = circulationService.syncOverdueLoans(principal.getId());
        return ResponseEntity.ok(Map.of("flaggedOverdueCount", updated));
    }

    @GetMapping("/loans/my")
    public ResponseEntity<List<BorrowRecordDto>> myLoans(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(circulationService.listMyLoans(principal.getId()));
    }

    @GetMapping("/loans")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<List<BorrowRecordDto>> allLoans(@RequestParam(required = false) LoanStatus status) {
        return ResponseEntity.ok(circulationService.listAllLoans(status));
    }

    @GetMapping("/fines/my")
    public ResponseEntity<List<FineDto>> myFines(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(circulationService.listMyFines(principal.getId()));
    }

    @GetMapping("/fines")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<List<FineDto>> allFines() {
        return ResponseEntity.ok(circulationService.listAllFines());
    }

    @PostMapping("/fines/{id}/pay")
    public ResponseEntity<FineDto> payFine(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        boolean isStaff = principal.getRole() == Role.ADMIN || principal.getRole() == Role.LIBRARIAN;
        return ResponseEntity.ok(circulationService.payFine(principal.getId(), isStaff, id));
    }

    @PostMapping("/fines/{id}/waive")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    public ResponseEntity<FineDto> waiveFine(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @RequestBody(required = false) FineActionRequest request) {
        return ResponseEntity.ok(circulationService.waiveFine(principal.getId(), id, request));
    }
}
