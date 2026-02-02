package com.pulsequeue.ai.repository;

import com.pulsequeue.ai.entity.FailureAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FailureAnalysisRepository extends JpaRepository<FailureAnalysis, String> {
    List<FailureAnalysis> findByJobId(String jobId);
}
