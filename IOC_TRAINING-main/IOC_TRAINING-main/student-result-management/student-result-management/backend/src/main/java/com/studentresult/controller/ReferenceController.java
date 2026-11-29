package com.studentresult.controller;

import com.studentresult.exception.ApiException;
import com.studentresult.entity.Department;
import com.studentresult.repository.DepartmentRepository;
import com.studentresult.repository.SemesterRepository;
import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/** Departments and semesters used by the dropdowns. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReferenceController {
    private final DepartmentRepository deptRepo;
    private final SemesterRepository semRepo;

    @GetMapping("/departments")
    public List<DepartmentDto> departments() {
        return deptRepo.findAll().stream().map(Mapper::department).toList();
    }

    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public DepartmentDto addDepartment(@Valid @RequestBody DepartmentRequest r) {
        String code = r.code().trim().toUpperCase();
        if (deptRepo.existsByCode(code)) throw ApiException.bad("Department code already exists");
        Department d = new Department();
        d.setCode(code);
        d.setName(r.name().trim());
        return Mapper.department(deptRepo.save(d));
    }

    @GetMapping("/semesters")
    public List<SemesterDto> semesters() {
        return semRepo.findAll().stream().map(Mapper::semester)
                .sorted(Comparator.comparing(SemesterDto::semesterNumber)).toList();
    }
}
