package com.pulsequeue.job.service;

import com.pulsequeue.common.dto.JobDto;
import com.pulsequeue.common.dto.JobStatus;
import com.pulsequeue.common.dto.JobType;
import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import com.pulsequeue.job.dto.CreateJobRequest;
import com.pulsequeue.job.entity.DeadLetterJob;
import com.pulsequeue.job.entity.Job;
import com.pulsequeue.job.entity.JobExecution;
import com.pulsequeue.job.entity.RetryPolicy;
import com.pulsequeue.job.mapper.JobMapper;
import com.pulsequeue.job.repository.DeadLetterJobRepository;
import com.pulsequeue.job.repository.JobExecutionRepository;
import com.pulsequeue.job.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {
    
    private final JobRepository jobRepository;
    private final JobExecutionRepository jobExecutionRepository;
    private final DeadLetterJobRepository deadLetterJobRepository;
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;
    private final IdempotencyService idempotencyService;
    private final JobMapper jobMapper;
    
    @Transactional
    public JobDto createJob(CreateJobRequest request, String userId, String idempotencyKey) {
        if (idempotencyKey != null && idempotencyService.isDuplicate(idempotencyKey)) {
            log.info("Duplicate request detected for idempotency key: {}", idempotencyKey);
            throw new IllegalArgumentException("Duplicate request");
        }
        
        Job job = Job.builder()
                .name(request.getName())
                .type(request.getType())
                .status(JobStatus.PENDING)
                .payload(request.getPayload())
                .cronExpression(request.getCronExpression())
                .scheduledAt(request.getScheduledAt())
                .userId(userId)
                .timeoutSeconds(request.getTimeoutSeconds())
                .currentRetryCount(0)
                .build();
        
        job = jobRepository.save(job);
        
        if (request.getRetryPolicy() != null) {
            RetryPolicy retryPolicy = RetryPolicy.builder()
                    .job(job)
                    .maxRetries(request.getRetryPolicy().getMaxRetries())
                    .initialDelaySeconds(request.getRetryPolicy().getInitialDelaySeconds())
                    .backoffMultiplier(request.getRetryPolicy().getBackoffMultiplier())
                    .maxDelaySeconds(request.getRetryPolicy().getMaxDelaySeconds())
                    .build();
            job.setRetryPolicy(retryPolicy);
            job = jobRepository.save(job);
        }
        
        if (idempotencyKey != null) {
            idempotencyService.markProcessed(idempotencyKey);
        }
        
        publishJobEvent(job, JobEventType.JOB_CREATED);
        log.info("Job created: {} with type: {}", job.getId(), job.getType());
        
        return jobMapper.toDto(job);
    }
    
    @Transactional(readOnly = true)
    public JobDto getJob(String jobId, String userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        
        if (!job.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized access to job");
        }
        
        return jobMapper.toDto(job);
    }
    
    @Transactional(readOnly = true)
    public Page<JobDto> getUserJobs(String userId, Pageable pageable) {
        return jobRepository.findByUserId(userId, pageable)
                .map(jobMapper::toDto);
    }
    
    @Transactional
    public void updateJobStatus(String jobId, JobStatus status, String errorMessage) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        
        job.setStatus(status);
        if (errorMessage != null) {
            job.setErrorMessage(errorMessage);
        }
        jobRepository.save(job);
        
        JobEventType eventType = switch (status) {
            case RUNNING -> JobEventType.JOB_STARTED;
            case COMPLETED -> JobEventType.JOB_COMPLETED;
            case FAILED -> JobEventType.JOB_FAILED;
            case DEAD_LETTER -> JobEventType.JOB_DEAD_LETTER;
            default -> null;
        };
        
        if (eventType != null) {
            publishJobEvent(job, eventType);
        }
    }
    
    @Transactional
    public void recordExecution(String jobId, int attemptNumber, boolean success, 
                                String errorMessage, String stackTrace, long durationMs) {
        JobExecution execution = JobExecution.builder()
                .jobId(jobId)
                .attemptNumber(attemptNumber)
                .success(success)
                .errorMessage(errorMessage)
                .stackTrace(stackTrace)
                .completedAt(Instant.now())
                .durationMs(durationMs)
                .build();
        
        jobExecutionRepository.save(execution);
    }
    
    @Transactional
    public void moveToDeadLetter(String jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Job not found"));
        
        DeadLetterJob deadLetterJob = DeadLetterJob.builder()
                .originalJobId(job.getId())
                .jobName(job.getName())
                .payload(job.getPayload())
                .failureReason(job.getErrorMessage())
                .totalAttempts(job.getCurrentRetryCount())
                .build();
        
        deadLetterJobRepository.save(deadLetterJob);
        job.setStatus(JobStatus.DEAD_LETTER);
        jobRepository.save(job);
        
        publishJobEvent(job, JobEventType.JOB_DEAD_LETTER);
        log.warn("Job moved to dead letter queue: {}", jobId);
    }
    
    private void publishJobEvent(Job job, JobEventType eventType) {
        JobEvent event = JobEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .job(jobMapper.toDto(job))
                .timestamp(Instant.now())
                .build();
        
        kafkaTemplate.send("job-events", job.getId(), event);
    }
}
