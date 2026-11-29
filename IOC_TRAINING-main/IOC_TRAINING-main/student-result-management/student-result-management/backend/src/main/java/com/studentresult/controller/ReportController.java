package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService service;

    @GetMapping("/subjects")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<SubjectReport> subjects() { return service.subjectReports(); }

    @GetMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DepartmentReport> departments() { return service.departmentReports(); }

    @GetMapping("/grades")
    @PreAuthorize("hasRole('ADMIN')")
    public List<GradeCount> grades() { return service.gradeDistribution(); }
}
