package com.pulsequeue.job.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "retry_policies")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetryPolicy {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @OneToOne
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer maxRetries = 3;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer initialDelaySeconds = 1;
    
    @Column(nullable = false)
    @Builder.Default
    private Double backoffMultiplier = 2.0;
    
    @Column(nullable = false)
    @Builder.Default
    private Integer maxDelaySeconds = 300;
}
