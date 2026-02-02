package com.pulsequeue.gateway.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {
    
    private final StringRedisTemplate redisTemplate;
    
    private static final int MAX_REQUESTS_PER_MINUTE = 100;
    private static final String RATE_LIMIT_PREFIX = "ratelimit:";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String userId = (String) request.getAttribute("userId");
        if (userId == null) {
            userId = request.getRemoteAddr();
        }
        
        String key = RATE_LIMIT_PREFIX + userId;
        
        try {
            Long requests = redisTemplate.opsForValue().increment(key);
            
            if (requests == 1) {
                redisTemplate.expire(key, Duration.ofMinutes(1));
            }
            
            if (requests != null && requests > MAX_REQUESTS_PER_MINUTE) {
                log.warn("Rate limit exceeded for user: {}", userId);
                response.setStatus(429);
                response.getWriter().write("{\"error\":\"Rate limit exceeded. Try again later.\"}");
                return;
            }
            
            response.setHeader("X-RateLimit-Limit", String.valueOf(MAX_REQUESTS_PER_MINUTE));
            response.setHeader("X-RateLimit-Remaining", String.valueOf(MAX_REQUESTS_PER_MINUTE - (requests != null ? requests : 0)));
            
        } catch (Exception e) {
            log.error("Rate limiting error", e);
        }
        
        filterChain.doFilter(request, response);
    }
}
