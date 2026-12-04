package com.library.lms.dto;

import com.library.lms.enums.CopyCondition;
import com.library.lms.enums.FineStatus;
import com.library.lms.enums.LoanStatus;
import com.library.lms.enums.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CirculationDtos {

    public record IssueLoanRequest(
            @NotNull Long memberId,
            Long bookId,
            Long bookCopyId,
            @Size(max = 500) String remarks
    ) {}

    public record ReturnLoanRequest(
            CopyCondition conditionOnReturn,
            @Size(max = 500) String remarks
    ) {}

    public record BorrowRecordDto(
            Long id,
            String loanCode,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            Long bookCopyId,
            String copyBarcode,
            Long memberId,
            String memberName,
            String memberCode,
            String issuedByName,
            LocalDateTime borrowedAt,
            LocalDateTime dueAt,
            LocalDateTime returnedAt,
            Integer renewalCount,
            LoanStatus status,
            long daysOverdue,
            BigDecimal estimatedOrAssessedFine,
            String remarks
    ) {}

    public record FineDto(
            Long id,
            Long borrowRecordId,
            String loanCode,
            String bookTitle,
            Long memberId,
            String memberName,
            String memberCode,
            Integer daysOverdue,
            BigDecimal dailyRate,
            BigDecimal amount,
            FineStatus status,
            LocalDateTime paidAt,
            String waivedByName,
            String notes,
            LocalDateTime createdAt
    ) {}

    public record FineActionRequest(
            @Size(max = 500) String notes
    ) {}

    public record ReservationRequest(
            @NotNull Long bookId
    ) {}

    public record ReservationDto(
            Long id,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            Long memberId,
            String memberName,
            String memberCode,
            String assignedCopyBarcode,
            ReservationStatus status,
            LocalDateTime requestedAt,
            LocalDateTime readyAt,
            LocalDateTime expiresAt
    ) {}
}
