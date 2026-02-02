package com.pulsequeue.scheduler.entity;

import com.pulsequeue.common.dto.JobDto;
import com.pulsequeue.common.dto.JobStatus;
import com.pulsequeue.common.dto.JobType;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Map;

@Entity
@Table(name = "scheduled_jobs", indexes = {
    @Index(name = "idx_next_run_at", columnList = "next_run_at"),
    @Index(name = "idx_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledJob {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @Column(nullable = false, unique = true, length = 36)
    private String jobId;
    
    @Column(nullable = false, length = 100)
    private String name;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobType type;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.SCHEDULED;
    
    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;
    
    @Column(length = 100)
    private String cronExpression;
    
    @Column(nullable = false)
    private Instant nextRunAt;
    
    @Column
    private Instant lastRunAt;
    
    @Column(nullable = false, length = 36)
    private String userId;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
    
    @Version
    private Long version;
    
    public JobDto toJobDto() {
        return JobDto.builder()
                .id(jobId)
                .name(name)
                .type(type)
                .status(status)
                .payload(payload)
                .cronExpression(cronExpression)
                .scheduledAt(nextRunAt)
                .userId(userId)
                .build();
    }
}
