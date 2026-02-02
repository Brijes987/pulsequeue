package com.pulsequeue.scheduler.service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderElectionService {
    
    private final StringRedisTemplate redisTemplate;
    private final String instanceId = UUID.randomUUID().toString();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
    
    private static final String LEADER_KEY = "scheduler:leader";
    private static final Duration LEADER_TTL = Duration.ofSeconds(10);
    private static final long HEARTBEAT_INTERVAL = 5;
    
    private volatile boolean isLeader = false;
    
    @PostConstruct
    public void init() {
        scheduler.scheduleAtFixedRate(this::tryAcquireLeadership, 0, HEARTBEAT_INTERVAL, TimeUnit.SECONDS);
        log.info("Leader election service initialized with instance ID: {}", instanceId);
    }
    
    @PreDestroy
    public void shutdown() {
        if (isLeader) {
            releaseLeadership();
        }
        scheduler.shutdown();
    }
    
    private void tryAcquireLeadership() {
        try {
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(LEADER_KEY, instanceId, LEADER_TTL);
            
            if (Boolean.TRUE.equals(acquired)) {
                if (!isLeader) {
                    isLeader = true;
                    log.info("Leadership acquired by instance: {}", instanceId);
                }
            } else {
                String currentLeader = redisTemplate.opsForValue().get(LEADER_KEY);
                if (instanceId.equals(currentLeader)) {
                    redisTemplate.expire(LEADER_KEY, LEADER_TTL);
                    isLeader = true;
                } else {
                    if (isLeader) {
                        log.warn("Leadership lost by instance: {}", instanceId);
                    }
                    isLeader = false;
                }
            }
        } catch (Exception e) {
            log.error("Error in leader election", e);
            isLeader = false;
        }
    }
    
    private void releaseLeadership() {
        try {
            String currentLeader = redisTemplate.opsForValue().get(LEADER_KEY);
            if (instanceId.equals(currentLeader)) {
                redisTemplate.delete(LEADER_KEY);
                log.info("Leadership released by instance: {}", instanceId);
            }
        } catch (Exception e) {
            log.error("Error releasing leadership", e);
        }
    }
    
    public boolean isLeader() {
        return isLeader;
    }
}
