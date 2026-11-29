package com.studentresult.service;

import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;

/** Converts entities to DTOs. */
public final class Mapper {
    private Mapper() {}

    public static DepartmentDto department(Department d) {
        return new DepartmentDto(d.getId(), d.getCode(), d.getName());
    }

    public static SemesterDto semester(Semester s) {
        return new SemesterDto(s.getId(), s.getSemesterNumber(), s.getName());
    }

    public static StudentDto student(Student s) {
        return new StudentDto(s.getId(), s.getRegisterNumber(), s.getName(), s.getEmail(), s.getPhone(),
                s.getDepartment().getId(), s.getDepartment().getName(),
                s.getSemester().getId(), s.getSemester().getSemesterNumber());
    }

    public static SubjectDto subject(Subject s) {
        return new SubjectDto(s.getId(), s.getCode(), s.getName(), s.getCredits(),
                s.getDepartment().getId(), s.getDepartment().getName(),
                s.getSemester().getId(), s.getSemester().getSemesterNumber());
    }

    public static AssignmentDto assignment(FacultySubject fs) {
        return new AssignmentDto(fs.getId(), fs.getFaculty().getId(), fs.getFaculty().getName(),
                fs.getSubject().getId(), fs.getSubject().getCode(), fs.getSubject().getName());
    }

    public static MarkDto mark(Mark m) {
        Student st = m.getStudent();
        Subject sub = m.getSubject();
        return new MarkDto(m.getId(), st.getId(), st.getRegisterNumber(), st.getName(),
                sub.getId(), sub.getCode(), sub.getName(), sub.getCredits(),
                m.getInternalMarks(), m.getExternalMarks(), m.getTotalMarks(),
                m.getGrade(), m.getGradePoint(), m.getStatus(), m.isSubmitted());
    }

    /** A student row with no marks entered yet. */
    public static MarkDto emptyRow(Student st, Subject sub) {
        return new MarkDto(null, st.getId(), st.getRegisterNumber(), st.getName(),
                sub.getId(), sub.getCode(), sub.getName(), sub.getCredits(),
                null, null, null, null, null, null, false);
    }
}
