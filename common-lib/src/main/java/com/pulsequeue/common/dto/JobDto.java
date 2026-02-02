package com.pulsequeue.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JobDto {
    private String id;
    private String name;
    private JobType type;
    private JobStatus status;
    private Map<String, Object> payload;
    private String cronExpression;
    private Instant scheduledAt;
    private RetryPolicyDto retryPolicy;
    private Integer currentRetryCount;
    private String userId;
    private Instant createdAt;
    private Instant updatedAt;
    private String errorMessage;
    private Integer timeoutSeconds;
}
