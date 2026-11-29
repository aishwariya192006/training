package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<StudentDto> all() { return service.list(); }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public StudentDto me() { return service.me(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StudentDto create(@Valid @RequestBody StudentRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StudentDto update(@PathVariable Long id, @Valid @RequestBody StudentRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Student deleted");
    }
}
