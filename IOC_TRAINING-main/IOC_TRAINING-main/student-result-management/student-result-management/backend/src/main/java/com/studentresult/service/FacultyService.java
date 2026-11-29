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
public class FacultyService {
    private final FacultyRepository facultyRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final SubjectRepository subjectRepo;
    private final FacultySubjectRepository fsRepo;
    private final NotificationRepository notifRepo;
    private final PasswordEncoder encoder;
    private final NotificationService notifications;

    @Transactional(readOnly = true)
    public List<FacultyDto> list() {
        return facultyRepo.findAll().stream().map(this::toDto).toList();
    }

    public FacultyDto create(FacultyRequest r) {
        String emp = r.employeeId().trim();
        if (facultyRepo.existsByEmployeeId(emp) || userRepo.existsByUsername(emp)) {
            throw ApiException.bad("Employee ID already exists");
        }
        User u = new User();
        u.setUsername(emp);
        u.setPassword(encoder.encode(blank(r.password()) ? emp : r.password()));
        u.setRole(Role.FACULTY);
        u.setName(r.name().trim());
        u.setEmail(r.email());
        userRepo.save(u);

        Faculty f = new Faculty();
        f.setUser(u);
        fill(f, r);
        facultyRepo.save(f);
        notifications.log("Faculty added: " + f.getName() + " (" + emp + ")");
        return toDto(f);
    }

    public FacultyDto update(Long id, FacultyRequest r) {
        Faculty f = find(id);
        String emp = r.employeeId().trim();
        if (facultyRepo.existsByEmployeeIdAndIdNot(emp, id)) throw ApiException.bad("Employee ID already exists");
        User u = f.getUser();
        if (!f.getEmployeeId().equals(emp)) {
            if (userRepo.existsByUsername(emp)) throw ApiException.bad("Employee ID already exists");
            u.setUsername(emp);
        }
        u.setName(r.name().trim());
        u.setEmail(r.email());
        if (!blank(r.password())) u.setPassword(encoder.encode(r.password()));
        userRepo.save(u);
        fill(f, r);
        facultyRepo.save(f);
        return toDto(f);
    }

    public void delete(Long id) {
        Faculty f = find(id);
        fsRepo.deleteByFacultyId(id);
        User u = f.getUser();
        facultyRepo.delete(f);
        if (u != null) {
            notifRepo.deleteByUserId(u.getId());
            userRepo.delete(u);
        }
        notifications.log("Faculty removed: " + f.getName());
    }

    public AssignmentDto assign(AssignRequest r) {
        Faculty f = find(r.facultyId());
        Subject s = subjectRepo.findById(r.subjectId()).orElseThrow(() -> ApiException.notFound("Subject not found"));
        if (fsRepo.existsByFacultyIdAndSubjectId(f.getId(), s.getId())) {
            throw ApiException.bad("Subject is already assigned to this faculty");
        }
        FacultySubject fs = new FacultySubject();
        fs.setFaculty(f);
        fs.setSubject(s);
        fsRepo.save(fs);
        notifications.log(s.getCode() + " assigned to " + f.getName());
        return Mapper.assignment(fs);
    }

    public void unassign(Long assignmentId) {
        if (!fsRepo.existsById(assignmentId)) throw ApiException.notFound("Assignment not found");
        fsRepo.deleteById(assignmentId);
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> assignments() {
        return fsRepo.findAll().stream().map(Mapper::assignment).toList();
    }

    private FacultyDto toDto(Faculty f) {
        List<AssignmentDto> as = fsRepo.findByFacultyId(f.getId()).stream().map(Mapper::assignment).toList();
        return new FacultyDto(f.getId(), f.getEmployeeId(), f.getName(), f.getEmail(), f.getPhone(),
                f.getDepartment().getId(), f.getDepartment().getName(), as);
    }

    private Faculty find(Long id) {
        return facultyRepo.findById(id).orElseThrow(() -> ApiException.notFound("Faculty not found"));
    }

    private void fill(Faculty f, FacultyRequest r) {
        f.setEmployeeId(r.employeeId().trim());
        f.setName(r.name().trim());
        f.setEmail(r.email());
        f.setPhone(r.phone());
        f.setDepartment(deptRepo.findById(r.departmentId()).orElseThrow(() -> ApiException.notFound("Department not found")));
    }

    private boolean blank(String x) {
        return x == null || x.isBlank();
    }
}
