package com.pulsequeue.common.event;

public enum JobEventType {
    JOB_CREATED,
    JOB_SCHEDULED,
    JOB_STARTED,
    JOB_COMPLETED,
    JOB_FAILED,
    JOB_RETRY,
    JOB_DEAD_LETTER
}
