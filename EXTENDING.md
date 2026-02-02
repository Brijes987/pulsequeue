# Extending PulseQueue

This guide shows how to extend PulseQueue with new features.

## Adding a New Job Type

### 1. Update Common Library

Add new job type to `common-lib/src/main/java/com/pulsequeue/common/dto/JobType.java`:

```java
public enum JobType {
    IMMEDIATE,
    DELAYED,
    RECURRING,
    PRIORITY  // New type
}
```

### 2. Update Job Service

Modify `job-service/src/main/java/com/pulsequeue/job/entity/Job.java`:

```java
@Entity
@Table(name = "jobs")
public class Job {
    // ... existing fields
    
    @Column
    private Integer priority;  // Add priority field
    
    // ... rest of the class
}
```

Add migration `job-service/src/main/resources/db/migration/V2__add_priority.sql`:

```sql
ALTER TABLE jobs ADD COLUMN priority INTEGER DEFAULT 0;
CREATE INDEX idx_priority ON jobs(priority DESC);
```

### 3. Update Worker Service

Modify consumer to handle priority:

```java
@KafkaListener(topics = "job-events", groupId = "worker-service", concurrency = "3")
public void handleJobEvent(JobEvent event) {
    if (event.getJob().getType() == JobType.PRIORITY) {
        // Handle with higher priority
        jobExecutor.executeJobWithPriority(event.getJob());
    } else {
        jobExecutor.executeJob(event.getJob());
    }
}
```

## Adding a New Microservice

### Example: Notification Service

1. **Create Service Structure**:

```bash
mkdir -p notification-service/src/main/java/com/pulsequeue/notification
mkdir -p notification-service/src/main/resources
```

2. **Add pom.xml**:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
    </parent>
    
    <groupId>com.pulsequeue</groupId>
    <artifactId>notification-service</artifactId>
    <version>1.0.0</version>
    
    <dependencies>
        <dependency>
            <groupId>com.pulsequeue</groupId>
            <artifactId>common-lib</artifactId>
            <version>1.0.0</version>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.kafka</groupId>
            <artifactId>spring-kafka</artifactId>
        </dependency>
    </dependencies>
</project>
```

3. **Create Main Application**:

```java
package com.pulsequeue.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
```

4. **Add Kafka Listener**:

```java
package com.pulsequeue.notification.listener;

import com.pulsequeue.common.event.JobEvent;
import com.pulsequeue.common.event.JobEventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobEventListener {
    
    private final NotificationService notificationService;
    
    @KafkaListener(topics = "job-results", groupId = "notification-service")
    public void handleJobResult(JobEvent event) {
        if (event.getEventType() == JobEventType.JOB_COMPLETED) {
            notificationService.sendSuccessNotification(event.getJob());
        } else if (event.getEventType() == JobEventType.JOB_FAILED) {
            notificationService.sendFailureNotification(event.getJob());
        }
    }
}
```

5. **Update docker-compose.yml**:

```yaml
notification-service:
  build:
    context: ./notification-service
    dockerfile: Dockerfile
  ports:
    - "8086:8086"
  environment:
    SPRING_KAFKA_BOOTSTRAP_SERVERS: kafka:29092
  depends_on:
    - kafka
```

## Adding Custom Job Execution Logic

### Example: Database Backup Job

1. **Create Job Handler**:

```java
package com.pulsequeue.worker.handler;

import com.pulsequeue.common.dto.JobDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DatabaseBackupHandler implements JobHandler {
    
    @Override
    public boolean canHandle(JobDto job) {
        return "database-backup".equals(job.getName());
    }
    
    @Override
    public void execute(JobDto job) {
        String database = (String) job.getPayload().get("database");
        String backupPath = (String) job.getPayload().get("backupPath");
        
        log.info("Starting backup of database: {} to {}", database, backupPath);
        
        // Implement backup logic
        performBackup(database, backupPath);
        
        log.info("Backup completed successfully");
    }
    
    private void performBackup(String database, String backupPath) {
        // Your backup implementation
    }
}
```

2. **Update JobExecutor**:

```java
@Service
@RequiredArgsConstructor
@Slf4j
public class JobExecutor {
    
    private final List<JobHandler> jobHandlers;
    
    private boolean executeJobLogic(JobDto job) {
        // Find appropriate handler
        for (JobHandler handler : jobHandlers) {
            if (handler.canHandle(job)) {
                handler.execute(job);
                return true;
            }
        }
        
        // Default execution logic
        return executeDefault(job);
    }
}
```

## Adding New AI Feature

### Example: Job Duration Prediction

1. **Create Entity**:

```java
@Entity
@Table(name = "job_duration_metrics")
public class JobDurationMetric {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String jobName;
    private Long durationMs;
    private Instant executedAt;
}
```

2. **Create Service**:

```java
@Service
@RequiredArgsConstructor
public class DurationPredictionService {
    
    private final JobDurationMetricRepository repository;
    
    public Long predictDuration(String jobName) {
        List<JobDurationMetric> metrics = repository
            .findRecentByJobName(jobName, Instant.now().minus(30, ChronoUnit.DAYS));
        
        if (metrics.isEmpty()) {
            return 300000L; // Default 5 minutes
        }
        
        // Calculate average
        double avgDuration = metrics.stream()
            .mapToLong(JobDurationMetric::getDurationMs)
            .average()
            .orElse(300000.0);
        
        // Add 20% buffer
        return (long) (avgDuration * 1.2);
    }
}
```

3. **Add API Endpoint**:

```java
@RestController
@RequestMapping("/api/ai")
public class AiController {
    
    @PostMapping("/predict-duration")
    public ResponseEntity<DurationPredictionResponse> predictDuration(
            @RequestBody Map<String, String> request) {
        String jobName = request.get("jobName");
        Long predictedDuration = durationPredictionService.predictDuration(jobName);
        
        return ResponseEntity.ok(DurationPredictionResponse.builder()
            .jobName(jobName)
            .predictedDurationMs(predictedDuration)
            .build());
    }
}
```

## Adding Circuit Breaker

### Using Resilience4j

1. **Add Dependency** to `job-service/pom.xml`:

```xml
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot3</artifactId>
    <version>2.1.0</version>
</dependency>
```

2. **Configure** in `application.yml`:

```yaml
resilience4j:
  circuitbreaker:
    instances:
      jobService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        minimumNumberOfCalls: 5
        permittedNumberOfCallsInHalfOpenState: 3
        automaticTransitionFromOpenToHalfOpenEnabled: true
        waitDurationInOpenState: 5s
        failureRateThreshold: 50
        eventConsumerBufferSize: 10
```

3. **Apply to Service**:

```java
@Service
@RequiredArgsConstructor
public class JobService {
    
    @CircuitBreaker(name = "jobService", fallbackMethod = "createJobFallback")
    public JobDto createJob(CreateJobRequest request, String userId, String idempotencyKey) {
        // Existing implementation
    }
    
    private JobDto createJobFallback(CreateJobRequest request, String userId, 
                                     String idempotencyKey, Exception ex) {
        log.error("Circuit breaker activated, falling back", ex);
        throw new ServiceUnavailableException("Job service temporarily unavailable");
    }
}
```

## Adding Distributed Tracing

### Using OpenTelemetry

1. **Add Dependencies**:

```xml
<dependency>
    <groupId>io.opentelemetry</groupId>
    <artifactId>opentelemetry-api</artifactId>
    <version>1.32.0</version>
</dependency>
<dependency>
    <groupId>io.opentelemetry.instrumentation</groupId>
    <artifactId>opentelemetry-spring-boot-starter</artifactId>
    <version>1.32.0-alpha</version>
</dependency>
```

2. **Configure** in `application.yml`:

```yaml
otel:
  traces:
    exporter: jaeger
  exporter:
    jaeger:
      endpoint: http://jaeger:14250
  service:
    name: ${spring.application.name}
```

3. **Add Custom Spans**:

```java
@Service
@RequiredArgsConstructor
public class JobExecutor {
    
    private final Tracer tracer;
    
    public void executeJob(JobDto job) {
        Span span = tracer.spanBuilder("execute-job")
            .setAttribute("job.id", job.getId())
            .setAttribute("job.type", job.getType().name())
            .startSpan();
        
        try (Scope scope = span.makeCurrent()) {
            // Execute job
            executeJobLogic(job);
            span.setStatus(StatusCode.OK);
        } catch (Exception e) {
            span.setStatus(StatusCode.ERROR, e.getMessage());
            span.recordException(e);
            throw e;
        } finally {
            span.end();
        }
    }
}
```

## Adding Webhook Notifications

1. **Create Webhook Entity**:

```java
@Entity
@Table(name = "webhooks")
public class Webhook {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String userId;
    private String url;
    private String secret;
    
    @ElementCollection
    private Set<JobEventType> subscribedEvents;
}
```

2. **Create Webhook Service**:

```java
@Service
@RequiredArgsConstructor
public class WebhookService {
    
    private final WebhookRepository webhookRepository;
    private final RestTemplate restTemplate;
    
    public void notifyWebhooks(JobEvent event) {
        List<Webhook> webhooks = webhookRepository
            .findByUserIdAndSubscribedEventsContaining(
                event.getJob().getUserId(), 
                event.getEventType()
            );
        
        for (Webhook webhook : webhooks) {
            sendWebhook(webhook, event);
        }
    }
    
    private void sendWebhook(Webhook webhook, JobEvent event) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("X-Webhook-Signature", generateSignature(webhook.getSecret(), event));
            
            HttpEntity<JobEvent> request = new HttpEntity<>(event, headers);
            restTemplate.postForEntity(webhook.getUrl(), request, String.class);
        } catch (Exception e) {
            log.error("Failed to send webhook to: {}", webhook.getUrl(), e);
        }
    }
}
```

## Performance Optimization Tips

### 1. Database Query Optimization

```java
// Use JOIN FETCH to avoid N+1 queries
@Query("SELECT j FROM Job j LEFT JOIN FETCH j.retryPolicy WHERE j.userId = :userId")
Page<Job> findByUserIdWithRetryPolicy(@Param("userId") String userId, Pageable pageable);

// Use projections for read-only queries
interface JobSummary {
    String getId();
    String getName();
    JobStatus getStatus();
}

@Query("SELECT j.id as id, j.name as name, j.status as status FROM Job j WHERE j.userId = :userId")
List<JobSummary> findJobSummariesByUserId(@Param("userId") String userId);
```

### 2. Kafka Optimization

```yaml
spring:
  kafka:
    consumer:
      max-poll-records: 100  # Batch processing
      fetch-min-size: 1024   # Wait for more data
    producer:
      batch-size: 16384      # Larger batches
      linger-ms: 10          # Wait before sending
      compression-type: snappy  # Compress messages
```

### 3. Redis Optimization

```java
// Use pipeline for multiple operations
redisTemplate.executePipelined(new SessionCallback<Object>() {
    @Override
    public Object execute(RedisOperations operations) throws DataAccessException {
        for (String key : keys) {
            operations.opsForValue().get(key);
        }
        return null;
    }
});
```

## Testing New Features

### Integration Test Example

```java
@SpringBootTest
@Testcontainers
class JobServiceIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");
    
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
        .withExposedPorts(6379);
    
    @Autowired
    private JobService jobService;
    
    @Test
    void shouldCreateAndExecuteJob() {
        // Test implementation
    }
}
```

## Deployment Considerations

### Kubernetes Deployment

See example manifests in `k8s/` directory (to be created):

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: job-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: job-service
  template:
    metadata:
      labels:
        app: job-service
    spec:
      containers:
      - name: job-service
        image: pulsequeue/job-service:1.0.0
        ports:
        - containerPort: 8082
        env:
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: db-secret
              key: url
```

## Contributing Your Extensions

1. Fork the repository
2. Create a feature branch
3. Implement your extension
4. Add tests
5. Update documentation
6. Submit a pull request

See CONTRIBUTING.md for detailed guidelines.
