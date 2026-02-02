package com.pulsequeue.scheduler.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
@Slf4j
public class CronService {
    
    public Instant getNextExecution(String cronExpression, Instant from) {
        try {
            CronExpression cron = CronExpression.parse(cronExpression);
            ZonedDateTime fromZoned = ZonedDateTime.ofInstant(from, ZoneId.systemDefault());
            ZonedDateTime next = cron.next(fromZoned);
            return next != null ? next.toInstant() : null;
        } catch (Exception e) {
            log.error("Invalid cron expression: {}", cronExpression, e);
            return null;
        }
    }
    
    public boolean isValidCronExpression(String cronExpression) {
        try {
            CronExpression.parse(cronExpression);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
