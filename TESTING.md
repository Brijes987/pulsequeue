# PulseQueue Testing Guide

## Running Tests

### Unit Tests
```bash
# Test all services
mvn test

# Test specific service
cd job-service
mvn test
```

### Integration Tests
```bash
# Start infrastructure
docker-compose up -d postgres redis kafka

# Run integration tests
mvn verify -P integration-tests
```

### Manual API Testing

1. **Start all services**:
```bash
docker-compose up -d
```

2. **Wait for services to be healthy** (30-60 seconds):
```bash
docker-compose ps
```

3. **Run test script**:
```bash
chmod +x test-api.sh
./test-api.sh
```

## Test Scenarios

### 1. Immediate Job Execution
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test-immediate",
    "type": "IMMEDIATE",
    "payload": {"data": "test"}
  }'
```

**Expected**: Job executes within seconds, status changes to COMPLETED

### 2. Delayed Job Execution
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test-delayed",
    "type": "DELAYED",
    "scheduledAt": "2024-12-31T23:59:59Z",
    "payload": {"data": "test"}
  }'
```

**Expected**: Job scheduled for future execution

### 3. Recurring Job
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test-recurring",
    "type": "RECURRING",
    "cronExpression": "0 * * * * ?",
    "payload": {"data": "test"}
  }'
```

**Expected**: Job executes every minute

### 4. Job with Retry
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "test-retry",
    "type": "IMMEDIATE",
    "payload": {"data": "test"},
    "retryPolicy": {
      "maxRetries": 3,
      "initialDelaySeconds": 1,
      "backoffMultiplier": 2.0
    }
  }'
```

**Expected**: If job fails, retries with exponential backoff

### 5. Idempotency Test
```bash
# Send same request twice with same idempotency key
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: unique-key-123" \
  -d '{
    "name": "test-idempotent",
    "type": "IMMEDIATE",
    "payload": {"data": "test"}
  }'
```

**Expected**: Second request returns error "Duplicate request"

### 6. Rate Limiting Test
```bash
# Send 101 requests rapidly
for i in {1..101}; do
  curl -X GET http://localhost:8080/api/jobs \
    -H "Authorization: Bearer $TOKEN"
done
```

**Expected**: 101st request returns 429 (Rate Limit Exceeded)

### 7. AI Failure Analysis
```bash
curl -X POST http://localhost:8080/api/ai/analyze-failure \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "jobId": "test-job-id",
    "errorMessage": "Connection timeout",
    "stackTrace": "java.net.SocketTimeoutException: connect timed out"
  }'
```

**Expected**: Returns failure category (TRANSIENT) with remediation

### 8. Natural Language Job Parsing
```bash
curl -X POST http://localhost:8080/api/ai/parse-job \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Run every day at 3pm, retry 5 times"
  }'
```

**Expected**: Returns cron expression "0 0 15 * * ?" and maxRetries: 5

## Monitoring Tests

### Check Prometheus Metrics
```bash
curl http://localhost:8080/actuator/prometheus
```

### Check Health
```bash
curl http://localhost:8080/actuator/health
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f worker-service

# Job execution logs
docker-compose logs -f worker-service | grep "Executing job"
```

## Load Testing

### Using Apache Bench
```bash
# 1000 requests, 10 concurrent
ab -n 1000 -c 10 -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/jobs
```

### Using k6
```javascript
import http from 'k6/http';

export default function() {
  const payload = JSON.stringify({
    name: 'load-test-job',
    type: 'IMMEDIATE',
    payload: { data: 'test' }
  });
  
  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer YOUR_TOKEN'
    }
  };
  
  http.post('http://localhost:8080/api/jobs', payload, params);
}
```

Run: `k6 run --vus 10 --duration 30s load-test.js`

## Failure Testing

### 1. Kill Worker During Job Execution
```bash
docker-compose stop worker-service
# Wait 10 seconds
docker-compose start worker-service
```

**Expected**: Job redelivered and executed by restarted worker

### 2. Kill Scheduler Leader
```bash
docker-compose stop scheduler-service
# Wait 10 seconds
docker-compose start scheduler-service
```

**Expected**: New leader elected, scheduled jobs resume

### 3. Kafka Failure
```bash
docker-compose stop kafka
# Wait 30 seconds
docker-compose start kafka
```

**Expected**: Services reconnect, buffered messages processed

### 4. Database Failure
```bash
docker-compose stop postgres
```

**Expected**: Services return 503, circuit breaker opens

### 5. Redis Failure
```bash
docker-compose stop redis
```

**Expected**: Rate limiting degrades, locks fail-open

## Performance Benchmarks

### Expected Throughput
- Job creation: 500-1000 req/s
- Job execution: 100-500 jobs/s (depends on job duration)
- API Gateway: 2000-5000 req/s

### Expected Latency (p95)
- Job creation: < 100ms
- Job retrieval: < 50ms
- Job execution start: < 5s
- Retry delay: Configurable (1s - 300s)

## Troubleshooting

### Jobs not executing
1. Check Kafka topics: `docker-compose exec kafka kafka-topics --list --bootstrap-server localhost:9092`
2. Check consumer lag: `docker-compose logs worker-service | grep "consumer lag"`
3. Check worker logs: `docker-compose logs worker-service`

### High latency
1. Check database connections: `curl http://localhost:8082/actuator/metrics/hikari.connections.active`
2. Check Kafka consumer lag
3. Check Redis memory: `docker-compose exec redis redis-cli INFO memory`

### Authentication failures
1. Check JWT secret matches across services
2. Verify token expiration
3. Check auth service logs: `docker-compose logs auth-service`
