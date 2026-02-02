package com.pulsequeue.ai.service;

import com.pulsequeue.ai.dto.ParsedJobConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class NaturalLanguageJobParser {
    
    public ParsedJobConfig parseJobDescription(String description) {
        log.info("Parsing job description: {}", description);
        
        String lowerDesc = description.toLowerCase();
        
        String cronExpression = extractCronExpression(lowerDesc);
        Integer maxRetries = extractMaxRetries(lowerDesc);
        Integer timeoutSeconds = extractTimeout(lowerDesc);
        
        return ParsedJobConfig.builder()
                .cronExpression(cronExpression)
                .maxRetries(maxRetries != null ? maxRetries : 3)
                .timeoutSeconds(timeoutSeconds != null ? timeoutSeconds : 300)
                .build();
    }
    
    private String extractCronExpression(String description) {
        if (description.contains("every day") || description.contains("daily")) {
            if (description.contains("midnight")) {
                return "0 0 0 * * ?";
            } else if (description.contains("noon")) {
                return "0 0 12 * * ?";
            }
            return "0 0 0 * * ?";
        }
        
        if (description.contains("every hour") || description.contains("hourly")) {
            return "0 0 * * * ?";
        }
        
        if (description.contains("every minute")) {
            return "0 * * * * ?";
        }
        
        if (description.contains("every week") || description.contains("weekly")) {
            return "0 0 0 ? * MON";
        }
        
        if (description.contains("every month") || description.contains("monthly")) {
            return "0 0 0 1 * ?";
        }
        
        Pattern timePattern = Pattern.compile("at (\\d{1,2})(?::(\\d{2}))? ?(am|pm)?");
        Matcher matcher = timePattern.matcher(description);
        if (matcher.find()) {
            int hour = Integer.parseInt(matcher.group(1));
            int minute = matcher.group(2) != null ? Integer.parseInt(matcher.group(2)) : 0;
            String ampm = matcher.group(3);
            
            if ("pm".equals(ampm) && hour < 12) {
                hour += 12;
            } else if ("am".equals(ampm) && hour == 12) {
                hour = 0;
            }
            
            return String.format("0 %d %d * * ?", minute, hour);
        }
        
        return null;
    }
    
    private Integer extractMaxRetries(String description) {
        Pattern retryPattern = Pattern.compile("retry (\\d+) times?");
        Matcher matcher = retryPattern.matcher(description);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }
    
    private Integer extractTimeout(String description) {
        Pattern timeoutPattern = Pattern.compile("timeout (?:of )?(\\d+) (second|minute|hour)s?");
        Matcher matcher = timeoutPattern.matcher(description);
        if (matcher.find()) {
            int value = Integer.parseInt(matcher.group(1));
            String unit = matcher.group(2);
            
            return switch (unit) {
                case "minute" -> value * 60;
                case "hour" -> value * 3600;
                default -> value;
            };
        }
        return null;
    }
}
