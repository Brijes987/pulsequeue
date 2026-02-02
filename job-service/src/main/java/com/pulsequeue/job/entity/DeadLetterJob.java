package com.pulsequeue.job.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "dead_letter_jobs", indexes = {
    @Index(name = "idx_original_job_id", columnList = "original_job_id"),
    @Index(name = "idx_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeadLetterJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, length = 36)
    private String originalJobId;
    
    @Column(nullable = false, length = 100)
    private String jobName;
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;
    
    @Column(nullable = false, length = 2000)
    private String failureReason;
    
    @Column(columnDefinition = "TEXT")
    private String stackTrace;
    
    @Column(nullable = false)
    private Integer totalAttempts;
    
    @CreationTimestamp
    @Column(nullable = false)
    private Instant createdAt;
}
