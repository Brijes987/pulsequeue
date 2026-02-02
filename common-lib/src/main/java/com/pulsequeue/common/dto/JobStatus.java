package com.pulsequeue.common.dto;

public enum JobStatus {
    PENDING,
    SCHEDULED,
    RUNNING,
    COMPLETED,
    FAILED,
    DEAD_LETTER
}
