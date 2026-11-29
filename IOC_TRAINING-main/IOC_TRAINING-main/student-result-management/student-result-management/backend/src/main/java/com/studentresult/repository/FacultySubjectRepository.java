package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface FacultySubjectRepository extends JpaRepository<FacultySubject, Long> {
    List<FacultySubject> findByFacultyId(Long facultyId);
    List<FacultySubject> findBySubjectId(Long subjectId);
    boolean existsByFacultyIdAndSubjectId(Long facultyId, Long subjectId);
    void deleteByFacultyId(Long facultyId);
    void deleteBySubjectId(Long subjectId);
}
