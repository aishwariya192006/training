package com.studentresult.config;

import com.studentresult.entity.*;
import com.studentresult.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Runs once on start-up. Fills the empty database with the reference data (departments, semesters,
 * grading rules) and a small set of sample users so that every role can login immediately.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final SemesterRepository semRepo;
    private final StudentRepository studentRepo;
    private final FacultyRepository facultyRepo;
    private final SubjectRepository subjectRepo;
    private final FacultySubjectRepository fsRepo;
    private final GradeRuleRepository ruleRepo;
    private final SettingRepository settingRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (semRepo.count() == 0) {
            for (int i = 1; i <= 8; i++) {
                Semester s = new Semester();
                s.setSemesterNumber(i);
                s.setName("Semester " + i);
                semRepo.save(s);
            }
        }
        if (ruleRepo.count() == 0) {
            addRule("O", 90, 10);
            addRule("A+", 80, 9);
            addRule("A", 70, 8);
            addRule("B+", 60, 7);
            addRule("B", 50, 6);
            addRule("C", 40, 5);
            addRule("F", 0, 0);
            settingRepo.save(new AppSetting("pass_mark", "40"));
        }
        if (userRepo.count() > 0) return;

        Department cse = dept("CSE", "Computer Science and Engineering");
        dept("ECE", "Electronics and Communication Engineering");
        dept("MECH", "Mechanical Engineering");
        dept("IT", "Information Technology");
        Semester sem3 = semRepo.findAll().stream().filter(s -> s.getSemesterNumber() == 3).findFirst().orElseThrow();

        user("admin", "admin123", Role.ADMIN, "System Administrator", "admin@college.edu");

        Faculty f1 = faculty("FAC001", "Dr. Priya Raman", "priya@college.edu", "9876500001", cse);
        Faculty f2 = faculty("FAC002", "Prof. Arun Kumar", "arun@college.edu", "9876500002", cse);

        Map<String, String> names = new java.util.LinkedHashMap<>();
        names.put("CS2101", "Aarav Sharma");
        names.put("CS2102", "Divya Lakshmi");
        names.put("CS2103", "Karthik Raja");
        names.put("CS2104", "Meena Kumari");
        names.put("CS2105", "Rohit Verma");
        names.put("CS2106", "Sneha Iyer");
        int i = 1;
        for (var e : names.entrySet()) {
            User u = user(e.getKey(), "student123", Role.STUDENT, e.getValue(), e.getKey().toLowerCase() + "@college.edu");
            Student s = new Student();
            s.setRegisterNumber(e.getKey());
            s.setName(e.getValue());
            s.setEmail(u.getEmail());
            s.setPhone("98765" + String.format("%05d", 100 + i++));
            s.setDepartment(cse);
            s.setSemester(sem3);
            s.setUser(u);
            studentRepo.save(s);
        }

        assign(f1, subject("CS301", "Data Structures", 4, cse, sem3));
        assign(f1, subject("CS302", "Database Management Systems", 4, cse, sem3));
        assign(f1, subject("CS303", "Operating Systems", 3, cse, sem3));
        assign(f2, subject("CS304", "Discrete Mathematics", 3, cse, sem3));
        assign(f2, subject("CS305", "Object Oriented Programming with Java", 3, cse, sem3));
    }

    private void addRule(String grade, int min, double point) {
        GradeRule r = new GradeRule();
        r.setGrade(grade);
        r.setMinMarks(min);
        r.setGradePoint(point);
        ruleRepo.save(r);
    }

    private Department dept(String code, String name) {
        Department d = new Department();
        d.setCode(code);
        d.setName(name);
        return deptRepo.save(d);
    }

    private User user(String username, String password, Role role, String name, String email) {
        User u = new User();
        u.setUsername(username);
        u.setPassword(encoder.encode(password));
        u.setRole(role);
        u.setName(name);
        u.setEmail(email);
        return userRepo.save(u);
    }

    private Faculty faculty(String empId, String name, String email, String phone, Department d) {
        Faculty f = new Faculty();
        f.setEmployeeId(empId);
        f.setName(name);
        f.setEmail(email);
        f.setPhone(phone);
        f.setDepartment(d);
        f.setUser(user(empId, "faculty123", Role.FACULTY, name, email));
        return facultyRepo.save(f);
    }

    private Subject subject(String code, String name, int credits, Department d, Semester s) {
        Subject sub = new Subject();
        sub.setCode(code);
        sub.setName(name);
        sub.setCredits(credits);
        sub.setDepartment(d);
        sub.setSemester(s);
        return subjectRepo.save(sub);
    }

    private void assign(Faculty f, Subject s) {
        FacultySubject fs = new FacultySubject();
        fs.setFaculty(f);
        fs.setSubject(s);
        fsRepo.save(fs);
    }
}
