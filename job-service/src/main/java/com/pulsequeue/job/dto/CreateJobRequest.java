package com.pulsequeue.job.dto;

import com.pulsequeue.common.dto.JobType;
import com.pulsequeue.common.dto.RetryPolicyDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateJobRequest {
    
    @NotBlank(message = "Job name is required")
    private String name;
    
    @NotNull(message = "Job type is required")
    private JobType type;
    
    private Map<String, Object> payload;
    
    private String cronExpression;
    
    private Instant scheduledAt;
    
    private RetryPolicyDto retryPolicy;
    
    private Integer timeoutSeconds;
}
