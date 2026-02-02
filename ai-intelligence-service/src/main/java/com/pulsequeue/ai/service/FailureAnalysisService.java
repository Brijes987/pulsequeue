package com.pulsequeue.ai.service;

import com.pulsequeue.ai.dto.FailureAnalysisResponse;
import com.pulsequeue.ai.entity.FailureAnalysis;
import com.pulsequeue.ai.entity.FailureCategory;
import com.pulsequeue.ai.repository.FailureAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class FailureAnalysisService {
    
    private final FailureAnalysisRepository failureAnalysisRepository;
    
    @Transactional
    public FailureAnalysisResponse analyzeFailure(String jobId, String errorMessage, String stackTrace) {
        log.info("Analyzing failure for job: {}", jobId);
        
        FailureCategory category = classifyFailure(errorMessage, stackTrace);
        double confidence = calculateConfidence(errorMessage, stackTrace, category);
        String analysis = generateAnalysis(category, errorMessage);
        String remediation = generateRemediation(category);
        
        FailureAnalysis failureAnalysis = FailureAnalysis.builder()
                .jobId(jobId)
                .category(category)
                .confidence(confidence)
                .analysis(analysis)
                .remediation(remediation)
                .build();
        
        failureAnalysisRepository.save(failureAnalysis);
        
        return FailureAnalysisResponse.builder()
                .category(category.name())
                .confidence(confidence)
                .analysis(analysis)
                .remediation(remediation)
                .build();
    }
    
    private FailureCategory classifyFailure(String errorMessage, String stackTrace) {
        if (errorMessage == null && stackTrace == null) {
            return FailureCategory.UNKNOWN;
        }
        
        String text = (errorMessage + " " + stackTrace).toLowerCase();
        
        Map<FailureCategory, String[]> patterns = new HashMap<>();
        patterns.put(FailureCategory.TIMEOUT, new String[]{"timeout", "timed out", "deadline exceeded"});
        patterns.put(FailureCategory.RESOURCE, new String[]{"out of memory", "disk full", "connection pool", "too many connections"});
        patterns.put(FailureCategory.CONFIGURATION, new String[]{"configuration", "property", "missing", "not found", "invalid"});
        patterns.put(FailureCategory.TRANSIENT, new String[]{"connection refused", "network", "unavailable", "temporary"});
        patterns.put(FailureCategory.PERMANENT, new String[]{"null pointer", "illegal argument", "class cast", "assertion"});
        
        for (Map.Entry<FailureCategory, String[]> entry : patterns.entrySet()) {
            for (String pattern : entry.getValue()) {
                if (text.contains(pattern)) {
                    return entry.getKey();
                }
            }
        }
        
        return FailureCategory.UNKNOWN;
    }
    
    private double calculateConfidence(String errorMessage, String stackTrace, FailureCategory category) {
        if (category == FailureCategory.UNKNOWN) {
            return 0.3;
        }
        
        int matchCount = 0;
        String text = (errorMessage + " " + stackTrace).toLowerCase();
        
        String[] keywords = getKeywordsForCategory(category);
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                matchCount++;
            }
        }
        
        return Math.min(0.5 + (matchCount * 0.15), 0.95);
    }
    
    private String[] getKeywordsForCategory(FailureCategory category) {
        return switch (category) {
            case TIMEOUT -> new String[]{"timeout", "deadline", "exceeded"};
            case RESOURCE -> new String[]{"memory", "disk", "connection", "pool"};
            case CONFIGURATION -> new String[]{"config", "property", "missing"};
            case TRANSIENT -> new String[]{"network", "connection", "temporary"};
            case PERMANENT -> new String[]{"null", "illegal", "invalid"};
            default -> new String[]{};
        };
    }
    
    private String generateAnalysis(FailureCategory category, String errorMessage) {
        return switch (category) {
            case TIMEOUT -> "Job execution exceeded the configured timeout. This may indicate slow external dependencies or insufficient timeout configuration.";
            case RESOURCE -> "Job failed due to resource constraints. The system may be running low on memory, disk space, or connection pool capacity.";
            case CONFIGURATION -> "Job failed due to configuration issues. Check for missing or invalid configuration properties.";
            case TRANSIENT -> "Job failed due to a transient error. This is likely a temporary network or service availability issue that may resolve on retry.";
            case PERMANENT -> "Job failed due to a permanent error in the code logic. This requires code changes to fix.";
            case UNKNOWN -> "Unable to classify the failure. Manual investigation required.";
        };
    }
    
    private String generateRemediation(FailureCategory category) {
        return switch (category) {
            case TIMEOUT -> "1. Increase job timeout configuration\n2. Optimize slow operations\n3. Check external service performance";
            case RESOURCE -> "1. Increase system resources (memory, disk)\n2. Optimize resource usage in job logic\n3. Scale horizontally";
            case CONFIGURATION -> "1. Review configuration files\n2. Ensure all required properties are set\n3. Validate configuration values";
            case TRANSIENT -> "1. Retry with exponential backoff (already configured)\n2. Check network connectivity\n3. Verify external service status";
            case PERMANENT -> "1. Review stack trace for code issues\n2. Add null checks and validation\n3. Fix logic errors in job implementation";
            case UNKNOWN -> "1. Review full error logs\n2. Enable debug logging\n3. Contact support if issue persists";
        };
    }
}
