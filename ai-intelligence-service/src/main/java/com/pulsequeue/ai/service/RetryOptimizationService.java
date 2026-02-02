package com.pulsequeue.ai.service;

import com.pulsequeue.ai.dto.RetryRecommendationResponse;
import com.pulsequeue.ai.entity.RetryMetric;
import com.pulsequeue.ai.repository.RetryMetricRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RetryOptimizationService {
    
    private final RetryMetricRepository retryMetricRepository;
    
    public RetryRecommendationResponse getRetryRecommendation(String jobName) {
        log.info("Generating retry recommendation for job: {}", jobName);
        
        Instant since = Instant.now().minus(7, ChronoUnit.DAYS);
        List<RetryMetric> metrics = retryMetricRepository.findRecentByJobName(jobName, since);
        
        if (metrics.isEmpty()) {
            return getDefaultRecommendation();
        }
        
        double avgSuccessDelay = metrics.stream()
                .filter(RetryMetric::getSuccess)
                .mapToLong(RetryMetric::getDelayMs)
                .average()
                .orElse(1000.0);
        
        long successfulRetries = metrics.stream()
                .filter(RetryMetric::getSuccess)
                .count();
        
        double successRate = (double) successfulRetries / metrics.size();
        
        int recommendedMaxRetries = calculateMaxRetries(successRate);
        long recommendedDelayMs = (long) (avgSuccessDelay * 0.8);
        double recommendedBackoff = calculateBackoffMultiplier(successRate);
        
        return RetryRecommendationResponse.builder()
                .recommendedMaxRetries(recommendedMaxRetries)
                .recommendedInitialDelayMs(recommendedDelayMs)
                .recommendedBackoffMultiplier(recommendedBackoff)
                .confidence(calculateConfidence(metrics.size()))
                .reasoning(generateReasoning(successRate, metrics.size(), avgSuccessDelay))
                .build();
    }
    
    private int calculateMaxRetries(double successRate) {
        if (successRate > 0.8) {
            return 2;
        } else if (successRate > 0.5) {
            return 3;
        } else {
            return 5;
        }
    }
    
    private double calculateBackoffMultiplier(double successRate) {
        if (successRate > 0.7) {
            return 1.5;
        } else if (successRate > 0.4) {
            return 2.0;
        } else {
            return 2.5;
        }
    }
    
    private double calculateConfidence(int sampleSize) {
        if (sampleSize >= 100) {
            return 0.9;
        } else if (sampleSize >= 50) {
            return 0.75;
        } else if (sampleSize >= 20) {
            return 0.6;
        } else {
            return 0.4;
        }
    }
    
    private String generateReasoning(double successRate, int sampleSize, double avgDelay) {
        return String.format(
                "Based on %d historical executions with %.1f%% success rate and average successful retry delay of %.0fms, " +
                "we recommend these retry parameters to optimize for both success and efficiency.",
                sampleSize, successRate * 100, avgDelay
        );
    }
    
    private RetryRecommendationResponse getDefaultRecommendation() {
        return RetryRecommendationResponse.builder()
                .recommendedMaxRetries(3)
                .recommendedInitialDelayMs(1000L)
                .recommendedBackoffMultiplier(2.0)
                .confidence(0.5)
                .reasoning("No historical data available. Using default retry configuration.")
                .build();
    }
}
