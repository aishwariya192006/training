package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final ReportService service;

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> admin() { return service.adminDashboard(); }

    @GetMapping("/faculty")
    @PreAuthorize("hasRole('FACULTY')")
    public Map<String, Object> faculty() { return service.facultyDashboard(); }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public Map<String, Object> student() { return service.studentDashboard(); }
}
