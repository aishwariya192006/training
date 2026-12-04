package com.library.lms.controller;

import com.library.lms.dto.AnalyticsDtos.AuditLogDto;
import com.library.lms.dto.AnalyticsDtos.LibraryDashboardDto;
import com.library.lms.service.AnalyticsService;
import com.library.lms.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final AuditLogService auditLogService;

    public AnalyticsController(AnalyticsService analyticsService, AuditLogService auditLogService) {
        this.analyticsService = analyticsService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/analytics/dashboard")
    public ResponseEntity<LibraryDashboardDto> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboard());
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLogDto>> listAuditLogs(@RequestParam(defaultValue = "25") int limit) {
        return ResponseEntity.ok(auditLogService.listRecent(Math.min(limit, 100)));
    }
}
