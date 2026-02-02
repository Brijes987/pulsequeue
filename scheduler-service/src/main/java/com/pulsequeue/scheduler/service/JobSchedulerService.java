package com.pulsequeue.scheduler.service;

import com.pulsequeue.common.dto.JobStatus;
import com.pulsequeue.common.dto.JobType;
import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import com.pulsequeue.scheduler.entity.ScheduledJob;
import com.pulsequeue.scheduler.repository.ScheduledJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobSchedulerService {
    
    private final ScheduledJobRepository scheduledJobRepository;
    private final LeaderElectionService leaderElectionService;
    private final KafkaTemplate<String, JobEvent> kafkaTemplate;
    private final CronService cronService;
    
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processScheduledJobs() {
        if (!leaderElectionService.isLeader()) {
            return;
        }
        
        Instant now = Instant.now();
        List<ScheduledJob> dueJobs = scheduledJobRepository.findDueJobs(now);
        
        log.debug("Processing {} scheduled jobs", dueJobs.size());
        
        for (ScheduledJob job : dueJobs) {
            try {
                publishJobForExecution(job);
                
                if (job.getType() == JobType.RECURRING) {
                    Instant nextRun = cronService.getNextExecution(job.getCronExpression(), now);
                    if (nextRun != null) {
                        job.setNextRunAt(nextRun);
                        job.setLastRunAt(now);
                        scheduledJobRepository.save(job);
                        log.info("Recurring job {} rescheduled for {}", job.getJobId(), nextRun);
                    }
                } else {
                    job.setStatus(JobStatus.COMPLETED);
                    job.setLastRunAt(now);
                    scheduledJobRepository.save(job);
                    log.info("Delayed job {} executed", job.getJobId());
                }
            } catch (Exception e) {
                log.error("Error processing scheduled job: {}", job.getJobId(), e);
            }
        }
    }
    
    private void publishJobForExecution(ScheduledJob job) {
        JobEvent event = JobEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(JobEventType.JOB_SCHEDULED)
                .job(job.toJobDto())
                .timestamp(Instant.now())
                .build();
        
        kafkaTemplate.send("job-events", job.getJobId(), event);
        log.info("Published scheduled job for execution: {}", job.getJobId());
    }
}
