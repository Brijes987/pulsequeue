package com.pulsequeue.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FailureAnalysisResponse {
    private String category;
    private Double confidence;
    private String analysis;
    private String remediation;
}
