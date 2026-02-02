package com.pulsequeue.ai.controller;

import com.pulsequeue.ai.dto.FailureAnalysisResponse;
import com.pulsequeue.ai.dto.ParsedJobConfig;
import com.pulsequeue.ai.dto.RetryRecommendationResponse;
import com.pulsequeue.ai.service.FailureAnalysisService;
import com.pulsequeue.ai.service.NaturalLanguageJobParser;
import com.pulsequeue.ai.service.RetryOptimizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Intelligence", description = "AI-powered job analysis and optimization")
public class AiController {
    
    private final FailureAnalysisService failureAnalysisService;
    private final RetryOptimizationService retryOptimizationService;
    private final NaturalLanguageJobParser nlpParser;
    
    @PostMapping("/analyze-failure")
    @Operation(summary = "Analyze job failure and provide remediation")
    public ResponseEntity<FailureAnalysisResponse> analyzeFailure(@RequestBody Map<String, String> request) {
        String jobId = request.get("jobId");
        String errorMessage = request.get("errorMessage");
        String stackTrace = request.get("stackTrace");
        
        return ResponseEntity.ok(failureAnalysisService.analyzeFailure(jobId, errorMessage, stackTrace));
    }
    
    @PostMapping("/retry-recommendation")
    @Operation(summary = "Get optimized retry configuration based on historical data")
    public ResponseEntity<RetryRecommendationResponse> getRetryRecommendation(@RequestBody Map<String, String> request) {
        String jobName = request.get("jobName");
        return ResponseEntity.ok(retryOptimizationService.getRetryRecommendation(jobName));
    }
    
    @PostMapping("/parse-job")
    @Operation(summary = "Parse natural language job description into configuration")
    public ResponseEntity<ParsedJobConfig> parseJobDescription(@RequestBody Map<String, String> request) {
        String description = request.get("description");
        return ResponseEntity.ok(nlpParser.parseJobDescription(description));
    }
}
