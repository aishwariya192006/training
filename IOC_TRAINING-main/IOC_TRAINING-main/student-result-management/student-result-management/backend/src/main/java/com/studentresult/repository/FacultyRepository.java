package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {
    boolean existsByEmployeeId(String employeeId);
    boolean existsByEmployeeIdAndIdNot(String employeeId, Long id);
    Optional<Faculty> findByUserUsername(String username);
}
