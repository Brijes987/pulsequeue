package com.pulsequeue.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryPolicyDto {
    @Builder.Default
    private Integer maxRetries = 3;
    
    @Builder.Default
    private Integer initialDelaySeconds = 1;
    
    @Builder.Default
    private Double backoffMultiplier = 2.0;
    
    @Builder.Default
    private Integer maxDelaySeconds = 300;
}
