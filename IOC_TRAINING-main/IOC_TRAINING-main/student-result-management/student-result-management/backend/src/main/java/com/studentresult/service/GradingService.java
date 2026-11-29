package com.studentresult.service;

import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;
import com.studentresult.exception.ApiException;
import com.studentresult.repository.*;
import com.studentresult.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/** Grade + pass/fail calculation based on the admin-configured grading rules. */
@Service
@RequiredArgsConstructor
public class GradingService {
    public static final String PASS_MARK_KEY = "pass_mark";

    private final GradeRuleRepository ruleRepo;
    private final SettingRepository settingRepo;

    public int getPassMark() {
        return settingRepo.findById(PASS_MARK_KEY).map(s -> Integer.parseInt(s.getSettingValue())).orElse(40);
    }

    /** Fills total, grade, grade point and PASS/FAIL of a mark entry. */
    public void apply(Mark m) {
        int total = m.getInternalMarks() + m.getExternalMarks();
        m.setTotalMarks(total);
        if (total < getPassMark()) {
            fail(m);
            return;
        }
        GradeRule rule = ruleRepo.findAllByOrderByMinMarksDesc().stream()
                .filter(r -> total >= r.getMinMarks()).findFirst().orElse(null);
        if (rule == null || "F".equalsIgnoreCase(rule.getGrade())) {
            fail(m);
            return;
        }
        m.setGrade(rule.getGrade());
        m.setGradePoint(rule.getGradePoint());
        m.setStatus("PASS");
    }

    private void fail(Mark m) {
        m.setGrade("F");
        m.setGradePoint(0.0);
        m.setStatus("FAIL");
    }
}
