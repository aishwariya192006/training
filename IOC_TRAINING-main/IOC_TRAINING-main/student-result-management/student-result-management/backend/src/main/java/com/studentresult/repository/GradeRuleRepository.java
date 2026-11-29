package com.studentresult.repository;

import com.studentresult.entity.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;

public interface GradeRuleRepository extends JpaRepository<GradeRule, Long> {
    List<GradeRule> findAllByOrderByMinMarksDesc();
}
