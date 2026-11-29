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

/** Generates results (total, SGPA, CGPA, PASS/FAIL) from submitted marks and publishes them. */
@Service
@RequiredArgsConstructor
@Transactional
public class ResultService {
    private final ResultRepository resultRepo;
    private final MarkRepository markRepo;
    private final StudentRepository studentRepo;
    private final SemesterRepository semRepo;
    private final GradingService grading;
    private final NotificationService notifications;

    /** Re-calculates the result of one student for one semester from the submitted marks. */
    public void recalc(Student student, Semester semester) {
        List<Mark> semMarks = markRepo.findSubmittedBySemester(student.getId(), semester.getId());
        Optional<ExamResult> existing = resultRepo.findByStudentIdAndSemesterId(student.getId(), semester.getId());
        if (semMarks.isEmpty()) {
            existing.ifPresent(resultRepo::delete);
            return;
        }
        ExamResult r = existing.orElseGet(() -> {
            ExamResult x = new ExamResult();
            x.setStudent(student);
            x.setSemester(semester);
            return x;
        });
        r.setTotalMarks(semMarks.stream().mapToInt(Mark::getTotalMarks).sum());
        r.setSgpa(gpa(semMarks));
        r.setCgpa(gpa(markRepo.findSubmittedUpTo(student.getId(), semester.getSemesterNumber())));
        r.setStatus(semMarks.stream().anyMatch(m -> "FAIL".equals(m.getStatus())) ? "FAIL" : "PASS");
        resultRepo.save(r);
    }

    /** Credit weighted grade point average. */
    private double gpa(List<Mark> marks) {
        int credits = marks.stream().mapToInt(m -> m.getSubject().getCredits()).sum();
        if (credits == 0) return 0.0;
        double points = marks.stream().mapToDouble(m -> m.getGradePoint() * m.getSubject().getCredits()).sum();
        return Math.round(points / credits * 100.0) / 100.0;
    }

    /** Used when the admin changes grading rules / pass mark. */
    public void recalcAll() {
        List<Mark> all = markRepo.findAll();
        all.forEach(grading::apply);
        markRepo.saveAll(all);
        Set<String> done = new HashSet<>();
        for (Mark m : all) {
            if (!m.isSubmitted()) continue;
            Semester sem = m.getSubject().getSemester();
            if (done.add(m.getStudent().getId() + "-" + sem.getId())) recalc(m.getStudent(), sem);
        }
    }

    @Transactional(readOnly = true)
    public List<ResultDto> list(Long semesterId, Long departmentId) {
        return resultRepo.search(semesterId, departmentId).stream().map(this::toDto).toList();
    }

    /** Admin sees every result of a student, a student only sees his own PUBLISHED results. */
    @Transactional(readOnly = true)
    public List<ResultDto> forStudent(Long studentId) {
        Student s = studentRepo.findById(studentId).orElseThrow(() -> ApiException.notFound("Student not found"));
        boolean isStudent = CurrentUser.has("STUDENT");
        if (isStudent && !s.getUser().getUsername().equals(CurrentUser.username())) {
            throw ApiException.forbidden("You can only view your own results");
        }
        return resultRepo.findByStudentId(studentId).stream()
                .filter(r -> !isStudent || r.isPublished())
                .sorted(Comparator.comparing(r -> r.getSemester().getSemesterNumber()))
                .map(this::toDto).toList();
    }

    public int publish(PublishRequest req) {
        Semester sem = semRepo.findById(req.semesterId()).orElseThrow(() -> ApiException.notFound("Semester not found"));
        List<ExamResult> pending = resultRepo.search(req.semesterId(), req.departmentId()).stream()
                .filter(r -> !r.isPublished()).toList();
        if (pending.isEmpty()) throw ApiException.bad("No unpublished results found for the selected filter");
        LocalDateTime now = LocalDateTime.now();
        for (ExamResult r : pending) {
            r.setPublished(true);
            r.setPublishedAt(now);
            resultRepo.save(r);
            notifications.notifyUser(r.getStudent().getUser(),
                    "Semester " + sem.getSemesterNumber() + " results have been published. SGPA: " + r.getSgpa());
        }
        notifications.log("Published " + pending.size() + " result(s) for " + sem.getName());
        return pending.size();
    }

    public boolean isPublished(Long studentId, Long semesterId) {
        return resultRepo.findByStudentIdAndSemesterId(studentId, semesterId).map(ExamResult::isPublished).orElse(false);
    }

    public ResultDto toDto(ExamResult r) {
        Student s = r.getStudent();
        List<MarkDto> subjects = markRepo.findSubmittedBySemester(s.getId(), r.getSemester().getId())
                .stream().sorted(Comparator.comparing(m -> m.getSubject().getCode())).map(Mapper::mark).toList();
        return new ResultDto(r.getId(), s.getId(), s.getRegisterNumber(), s.getName(), s.getDepartment().getName(),
                r.getSemester().getId(), r.getSemester().getSemesterNumber(), r.getTotalMarks(), r.getSgpa(),
                r.getCgpa(), r.getStatus(), r.isPublished(), subjects);
    }
}
