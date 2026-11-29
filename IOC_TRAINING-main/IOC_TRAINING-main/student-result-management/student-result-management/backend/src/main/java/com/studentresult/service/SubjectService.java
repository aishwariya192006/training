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
public class SubjectService {
    private final SubjectRepository subjectRepo;
    private final DepartmentRepository deptRepo;
    private final SemesterRepository semRepo;
    private final FacultyRepository facultyRepo;
    private final FacultySubjectRepository fsRepo;
    private final MarkRepository markRepo;
    private final NotificationService notifications;

    /** Admin sees all subjects, faculty only the subjects assigned to them. */
    @Transactional(readOnly = true)
    public List<SubjectDto> list() {
        if (CurrentUser.has("FACULTY")) {
            Faculty f = facultyRepo.findByUserUsername(CurrentUser.username())
                    .orElseThrow(() -> ApiException.notFound("Faculty profile not found"));
            return fsRepo.findByFacultyId(f.getId()).stream().map(x -> Mapper.subject(x.getSubject())).toList();
        }
        return subjectRepo.findAll().stream().map(Mapper::subject).toList();
    }

    public SubjectDto create(SubjectRequest r) {
        String code = r.code().trim().toUpperCase();
        if (subjectRepo.existsByCode(code)) throw ApiException.bad("Subject code already exists");
        Subject s = new Subject();
        fill(s, r);
        subjectRepo.save(s);
        notifications.log("Subject added: " + s.getCode() + " - " + s.getName());
        return Mapper.subject(s);
    }

    public SubjectDto update(Long id, SubjectRequest r) {
        Subject s = find(id);
        if (subjectRepo.existsByCodeAndIdNot(r.code().trim().toUpperCase(), id)) {
            throw ApiException.bad("Subject code already exists");
        }
        fill(s, r);
        subjectRepo.save(s);
        return Mapper.subject(s);
    }

    public void delete(Long id) {
        Subject s = find(id);
        if (markRepo.existsBySubjectId(id)) {
            throw ApiException.bad("Cannot delete a subject that already has marks entered");
        }
        fsRepo.deleteBySubjectId(id);
        subjectRepo.delete(s);
        notifications.log("Subject removed: " + s.getCode());
    }

    private Subject find(Long id) {
        return subjectRepo.findById(id).orElseThrow(() -> ApiException.notFound("Subject not found"));
    }

    private void fill(Subject s, SubjectRequest r) {
        s.setCode(r.code().trim().toUpperCase());
        s.setName(r.name().trim());
        s.setCredits(r.credits());
        s.setDepartment(deptRepo.findById(r.departmentId()).orElseThrow(() -> ApiException.notFound("Department not found")));
        s.setSemester(semRepo.findById(r.semesterId()).orElseThrow(() -> ApiException.notFound("Semester not found")));
    }
}
