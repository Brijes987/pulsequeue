package com.pulsequeue.job.mapper;

import com.pulsequeue.common.dto.JobDto;
import com.pulsequeue.common.dto.RetryPolicyDto;
import com.pulsequeue.job.entity.Job;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {
    
    public JobDto toDto(Job job) {
        RetryPolicyDto retryPolicyDto = null;
        if (job.getRetryPolicy() != null) {
            retryPolicyDto = RetryPolicyDto.builder()
                    .maxRetries(job.getRetryPolicy().getMaxRetries())
                    .initialDelaySeconds(job.getRetryPolicy().getInitialDelaySeconds())
                    .backoffMultiplier(job.getRetryPolicy().getBackoffMultiplier())
                    .maxDelaySeconds(job.getRetryPolicy().getMaxDelaySeconds())
                    .build();
        }
        
        return JobDto.builder()
                .id(job.getId())
                .name(job.getName())
                .type(job.getType())
                .status(job.getStatus())
                .payload(job.getPayload())
                .cronExpression(job.getCronExpression())
                .scheduledAt(job.getScheduledAt())
                .retryPolicy(retryPolicyDto)
                .currentRetryCount(job.getCurrentRetryCount())
                .userId(job.getUserId())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .errorMessage(job.getErrorMessage())
                .timeoutSeconds(job.getTimeoutSeconds())
                .build();
    }
}
