package com.studentresult.service;

import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;
import com.studentresult.exception.ApiException;
import com.studentresult.repository.*;
import com.studentresult.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {
    private final StudentRepository studentRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final SemesterRepository semRepo;
    private final MarkRepository markRepo;
    private final ResultRepository resultRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder encoder;
    private final NotificationService notifications;

    @Transactional(readOnly = true)
    public List<StudentDto> list() {
        return studentRepo.findAll().stream().map(Mapper::student).toList();
    }

    @Transactional(readOnly = true)
    public StudentDto me() {
        return studentRepo.findByUserUsername(CurrentUser.username()).map(Mapper::student)
                .orElseThrow(() -> ApiException.notFound("Student profile not found"));
    }

    public StudentDto create(StudentRequest r) {
        String reg = r.registerNumber().trim();
        if (studentRepo.existsByRegisterNumber(reg) || userRepo.existsByUsername(reg)) {
            throw ApiException.bad("Register number already exists");
        }
        User u = new User();
        u.setUsername(reg);
        u.setPassword(encoder.encode(blank(r.password()) ? reg : r.password()));
        u.setRole(Role.STUDENT);
        u.setName(r.name().trim());
        u.setEmail(r.email());
        userRepo.save(u);

        Student s = new Student();
        s.setUser(u);
        fill(s, r);
        studentRepo.save(s);
        notifications.log("Student added: " + s.getName() + " (" + reg + ")");
        return Mapper.student(s);
    }

    public StudentDto update(Long id, StudentRequest r) {
        Student s = find(id);
        String reg = r.registerNumber().trim();
        if (studentRepo.existsByRegisterNumberAndIdNot(reg, id)) {
            throw ApiException.bad("Register number already exists");
        }
        User u = s.getUser();
        if (!s.getRegisterNumber().equals(reg)) {
            if (userRepo.existsByUsername(reg)) throw ApiException.bad("Register number already exists");
            u.setUsername(reg);
        }
        u.setName(r.name().trim());
        u.setEmail(r.email());
        if (!blank(r.password())) u.setPassword(encoder.encode(r.password()));
        userRepo.save(u);
        fill(s, r);
        studentRepo.save(s);
        return Mapper.student(s);
    }

    public void delete(Long id) {
        Student s = find(id);
        markRepo.deleteByStudentId(id);
        resultRepo.deleteByStudentId(id);
        User u = s.getUser();
        studentRepo.delete(s);
        if (u != null) {
            notifRepo.deleteByUserId(u.getId());
            userRepo.delete(u);
        }
        notifications.log("Student removed: " + s.getName() + " (" + s.getRegisterNumber() + ")");
    }

    private Student find(Long id) {
        return studentRepo.findById(id).orElseThrow(() -> ApiException.notFound("Student not found"));
    }

    private void fill(Student s, StudentRequest r) {
        s.setRegisterNumber(r.registerNumber().trim());
        s.setName(r.name().trim());
        s.setEmail(r.email());
        s.setPhone(r.phone());
        s.setDepartment(deptRepo.findById(r.departmentId()).orElseThrow(() -> ApiException.notFound("Department not found")));
        s.setSemester(semRepo.findById(r.semesterId()).orElseThrow(() -> ApiException.notFound("Semester not found")));
    }

    private boolean blank(String x) {
        return x == null || x.isBlank();
    }
}
