package com.pulsequeue.gateway.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Enumeration;

@RestController
@RequiredArgsConstructor
@Slf4j
public class ProxyController {
    
    private final RestTemplate restTemplate;
    
    @Value("${services.auth-service.url}")
    private String authServiceUrl;
    
    @Value("${services.job-service.url}")
    private String jobServiceUrl;
    
    @Value("${services.ai-service.url}")
    private String aiServiceUrl;
    
    @RequestMapping(value = "/api/auth/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyAuthService(HttpServletRequest request, @RequestBody(required = false) String body) {
        return proxyRequest(authServiceUrl, request, body);
    }
    
    @RequestMapping(value = "/api/jobs/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyJobService(HttpServletRequest request, @RequestBody(required = false) String body) {
        return proxyRequest(jobServiceUrl, request, body);
    }
    
    @RequestMapping(value = "/api/ai/**", method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> proxyAiService(HttpServletRequest request, @RequestBody(required = false) String body) {
        return proxyRequest(aiServiceUrl, request, body);
    }
    
    private ResponseEntity<?> proxyRequest(String serviceUrl, HttpServletRequest request, String body) {
        try {
            String path = request.getRequestURI();
            String queryString = request.getQueryString();
            String targetUrl = serviceUrl + path + (queryString != null ? "?" + queryString : "");
            
            HttpHeaders headers = new HttpHeaders();
            Enumeration<String> headerNames = request.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                if (!headerName.equalsIgnoreCase("host")) {
                    headers.add(headerName, request.getHeader(headerName));
                }
            }
            
            if (request.getAttribute("userId") != null) {
                headers.add("X-User-Id", (String) request.getAttribute("userId"));
            }
            
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            
            return restTemplate.exchange(
                    targetUrl,
                    HttpMethod.valueOf(request.getMethod()),
                    entity,
                    String.class
            );
        } catch (Exception e) {
            log.error("Error proxying request", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\":\"Service unavailable\"}");
        }
    }
}
