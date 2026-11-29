package com.studentresult.controller;

import com.studentresult.dto.Dtos.*;
import com.studentresult.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/results")
@RequiredArgsConstructor
public class ResultController {
    private final ResultService service;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ResultDto> all(@RequestParam(required = false) Long semesterId,
                               @RequestParam(required = false) Long departmentId) {
        return service.list(semesterId, departmentId);
    }

    @GetMapping("/student/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public List<ResultDto> forStudent(@PathVariable Long id) { return service.forStudent(id); }

    @PostMapping("/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> publish(@Valid @RequestBody PublishRequest r) {
        int count = service.publish(r);
        return Map.of("message", count + " result(s) published", "published", count);
    }
}
