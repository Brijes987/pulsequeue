package com.pulsequeue.ai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "retry_metrics", indexes = {
    @Index(name = "idx_job_name", columnList = "job_name"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryMetric {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, length = 36)
    private String jobId;
    
    @Column(nullable = false, length = 100)
    private String jobName;
    
    @Column(nullable = false)
    private Integer attemptNumber;
    
    @Column(nullable = false)
    private Boolean success;
    
    @Column(nullable = false)
    private Long delayMs;
    
    @Column(nullable = false)
    private Long durationMs;
    
    @CreationTimestamp
    @Column(nullable = false)
    private Instant createdAt;
}
