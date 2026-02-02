package com.pulsequeue.job.listener;

import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import com.pulsequeue.job.service.JobService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobResultListener {
    
    private final JobService jobService;
    
    @KafkaListener(topics = "job-results", groupId = "job-service")
    public void handleJobResult(JobEvent event) {
        try {
            String jobId = event.getJob().getId();
            
            switch (event.getEventType()) {
                case JOB_STARTED -> jobService.updateJobStatus(jobId, 
                        com.pulsequeue.common.dto.JobStatus.RUNNING, null);
                
                case JOB_COMPLETED -> jobService.updateJobStatus(jobId, 
                        com.pulsequeue.common.dto.JobStatus.COMPLETED, null);
                
                case JOB_FAILED -> jobService.updateJobStatus(jobId, 
                        com.pulsequeue.common.dto.JobStatus.FAILED, event.getErrorMessage());
                
                case JOB_DEAD_LETTER -> jobService.moveToDeadLetter(jobId);
                
                default -> log.debug("Ignoring event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing job result", e);
        }
    }
}
