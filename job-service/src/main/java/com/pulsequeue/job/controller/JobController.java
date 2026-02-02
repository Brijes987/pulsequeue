package com.pulsequeue.job.controller;

import com.pulsequeue.common.dto.JobDto;
import com.pulsequeue.job.dto.CreateJobRequest;
import com.pulsequeue.job.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Job management operations")
@SecurityRequirement(name = "bearerAuth")
public class JobController {
    
    private final JobService jobService;
    
    @PostMapping
    @Operation(summary = "Create a new job")
    public ResponseEntity<JobDto> createJob(
            @Valid @RequestBody CreateJobRequest request,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey) {
        return ResponseEntity.ok(jobService.createJob(request, userId, idempotencyKey));
    }
    
    @GetMapping("/{jobId}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<JobDto> getJob(
            @PathVariable String jobId,
            @RequestHeader("X-User-Id") String userId) {
        return ResponseEntity.ok(jobService.getJob(jobId, userId));
    }
    
    @GetMapping
    @Operation(summary = "Get user jobs")
    public ResponseEntity<Page<JobDto>> getUserJobs(
            @RequestHeader("X-User-Id") String userId,
            Pageable pageable) {
        return ResponseEntity.ok(jobService.getUserJobs(userId, pageable));
    }
}
