package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByRegisterNumber(String registerNumber);
    boolean existsByRegisterNumberAndIdNot(String registerNumber, Long id);
    Optional<Student> findByUserUsername(String username);
    List<Student> findByDepartmentIdAndSemesterId(Long departmentId, Long semesterId);
}
