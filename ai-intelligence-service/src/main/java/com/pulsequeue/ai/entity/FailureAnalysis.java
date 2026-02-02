package com.pulsequeue.ai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "failure_analyses", indexes = {
    @Index(name = "idx_job_id", columnList = "job_id"),
    @Index(name = "idx_category", columnList = "category")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FailureAnalysis {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, length = 36)
    private String jobId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FailureCategory category;
    
    @Column(nullable = false)
    private Double confidence;
    
    @Column(columnDefinition = "TEXT")
    private String analysis;
    
    @Column(columnDefinition = "TEXT")
    private String remediation;
    
    @CreationTimestamp
    @Column(nullable = false)
    private Instant analyzedAt;
}
