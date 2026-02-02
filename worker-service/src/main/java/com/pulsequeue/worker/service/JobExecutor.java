package com.pulsequeue.worker.service;

import com.pulsequeue.common.dto.JobDto;
import com.pulsequeue.common.dto.JobStatus;
import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobExecutor {
    
    private final DistributedLockService lockService;
    private final RetryService retryService;
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;
    
    @Async
    public void executeJob(JobDto job) {
        String lockKey = "job:lock:" + job.getId();
        
        if (!lockService.acquireLock(lockKey, 300)) {
            log.warn("Could not acquire lock for job: {}", job.getId());
            return;
        }
        
        try {
            log.info("Executing job: {} (attempt {})", job.getId(), job.getCurrentRetryCount() + 1);
            
            publishJobEvent(job, JobEventType.JOB_STARTED);
            
            long startTime = System.currentTimeMillis();
            boolean success = executeJobLogic(job);
            long duration = System.currentTimeMillis() - startTime;
            
            if (success) {
                handleSuccess(job, duration);
            } else {
                handleFailure(job, "Job execution failed", null, duration);
            }
        } catch (Exception e) {
            log.error("Error executing job: {}", job.getId(), e);
            handleFailure(job, e.getMessage(), getStackTrace(e), 0);
        } finally {
            lockService.releaseLock(lockKey);
        }
    }
    
    private boolean executeJobLogic(JobDto job) {
        try {
            log.info("Processing job payload: {}", job.getPayload());
            
            // Simulate job execution
            int processingTime = (int) (Math.random() * 3000) + 1000;
            TimeUnit.MILLISECONDS.sleep(processingTime);
            
            // Simulate random failures for testing
            double failureRate = 0.1;
            if (Math.random() < failureRate) {
                throw new RuntimeException("Simulated job failure");
            }
            
            log.info("Job {} completed successfully", job.getId());
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Job interrupted", e);
        }
    }
    
    private void handleSuccess(JobDto job, long duration) {
        JobEvent event = JobEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(JobEventType.JOB_COMPLETED)
                .job(job)
                .timestamp(Instant.now())
                .build();
        
        kafkaTemplate.send("job-results", job.getId(), event);
        log.info("Job {} completed in {}ms", job.getId(), duration);
    }
    
    private void handleFailure(JobDto job, String errorMessage, String stackTrace, long duration) {
        boolean shouldRetry = retryService.shouldRetry(job);
        
        if (shouldRetry) {
            long delay = retryService.calculateRetryDelay(job);
            log.warn("Job {} failed, will retry in {}ms", job.getId(), delay);
            
            JobEvent retryEvent = JobEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType(JobEventType.JOB_RETRY)
                    .job(job)
                    .errorMessage(errorMessage)
                    .stackTrace(stackTrace)
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send("job-results", job.getId(), retryEvent);
            
            // Schedule retry
            retryService.scheduleRetry(job, delay);
        } else {
            log.error("Job {} exhausted all retries, moving to dead letter", job.getId());
            
            JobEvent deadLetterEvent = JobEvent.builder()
                    .eventId(UUID.randomUUID().toString())
                    .eventType(JobEventType.JOB_DEAD_LETTER)
                    .job(job)
                    .errorMessage(errorMessage)
                    .stackTrace(stackTrace)
                    .timestamp(Instant.now())
                    .build();
            
            kafkaTemplate.send("job-results", job.getId(), deadLetterEvent);
        }
    }
    
    private void publishJobEvent(JobDto job, JobEventType eventType) {
        JobEvent event = JobEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .job(job)
                .timestamp(Instant.now())
                .build();
        
        kafkaTemplate.send("job-results", job.getId(), event);
    }
    
    private String getStackTrace(Exception e) {
        StringBuilder sb = new StringBuilder();
        sb.append(e.toString()).append("\n");
        for (StackTraceElement element : e.getStackTrace()) {
            sb.append("\tat ").append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
