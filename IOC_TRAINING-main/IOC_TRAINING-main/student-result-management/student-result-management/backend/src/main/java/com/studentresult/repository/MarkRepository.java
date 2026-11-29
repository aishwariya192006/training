package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface MarkRepository extends JpaRepository<Mark, Long> {
    Optional<Mark> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    List<Mark> findBySubjectId(Long subjectId);
    List<Mark> findBySubmittedTrue();
    boolean existsBySubjectId(Long subjectId);
    void deleteByStudentId(Long studentId);

    @Query("select m from Mark m where m.student.id = :sid and m.subject.semester.id = :semId and m.submitted = true")
    List<Mark> findSubmittedBySemester(@Param("sid") Long studentId, @Param("semId") Long semesterId);

    @Query("select m from Mark m where m.student.id = :sid and m.subject.semester.semesterNumber <= :num and m.submitted = true")
    List<Mark> findSubmittedUpTo(@Param("sid") Long studentId, @Param("num") Integer semesterNumber);
}
