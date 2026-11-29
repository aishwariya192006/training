package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface ResultRepository extends JpaRepository<ExamResult, Long> {
    Optional<ExamResult> findByStudentIdAndSemesterId(Long studentId, Long semesterId);
    List<ExamResult> findByStudentId(Long studentId);
    void deleteByStudentId(Long studentId);

    @Query("select r from ExamResult r where (:semId is null or r.semester.id = :semId) and (:deptId is null or r.student.department.id = :deptId) order by r.student.registerNumber")
    List<ExamResult> search(@Param("semId") Long semesterId, @Param("deptId") Long departmentId);
}
