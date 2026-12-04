package com.library.lms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class AnalyticsDtos {

    public record CategoryBookCountDto(
            String categoryName,
            long bookCount,
            long copyCount
    ) {}

    public record CopyStatusCountDto(
            String status,
            long count
    ) {}

    public record LibraryDashboardDto(
            long totalBooks,
            long totalCopies,
            long availableCopies,
            long activeLoans,
            long overdueLoans,
            long pendingReservations,
            BigDecimal unpaidFinesTotal,
            long totalMembers,
            List<CategoryBookCountDto> booksByCategory,
            List<CopyStatusCountDto> copiesByStatus
    ) {}

    public record AuditLogDto(
            Long id,
            String actorEmail,
            String action,
            String entityType,
            Long entityId,
            String details,
            LocalDateTime createdAt
    ) {}
}
