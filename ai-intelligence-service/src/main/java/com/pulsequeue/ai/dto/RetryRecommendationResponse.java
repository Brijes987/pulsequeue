package com.pulsequeue.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryRecommendationResponse {
    private Integer recommendedMaxRetries;
    private Long recommendedInitialDelayMs;
    private Double recommendedBackoffMultiplier;
    private Double confidence;
    private String reasoning;
}
