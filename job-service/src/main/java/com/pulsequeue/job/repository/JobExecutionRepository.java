package com.pulsequeue.job.repository;

import com.pulsequeue.job.entity.JobExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobExecutionRepository extends JpaRepository<JobExecution, String> {
    List<JobExecution> findByJobIdOrderByAttemptNumberDesc(String jobId);
}
