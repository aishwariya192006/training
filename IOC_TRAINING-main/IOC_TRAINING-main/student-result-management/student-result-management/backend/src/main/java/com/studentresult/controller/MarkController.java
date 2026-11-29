package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarkController {
    private final MarkService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<MarkDto> all(@RequestParam(required = false) Long subjectId) { return service.list(subjectId); }

    @GetMapping("/subject/{subjectId}/students")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public List<MarkDto> students(@PathVariable Long subjectId) { return service.studentsForSubject(subjectId); }

    @PostMapping
    @PreAuthorize("hasRole('FACULTY')")
    public MarkDto save(@Valid @RequestBody MarkRequest r) { return service.save(r); }

    @PostMapping("/bulk")
    @PreAuthorize("hasRole('FACULTY')")
    public List<MarkDto> saveAll(@Valid @RequestBody List<MarkRequest> list) { return service.saveAll(list); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY')")
    public MarkDto update(@PathVariable Long id, @Valid @RequestBody MarkUpdateRequest r) { return service.update(id, r); }

    @PostMapping("/submit/{subjectId}")
    @PreAuthorize("hasRole('FACULTY')")
    public Map<String, Object> submit(@PathVariable Long subjectId) {
        int count = service.submit(subjectId);
        return Map.of("message", "Marks submitted and results generated", "submitted", count);
    }
}
