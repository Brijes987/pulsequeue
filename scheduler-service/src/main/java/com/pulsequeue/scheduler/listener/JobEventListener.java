package com.pulsequeue.scheduler.listener;

import com.pulsequeue.common.dto.JobType;
import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import com.pulsequeue.scheduler.entity.ScheduledJob;
import com.pulsequeue.scheduler.repository.ScheduledJobRepository;
import com.pulsequeue.scheduler.service.CronService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobEventListener {
    
    private final ScheduledJobRepository scheduledJobRepository;
    private final CronService cronService;
    
    @KafkaListener(topics = "job-events", groupId = "scheduler-service")
    @Transactional
    public void handleJobEvent(JobEvent event) {
        if (event.getEventType() != JobEventType.JOB_CREATED) {
            return;
        }
        
        if (event.getJob().getType() == JobType.IMMEDIATE) {
            return;
        }
        
        try {
            Instant nextRun;
            if (event.getJob().getType() == JobType.RECURRING) {
                nextRun = cronService.getNextExecution(
                        event.getJob().getCronExpression(), 
                        Instant.now()
                );
            } else {
                nextRun = event.getJob().getScheduledAt();
            }
            
            if (nextRun == null) {
                log.error("Could not determine next run time for job: {}", event.getJob().getId());
                return;
            }
            
            ScheduledJob scheduledJob = ScheduledJob.builder()
                    .jobId(event.getJob().getId())
                    .name(event.getJob().getName())
                    .type(event.getJob().getType())
                    .payload(event.getJob().getPayload())
                    .cronExpression(event.getJob().getCronExpression())
                    .nextRunAt(nextRun)
                    .userId(event.getJob().getUserId())
                    .build();
            
            scheduledJobRepository.save(scheduledJob);
            log.info("Scheduled job {} for execution at {}", scheduledJob.getJobId(), nextRun);
        } catch (Exception e) {
            log.error("Error scheduling job: {}", event.getJob().getId(), e);
        }
    }
}
