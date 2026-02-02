package com.pulsequeue.scheduler.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class CronServiceTest {
    
    private CronService cronService;
    
    @BeforeEach
    void setUp() {
        cronService = new CronService();
    }
    
    @Test
    void shouldParseValidCronExpression() {
        String cron = "0 0 0 * * ?"; // Daily at midnight
        
        assertTrue(cronService.isValidCronExpression(cron));
    }
    
    @Test
    void shouldRejectInvalidCronExpression() {
        String cron = "invalid cron";
        
        assertFalse(cronService.isValidCronExpression(cron));
    }
    
    @Test
    void shouldCalculateNextExecution() {
        String cron = "0 0 12 * * ?"; // Daily at noon
        Instant now = Instant.parse("2024-01-01T10:00:00Z");
        
        Instant next = cronService.getNextExecution(cron, now);
        
        assertNotNull(next);
        assertTrue(next.isAfter(now));
    }
    
    @Test
    void shouldReturnNullForInvalidCron() {
        String cron = "invalid";
        Instant now = Instant.now();
        
        Instant next = cronService.getNextExecution(cron, now);
        
        assertNull(next);
    }
}
