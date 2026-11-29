package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/faculty")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class FacultyController {
    private final FacultyService service;

    @GetMapping
    public List<FacultyDto> all() { return service.list(); }

    @PostMapping
    public FacultyDto create(@Valid @RequestBody FacultyRequest r) { return service.create(r); }

    @PutMapping("/{id}")
    public FacultyDto update(@PathVariable Long id, @Valid @RequestBody FacultyRequest r) { return service.update(id, r); }

    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Faculty deleted");
    }

    @GetMapping("/assignments")
    public List<AssignmentDto> assignments() { return service.assignments(); }

    @PostMapping("/assign")
    public AssignmentDto assign(@Valid @RequestBody AssignRequest r) { return service.assign(r); }

    @DeleteMapping("/assign/{id}")
    public Map<String, String> unassign(@PathVariable Long id) {
        service.unassign(id);
        return Map.of("message", "Subject removed from faculty");
    }
}
