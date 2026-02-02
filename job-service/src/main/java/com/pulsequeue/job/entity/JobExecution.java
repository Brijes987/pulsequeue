package com.pulsequeue.job.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "job_executions", indexes = {
    @Index(name = "idx_job_id", columnList = "job_id"),
    @Index(name = "idx_started_at", columnList = "started_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecution {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, length = 36)
    private String jobId;
    
    @Column(nullable = false)
    private Integer attemptNumber;
    
    @Column(nullable = false)
    private Boolean success;
    
    @Column(length = 2000)
    private String errorMessage;
    
    @Column(columnDefinition = "TEXT")
    private String stackTrace;
    
    @CreationTimestamp
    @Column(nullable = false)
    private Instant startedAt;
    
    @Column
    private Instant completedAt;
    
    @Column
    private Long durationMs;
}
