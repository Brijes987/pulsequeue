package com.pulsequeue.ai.service;

import com.pulsequeue.ai.dto.ParsedJobConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NaturalLanguageJobParserTest {
    
    private NaturalLanguageJobParser parser;
    
    @BeforeEach
    void setUp() {
        parser = new NaturalLanguageJobParser();
    }
    
    @Test
    void shouldParseDailyAtMidnight() {
        String description = "Run every day at midnight";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals("0 0 0 * * ?", config.getCronExpression());
    }
    
    @Test
    void shouldParseHourly() {
        String description = "Run every hour";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals("0 0 * * * ?", config.getCronExpression());
    }
    
    @Test
    void shouldParseRetryCount() {
        String description = "Run daily, retry 5 times";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals(5, config.getMaxRetries());
    }
    
    @Test
    void shouldParseTimeout() {
        String description = "Run with timeout of 10 minutes";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals(600, config.getTimeoutSeconds());
    }
    
    @Test
    void shouldParseComplexDescription() {
        String description = "Run payment reconciliation every day at midnight, retry 3 times with timeout of 5 minutes";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals("0 0 0 * * ?", config.getCronExpression());
        assertEquals(3, config.getMaxRetries());
        assertEquals(300, config.getTimeoutSeconds());
    }
    
    @Test
    void shouldUseDefaultsWhenNotSpecified() {
        String description = "Run some job";
        
        ParsedJobConfig config = parser.parseJobDescription(description);
        
        assertEquals(3, config.getMaxRetries());
        assertEquals(300, config.getTimeoutSeconds());
    }
}
