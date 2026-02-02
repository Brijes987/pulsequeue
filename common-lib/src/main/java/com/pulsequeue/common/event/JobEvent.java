package com.pulsequeue.common.event;

import com.pulsequeue.common.dto.JobDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobEvent {
    private String eventId;
    private JobEventType eventType;
    private JobDto job;
    private Instant timestamp;
    private String errorMessage;
    private String stackTrace;
}
