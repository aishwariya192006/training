package com.library.lms;

import com.library.lms.service.FineCalculationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FineCalculationServiceTest {

    private final FineCalculationService service = new FineCalculationService(new BigDecimal("10.00"));

    @Test
    void returnsZeroWhenReturnedOnOrBeforeDueDate() {
        LocalDateTime due = LocalDateTime.of(2026, 12, 10, 14, 0);
        assertEquals(0, service.calculateDaysOverdue(due, due.minusDays(1)));
        assertEquals(new BigDecimal("0.00"), service.calculateFineAmount(0));
    }

    @Test
    void calculatesDailyFineForOverdueReturn() {
        LocalDateTime due = LocalDateTime.of(2026, 12, 1, 10, 0);
        LocalDateTime returned = LocalDateTime.of(2026, 12, 5, 16, 0);
        long days = service.calculateDaysOverdue(due, returned);
        assertEquals(4, days);
        assertEquals(new BigDecimal("40.00"), service.calculateFineAmount(days));
    }
}
