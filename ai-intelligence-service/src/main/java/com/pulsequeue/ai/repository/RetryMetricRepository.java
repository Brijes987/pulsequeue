package com.pulsequeue.ai.repository;

import com.pulsequeue.ai.entity.RetryMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface RetryMetricRepository extends JpaRepository<RetryMetric, String> {
    
    List<RetryMetric> findByJobName(String jobName);
    
    @Query("SELECT r FROM RetryMetric r WHERE r.jobName = :jobName AND r.createdAt >= :since")
    List<RetryMetric> findRecentByJobName(String jobName, Instant since);
}
