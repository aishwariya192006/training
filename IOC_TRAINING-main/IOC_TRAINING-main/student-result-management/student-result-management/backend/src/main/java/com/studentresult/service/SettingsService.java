package com.studentresult.service;

import com.studentresult.dto.Dtos.*;
import com.studentresult.entity.*;
import com.studentresult.exception.ApiException;
import com.studentresult.repository.*;
import com.studentresult.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Admin configurable grading rules and pass mark. */
@Service
@RequiredArgsConstructor
@Transactional
public class SettingsService {
    private final GradeRuleRepository ruleRepo;
    private final SettingRepository settingRepo;
    private final GradingService grading;
    private final ResultService resultService;
    private final NotificationService notifications;

    @Transactional(readOnly = true)
    public SettingsDto get() {
        return new SettingsDto(grading.getPassMark(), ruleRepo.findAllByOrderByMinMarksDesc().stream()
                .map(r -> new GradeRuleDto(r.getGrade(), r.getMinMarks(), r.getGradePoint())).toList());
    }

    public SettingsDto update(SettingsDto dto) {
        if (dto.passMark() < 0 || dto.passMark() > 100) throw ApiException.bad("Pass mark must be between 0 and 100");
        Set<String> seen = new HashSet<>();
        for (GradeRuleDto g : dto.grades()) {
            if (g.minMarks() < 0 || g.minMarks() > 100) throw ApiException.bad("Minimum marks must be between 0 and 100");
            if (g.gradePoint() < 0 || g.gradePoint() > 10) throw ApiException.bad("Grade point must be between 0 and 10");
            if (!seen.add(g.grade().trim().toUpperCase())) throw ApiException.bad("Duplicate grade: " + g.grade());
        }
        settingRepo.save(new AppSetting(GradingService.PASS_MARK_KEY, String.valueOf(dto.passMark())));
        ruleRepo.deleteAll();
        ruleRepo.flush();
        for (GradeRuleDto g : dto.grades()) {
            GradeRule r = new GradeRule();
            r.setGrade(g.grade().trim().toUpperCase());
            r.setMinMarks(g.minMarks());
            r.setGradePoint(g.gradePoint());
            ruleRepo.save(r);
        }
        ruleRepo.flush();
        resultService.recalcAll();
        notifications.log("Grading rules / pass mark updated by admin");
        return get();
    }
}
