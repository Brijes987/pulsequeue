package com.pulsequeue.job.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    
    @Bean
    public NewTopic jobEventsTopic() {
        return TopicBuilder.name("job-events")
                .partitions(6)
                .replicas(1)
                .build();
    }
    
    @Bean
    public NewTopic jobResultsTopic() {
        return TopicBuilder.name("job-results")
                .partitions(6)
                .replicas(1)
                .build();
    }
}
