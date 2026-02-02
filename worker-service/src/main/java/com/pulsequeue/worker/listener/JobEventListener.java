package com.pulsequeue.worker.listener;

import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import com.pulsequeue.worker.service.JobExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobEventListener {
    
    private final JobExecutor jobExecutor;
    
    @KafkaListener(topics = "job-events", groupId = "worker-service", concurrency = "3")
    public void handleJobEvent(JobEvent event) {
        if (event.getEventType() == JobEventType.JOB_CREATED || 
            event.getEventType() == JobEventType.JOB_SCHEDULED) {
            
            log.info("Received job for execution: {}", event.getJob().getId());
            jobExecutor.executeJob(event.getJob());
        }
    }
}
