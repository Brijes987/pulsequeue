package com.pulsequeue.job.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class IdempotencyService {
    
    private final StringRedisTemplate redisTemplate;
    private static final String IDEMPOTENCY_PREFIX = "idempotency:";
    private static final Duration TTL = Duration.ofHours(24);
    
    public boolean isDuplicate(String key) {
        String redisKey = IDEMPOTENCY_PREFIX + key;
        return Boolean.TRUE.equals(redisTemplate.hasKey(redisKey));
    }
    
    public void markProcessed(String key) {
        String redisKey = IDEMPOTENCY_PREFIX + key;
        redisTemplate.opsForValue().set(redisKey, "processed", TTL);
    }
}
