package com.pulsequeue.worker.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DistributedLockServiceTest {
    
    @Mock
    private StringRedisTemplate redisTemplate;
    
    @Mock
    private ValueOperations<String, String> valueOperations;
    
    private DistributedLockService lockService;
    
    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        lockService = new DistributedLockService(redisTemplate);
    }
    
    @Test
    void shouldAcquireLockSuccessfully() {
        String lockKey = "test:lock";
        when(valueOperations.setIfAbsent(eq(lockKey), anyString(), any(Duration.class)))
                .thenReturn(true);
        
        boolean acquired = lockService.acquireLock(lockKey, 60);
        
        assertTrue(acquired);
        verify(valueOperations).setIfAbsent(eq(lockKey), anyString(), eq(Duration.ofSeconds(60)));
    }
    
    @Test
    void shouldFailToAcquireLockWhenAlreadyLocked() {
        String lockKey = "test:lock";
        when(valueOperations.setIfAbsent(eq(lockKey), anyString(), any(Duration.class)))
                .thenReturn(false);
        
        boolean acquired = lockService.acquireLock(lockKey, 60);
        
        assertFalse(acquired);
    }
    
    @Test
    void shouldReleaseLockSuccessfully() {
        String lockKey = "test:lock";
        String token = "test-token";
        
        when(valueOperations.setIfAbsent(eq(lockKey), anyString(), any(Duration.class)))
                .thenReturn(true);
        when(valueOperations.get(lockKey)).thenReturn(token);
        
        lockService.acquireLock(lockKey, 60);
        lockService.releaseLock(lockKey);
        
        verify(redisTemplate).delete(lockKey);
    }
}
