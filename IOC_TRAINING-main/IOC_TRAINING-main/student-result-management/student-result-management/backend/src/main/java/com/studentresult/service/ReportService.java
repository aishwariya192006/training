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

/** Reports and dashboard numbers. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {
    private final StudentRepository studentRepo;
    private final FacultyRepository facultyRepo;
    private final SubjectRepository subjectRepo;
    private final DepartmentRepository deptRepo;
    private final ResultRepository resultRepo;
    private final MarkRepository markRepo;
    private final FacultySubjectRepository fsRepo;
    private final NotificationRepository notifRepo;
    private final GradeRuleRepository ruleRepo;

    // ---------------- reports ----------------
    public List<SubjectReport> subjectReports() {
        List<Subject> subjects = CurrentUser.has("FACULTY")
                ? fsRepo.findByFacultyId(currentFaculty().getId()).stream().map(FacultySubject::getSubject).toList()
                : subjectRepo.findAll();
        return subjects.stream().map(this::subjectReport).toList();
    }

    private SubjectReport subjectReport(Subject s) {
        List<Mark> marks = markRepo.findBySubjectId(s.getId()).stream().filter(Mark::isSubmitted).toList();
        int students = studentRepo.findByDepartmentIdAndSemesterId(s.getDepartment().getId(), s.getSemester().getId()).size();
        double avg = marks.stream().mapToInt(Mark::getTotalMarks).average().orElse(0);
        int high = marks.stream().mapToInt(Mark::getTotalMarks).max().orElse(0);
        return new SubjectReport(s.getId(), s.getCode(), s.getName(), students, marks.size(), round(avg), high, passPct(marks));
    }

    public List<DepartmentReport> departmentReports() {
        List<Mark> submitted = markRepo.findBySubmittedTrue();
        List<DepartmentReport> out = new ArrayList<>();
        for (Department d : deptRepo.findAll()) {
            List<Mark> marks = submitted.stream().filter(m -> m.getStudent().getDepartment().getId().equals(d.getId())).toList();
            int students = (int) studentRepo.findAll().stream().filter(s -> s.getDepartment().getId().equals(d.getId())).count();
            out.add(new DepartmentReport(d.getName(), students, marks.size(), passPct(marks)));
        }
        return out;
    }

    public List<GradeCount> gradeDistribution() {
        Map<String, Long> counts = markRepo.findBySubmittedTrue().stream()
                .collect(Collectors.groupingBy(Mark::getGrade, Collectors.counting()));
        List<GradeCount> out = new ArrayList<>();
        for (GradeRule r : ruleRepo.findAllByOrderByMinMarksDesc()) {
            out.add(new GradeCount(r.getGrade(), counts.getOrDefault(r.getGrade(), 0L)));
        }
        if (out.stream().noneMatch(g -> g.grade().equals("F"))) out.add(new GradeCount("F", counts.getOrDefault("F", 0L)));
        return out;
    }

    // ---------------- dashboards ----------------
    public Map<String, Object> adminDashboard() {
        List<ExamResult> results = resultRepo.findAll();
        long pass = results.stream().filter(r -> "PASS".equals(r.getStatus())).count();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("totalStudents", studentRepo.count());
        m.put("totalFaculty", facultyRepo.count());
        m.put("totalSubjects", subjectRepo.count());
        m.put("totalResults", results.size());
        m.put("passCount", pass);
        m.put("failCount", results.size() - pass);
        m.put("passPercentage", results.isEmpty() ? 0.0 : round(pass * 100.0 / results.size()));
        m.put("gradeDistribution", gradeDistribution());
        m.put("subjectPerformance", subjectReports());
        m.put("recentActivities", notifRepo.findTop10ByUserIsNullOrderByCreatedAtDesc().stream()
                .map(n -> new ActivityDto(n.getMessage(), n.getCreatedAt())).toList());
        return m;
    }

    public Map<String, Object> facultyDashboard() {
        Faculty f = currentFaculty();
        List<Subject> subjects = fsRepo.findByFacultyId(f.getId()).stream().map(FacultySubject::getSubject).toList();
        Set<Long> studentIds = new HashSet<>();
        int submitted = 0, entries = 0;
        for (Subject s : subjects) {
            studentRepo.findByDepartmentIdAndSemesterId(s.getDepartment().getId(), s.getSemester().getId())
                    .forEach(st -> studentIds.add(st.getId()));
            entries += studentRepo.findByDepartmentIdAndSemesterId(s.getDepartment().getId(), s.getSemester().getId()).size();
            submitted += (int) markRepo.findBySubjectId(s.getId()).stream().filter(Mark::isSubmitted).count();
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("facultyName", f.getName());
        m.put("assignedSubjects", subjects.size());
        m.put("totalStudents", studentIds.size());
        m.put("marksSubmitted", submitted);
        m.put("marksPending", entries - submitted);
        m.put("subjects", subjectReports());
        return m;
    }

    public Map<String, Object> studentDashboard() {
        Student s = studentRepo.findByUserUsername(CurrentUser.username())
                .orElseThrow(() -> ApiException.notFound("Student profile not found"));
        List<ExamResult> published = resultRepo.findByStudentId(s.getId()).stream().filter(ExamResult::isPublished)
                .sorted(Comparator.comparing(r -> r.getSemester().getSemesterNumber())).toList();
        ExamResult latest = published.isEmpty() ? null : published.get(published.size() - 1);

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", s.getName());
        m.put("registerNumber", s.getRegisterNumber());
        m.put("department", s.getDepartment().getName());
        m.put("semester", s.getSemester().getSemesterNumber());
        m.put("sgpa", latest == null ? null : latest.getSgpa());
        m.put("cgpa", latest == null ? null : latest.getCgpa());
        m.put("latestResultSemester", latest == null ? null : latest.getSemester().getSemesterNumber());
        m.put("recentResults", latest == null ? List.of()
                : markRepo.findSubmittedBySemester(s.getId(), latest.getSemester().getId()).stream().map(Mapper::mark).toList());
        m.put("trend", published.stream().map(r -> {
            Map<String, Object> t = new LinkedHashMap<>();
            t.put("semester", "Sem " + r.getSemester().getSemesterNumber());
            t.put("sgpa", r.getSgpa());
            t.put("cgpa", r.getCgpa());
            return t;
        }).toList());
        m.put("notifications", notifRepo.findTop10ByUserIdOrderByCreatedAtDesc(s.getUser().getId()).stream()
                .map(n -> new ActivityDto(n.getMessage(), n.getCreatedAt())).toList());
        return m;
    }

    // ---------------- helpers ----------------
    private Faculty currentFaculty() {
        return facultyRepo.findByUserUsername(CurrentUser.username())
                .orElseThrow(() -> ApiException.notFound("Faculty profile not found"));
    }

    private double passPct(List<Mark> marks) {
        if (marks.isEmpty()) return 0.0;
        return round(marks.stream().filter(m -> "PASS".equals(m.getStatus())).count() * 100.0 / marks.size());
    }

    private double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
