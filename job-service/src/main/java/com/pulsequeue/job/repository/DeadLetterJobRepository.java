package com.pulsequeue.job.repository;

import com.pulsequeue.job.entity.DeadLetterJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DeadLetterJobRepository extends JpaRepository<DeadLetterJob, String> {
}
