package com.library.lms.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
public class FineCalculationService {

    private final BigDecimal dailyFineRate;

    public FineCalculationService(@Value("${app.library.daily-fine-rate:10.00}") BigDecimal dailyFineRate) {
        this.dailyFineRate = dailyFineRate;
    }

    public long calculateDaysOverdue(LocalDateTime dueAt, LocalDateTime referenceTime) {
        if (dueAt == null || referenceTime == null || !referenceTime.isAfter(dueAt)) {
            return 0;
        }
        long days = ChronoUnit.DAYS.between(dueAt.toLocalDate(), referenceTime.toLocalDate());
        return Math.max(0, days);
    }

    public BigDecimal calculateFineAmount(long daysOverdue) {
        if (daysOverdue <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return dailyFineRate.multiply(BigDecimal.valueOf(daysOverdue)).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getDailyFineRate() {
        return dailyFineRate.setScale(2, RoundingMode.HALF_UP);
    }
}
