package com.studentresult.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.List;

/** All request / response objects of the API grouped in one file for easy reading. */
public class Dtos {

    // ---------- auth ----------
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record LoginResponse(String token, String role, String username, String name, Long profileId) {}

    // ---------- reference data ----------
    public record DepartmentRequest(@NotBlank String code, @NotBlank String name) {}
    public record DepartmentDto(Long id, String code, String name) {}
    public record SemesterDto(Long id, Integer semesterNumber, String name) {}

    // ---------- students ----------
    public record StudentRequest(@NotBlank String registerNumber, @NotBlank String name, String email, String phone,
                                 @NotNull Long departmentId, @NotNull Long semesterId, String password) {}
    public record StudentDto(Long id, String registerNumber, String name, String email, String phone,
                             Long departmentId, String departmentName, Long semesterId, Integer semesterNumber) {}

    // ---------- faculty ----------
    public record FacultyRequest(@NotBlank String employeeId, @NotBlank String name, String email, String phone,
                                 @NotNull Long departmentId, String password) {}
    public record FacultyDto(Long id, String employeeId, String name, String email, String phone,
                             Long departmentId, String departmentName, List<AssignmentDto> assignments) {}
    public record AssignRequest(@NotNull Long facultyId, @NotNull Long subjectId) {}
    public record AssignmentDto(Long id, Long facultyId, String facultyName,
                                Long subjectId, String subjectCode, String subjectName) {}

    // ---------- subjects ----------
    public record SubjectRequest(@NotBlank String code, @NotBlank String name, @NotNull @Min(1) @Max(10) Integer credits,
                                 @NotNull Long departmentId, @NotNull Long semesterId) {}
    public record SubjectDto(Long id, String code, String name, Integer credits, Long departmentId,
                             String departmentName, Long semesterId, Integer semesterNumber) {}

    // ---------- marks ----------
    public record MarkRequest(@NotNull Long studentId, @NotNull Long subjectId,
                              @NotNull @Min(0) Integer internalMarks, @NotNull @Min(0) Integer externalMarks) {}
    public record MarkUpdateRequest(@NotNull @Min(0) Integer internalMarks, @NotNull @Min(0) Integer externalMarks) {}
    public record MarkDto(Long id, Long studentId, String registerNumber, String studentName,
                          Long subjectId, String subjectCode, String subjectName, Integer credits,
                          Integer internalMarks, Integer externalMarks, Integer totalMarks,
                          String grade, Double gradePoint, String status, boolean submitted) {}

    // ---------- results ----------
    public record ResultDto(Long id, Long studentId, String registerNumber, String studentName, String department,
                            Long semesterId, Integer semesterNumber, Integer totalMarks, Double sgpa, Double cgpa,
                            String status, boolean published, List<MarkDto> subjects) {}
    public record PublishRequest(@NotNull Long semesterId, Long departmentId) {}

    // ---------- settings ----------
    public record GradeRuleDto(@NotBlank String grade, @NotNull Integer minMarks, @NotNull Double gradePoint) {}
    public record SettingsDto(@NotNull Integer passMark, @NotEmpty @Valid List<GradeRuleDto> grades) {}

    // ---------- reports ----------
    public record SubjectReport(Long subjectId, String code, String name, int students, int evaluated,
                                double average, int highest, double passPercentage) {}
    public record DepartmentReport(String department, int students, int evaluated, double passPercentage) {}
    public record GradeCount(String grade, long count) {}
    public record ActivityDto(String message, LocalDateTime createdAt) {}
}
