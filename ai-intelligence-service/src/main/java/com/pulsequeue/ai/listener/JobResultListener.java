package com.pulsequeue.ai.listener;

import com.pulsequeue.ai.service.FailureAnalysisService;
import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobResultListener {
    
    private final FailureAnalysisService failureAnalysisService;
    
    @KafkaListener(topics = "job-results", groupId = "ai-intelligence-service")
    public void handleJobResult(JobEvent event) {
        if (event.getEventType() == JobEventType.JOB_FAILED || 
            event.getEventType() == JobEventType.JOB_DEAD_LETTER) {
            
            log.info("Analyzing failure for job: {}", event.getJob().getId());
            
            try {
                failureAnalysisService.analyzeFailure(
                        event.getJob().getId(),
                        event.getErrorMessage(),
                        event.getStackTrace()
                );
            } catch (Exception e) {
                log.error("Error analyzing failure for job: {}", event.getJob().getId(), e);
            }
        }
    }
}
