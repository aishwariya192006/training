package com.studentresult.service;

import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;
import com.studentresult.exception.ApiException;
import com.studentresult.repository.*;
import com.studentresult.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MarkService {
    public static final int MAX_INTERNAL = 40;
    public static final int MAX_EXTERNAL = 60;

    private final MarkRepository markRepo;
    private final StudentRepository studentRepo;
    private final SubjectRepository subjectRepo;
    private final FacultyRepository facultyRepo;
    private final FacultySubjectRepository fsRepo;
    private final GradingService grading;
    private final ResultService resultService;
    private final NotificationService notifications;

    /** All students of the subject (same department + semester) with their marks if already entered. */
    @Transactional(readOnly = true)
    public List<MarkDto> studentsForSubject(Long subjectId) {
        checkAccess(subjectId);
        Subject sub = findSubject(subjectId);
        Map<Long, Mark> byStudent = markRepo.findBySubjectId(subjectId).stream()
                .collect(Collectors.toMap(m -> m.getStudent().getId(), m -> m));
        return studentRepo.findByDepartmentIdAndSemesterId(sub.getDepartment().getId(), sub.getSemester().getId())
                .stream().sorted(Comparator.comparing(Student::getRegisterNumber))
                .map(st -> byStudent.containsKey(st.getId()) ? Mapper.mark(byStudent.get(st.getId())) : Mapper.emptyRow(st, sub))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MarkDto> list(Long subjectId) {
        List<Mark> marks;
        if (subjectId != null) {
            checkAccess(subjectId);
            marks = markRepo.findBySubjectId(subjectId);
        } else if (CurrentUser.has("FACULTY")) {
            Set<Long> ids = fsRepo.findByFacultyId(currentFaculty().getId()).stream()
                    .map(x -> x.getSubject().getId()).collect(Collectors.toSet());
            marks = markRepo.findAll().stream().filter(m -> ids.contains(m.getSubject().getId())).toList();
        } else {
            marks = markRepo.findAll();
        }
        return marks.stream().map(Mapper::mark).toList();
    }

    public MarkDto save(MarkRequest r) {
        checkAccess(r.subjectId());
        Subject sub = findSubject(r.subjectId());
        Student st = studentRepo.findById(r.studentId()).orElseThrow(() -> ApiException.notFound("Student not found"));
        if (!st.getDepartment().getId().equals(sub.getDepartment().getId())
                || !st.getSemester().getId().equals(sub.getSemester().getId())) {
            throw ApiException.bad(st.getRegisterNumber() + " does not study " + sub.getCode());
        }
        if (r.internalMarks() > MAX_INTERNAL) throw ApiException.bad("Internal marks cannot exceed " + MAX_INTERNAL);
        if (r.externalMarks() > MAX_EXTERNAL) throw ApiException.bad("External marks cannot exceed " + MAX_EXTERNAL);
        if (resultService.isPublished(st.getId(), sub.getSemester().getId())) {
            throw ApiException.bad("Result is already published - marks are locked");
        }

        Mark m = markRepo.findByStudentIdAndSubjectId(st.getId(), sub.getId()).orElseGet(() -> {
            Mark x = new Mark();
            x.setStudent(st);
            x.setSubject(sub);
            return x;
        });
        m.setInternalMarks(r.internalMarks());
        m.setExternalMarks(r.externalMarks());
        m.setUpdatedAt(LocalDateTime.now());
        grading.apply(m);
        markRepo.save(m);
        if (m.isSubmitted()) resultService.recalc(st, sub.getSemester());
        return Mapper.mark(m);
    }

    public List<MarkDto> saveAll(List<MarkRequest> requests) {
        return requests.stream().map(this::save).toList();
    }

    public MarkDto update(Long id, MarkUpdateRequest r) {
        Mark m = markRepo.findById(id).orElseThrow(() -> ApiException.notFound("Mark entry not found"));
        return save(new MarkRequest(m.getStudent().getId(), m.getSubject().getId(), r.internalMarks(), r.externalMarks()));
    }

    /** Faculty submits the marks of a subject -> results are generated automatically. */
    public int submit(Long subjectId) {
        checkAccess(subjectId);
        Subject sub = findSubject(subjectId);
        List<Student> students = studentRepo.findByDepartmentIdAndSemesterId(sub.getDepartment().getId(), sub.getSemester().getId());
        if (students.isEmpty()) throw ApiException.bad("No students found for this subject");
        List<Mark> marks = markRepo.findBySubjectId(subjectId);
        if (marks.size() < students.size()) {
            throw ApiException.bad("Marks are not entered for " + (students.size() - marks.size()) + " student(s)");
        }
        int count = 0;
        for (Mark m : marks) {
            if (!m.isSubmitted()) {
                m.setSubmitted(true);
                count++;
            }
        }
        markRepo.saveAll(marks);
        for (Mark m : marks) resultService.recalc(m.getStudent(), sub.getSemester());
        notifications.log("Marks submitted for " + sub.getCode() + " - " + sub.getName() + " (" + marks.size() + " students)");
        return count;
    }

    // ---------- helpers ----------
    private Subject findSubject(Long id) {
        return subjectRepo.findById(id).orElseThrow(() -> ApiException.notFound("Subject not found"));
    }

    private Faculty currentFaculty() {
        return facultyRepo.findByUserUsername(CurrentUser.username())
                .orElseThrow(() -> ApiException.forbidden("Faculty profile not found"));
    }

    /** Faculty can only work on the subjects assigned to them. */
    private void checkAccess(Long subjectId) {
        if (CurrentUser.has("FACULTY") && !fsRepo.existsByFacultyIdAndSubjectId(currentFaculty().getId(), subjectId)) {
            throw ApiException.forbidden("You are not assigned to this subject");
        }
    }
}
