package com.pulsequeue.worker.service;

import com.pulsequeue.common.dto.JobDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class RetryService {
    
    private final JobExecutor jobExecutor;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);
    
    public boolean shouldRetry(JobDto job) {
        if (job.getRetryPolicy() == null) {
            return false;
        }
        
        int currentRetry = job.getCurrentRetryCount() != null ? job.getCurrentRetryCount() : 0;
        return currentRetry < job.getRetryPolicy().getMaxRetries();
    }
    
    public long calculateRetryDelay(JobDto job) {
        if (job.getRetryPolicy() == null) {
            return 0;
        }
        
        int currentRetry = job.getCurrentRetryCount() != null ? job.getCurrentRetryCount() : 0;
        int initialDelay = job.getRetryPolicy().getInitialDelaySeconds();
        double multiplier = job.getRetryPolicy().getBackoffMultiplier();
        int maxDelay = job.getRetryPolicy().getMaxDelaySeconds();
        
        long delay = (long) (initialDelay * Math.pow(multiplier, currentRetry));
        return Math.min(delay, maxDelay) * 1000;
    }
    
    public void scheduleRetry(JobDto job, long delayMs) {
        job.setCurrentRetryCount((job.getCurrentRetryCount() != null ? job.getCurrentRetryCount() : 0) + 1);
        
        scheduler.schedule(() -> {
            log.info("Retrying job: {} (attempt {})", job.getId(), job.getCurrentRetryCount());
            jobExecutor.executeJob(job);
        }, delayMs, TimeUnit.MILLISECONDS);
    }
}
