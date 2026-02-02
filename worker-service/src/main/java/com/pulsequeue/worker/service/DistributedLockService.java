package com.pulsequeue.worker.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DistributedLockService {
    
    private final StringRedisTemplate redisTemplate;
    private final ThreadLocal<String> lockTokens = new ThreadLocal<>();
    
    public boolean acquireLock(String lockKey, long ttlSeconds) {
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, token, Duration.ofSeconds(ttlSeconds));
        
        if (Boolean.TRUE.equals(acquired)) {
            lockTokens.set(token);
            log.debug("Lock acquired: {}", lockKey);
            return true;
        }
        
        log.debug("Failed to acquire lock: {}", lockKey);
        return false;
    }
    
    public void releaseLock(String lockKey) {
        try {
            String token = lockTokens.get();
            if (token != null) {
                String currentToken = redisTemplate.opsForValue().get(lockKey);
                if (token.equals(currentToken)) {
                    redisTemplate.delete(lockKey);
                    log.debug("Lock released: {}", lockKey);
                }
            }
        } finally {
            lockTokens.remove();
        }
    }
}
