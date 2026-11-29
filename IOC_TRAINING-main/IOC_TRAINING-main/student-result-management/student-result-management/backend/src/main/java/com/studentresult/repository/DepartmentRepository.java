package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    boolean existsByCode(String code);
}
