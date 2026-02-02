package com.pulsequeue.scheduler.repository;

import com.pulsequeue.scheduler.entity.ScheduledJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface ScheduledJobRepository extends JpaRepository<ScheduledJob, String> {
    
    @Query("SELECT s FROM ScheduledJob s WHERE s.nextRunAt <= :now AND s.status = 'SCHEDULED'")
    List<ScheduledJob> findDueJobs(Instant now);
    
    Optional<ScheduledJob> findByJobId(String jobId);
}
