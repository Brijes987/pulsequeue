package com.pulsequeue.job.repository;

import com.pulsequeue.common.dto.JobStatus;
import com.pulsequeue.common.dto.JobType;
import com.pulsequeue.job.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, String> {
    
    Page<Job> findByUserId(String userId, Pageable pageable);
    
    Page<Job> findByUserIdAndStatus(String userId, JobStatus status, Pageable pageable);
    
    @Query("SELECT j FROM Job j WHERE j.type = :type AND j.status = :status AND j.scheduledAt <= :now")
    List<Job> findScheduledJobsDue(JobType type, JobStatus status, Instant now);
    
    List<Job> findByTypeAndStatus(JobType type, JobStatus status);
}
