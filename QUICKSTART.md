# PulseQueue Quick Start Guide

> **⚠️ Security Warning**: This guide uses default credentials for local development. **Never use these in production!** See [SECURITY.md](SECURITY.md) for production deployment.

## Prerequisites

- Docker & Docker Compose
- Java 17
- Maven 3.8+
- curl (for testing)

## Step 1: Clone and Setup

```bash
# Clone repository
git clone <repository-url>
cd pulsequeue

# Copy environment template
cp .env.example .env

# ⚠️ IMPORTANT: For production, update secrets in .env
# Generate secure JWT secret:
# openssl rand -base64 32
# Then edit .env and update JWT_SECRET and POSTGRES_PASSWORD
```

## Step 2: Build the Project

```bash
# Make build script executable
chmod +x build-all.sh

# Build all services (includes validation)
./build-all.sh
```

This will:
1. Validate Java 17+ is installed
2. Build common-lib and install to local Maven repo
3. Build all 6 microservices
4. Create JAR files in each service's target/ directory

## Step 3: Start Infrastructure & Services

```bash
# Start all services
docker-compose up -d

# Wait for services to be healthy (30-90 seconds)
# Run health check script
chmod +x startup-check.sh
./startup-check.sh
```

Services will start in this order:
1. PostgreSQL, Redis, Zookeeper, Kafka
2. Auth Service, Job Service, Scheduler Service
3. Worker Service, AI Intelligence Service
4. API Gateway

## Step 4: Verify Services are Running

```bash
# Check API Gateway health
curl http://localhost:8080/actuator/health

# Check all service health
curl http://localhost:8081/actuator/health  # Auth Service
curl http://localhost:8082/actuator/health  # Job Service
curl http://localhost:8083/actuator/health  # Scheduler Service
curl http://localhost:8084/actuator/health  # Worker Service
curl http://localhost:8085/actuator/health  # AI Service
```

All should return `{"status":"UP"}`

## Step 4: Run API Tests

```bash
# Make test script executable
chmod +x test-api.sh

# Run comprehensive API tests
./test-api.sh
```

This script will:
1. Register a new user
2. Login and get JWT token
3. Create immediate job
4. Create recurring job
5. Query job status
6. Test AI features (NLP parsing, retry optimization)

## Step 5: Monitor Job Execution

```bash
# Watch worker logs to see jobs being executed
docker-compose logs -f worker-service

# You should see output like:
# worker-service | Executing job: abc-123 (attempt 1)
# worker-service | Job abc-123 completed successfully
```

## Step 6: Access Swagger UI

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

You can explore and test all APIs interactively.

## Step 7: View Metrics

```bash
# Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Job Service metrics
curl http://localhost:8082/actuator/metrics

# Worker Service metrics
curl http://localhost:8084/actuator/metrics
```

## Common Use Cases

### Use Case 1: Schedule a Daily Report

```bash
# Get token first (from test-api.sh or login)
TOKEN="your-jwt-token"

curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "daily-sales-report",
    "type": "RECURRING",
    "cronExpression": "0 0 9 * * ?",
    "payload": {
      "reportType": "sales",
      "recipients": ["manager@company.com"],
      "format": "pdf"
    },
    "retryPolicy": {
      "maxRetries": 3,
      "initialDelaySeconds": 5,
      "backoffMultiplier": 2.0
    },
    "timeoutSeconds": 600
  }'
```

### Use Case 2: One-Time Data Migration

```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: migration-2024-01-01" \
  -d '{
    "name": "user-data-migration",
    "type": "IMMEDIATE",
    "payload": {
      "sourceDb": "legacy_db",
      "targetDb": "new_db",
      "tables": ["users", "profiles", "preferences"]
    },
    "retryPolicy": {
      "maxRetries": 5,
      "initialDelaySeconds": 10,
      "backoffMultiplier": 2.0,
      "maxDelaySeconds": 300
    },
    "timeoutSeconds": 3600
  }'
```

### Use Case 3: Scheduled Maintenance

```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "database-cleanup",
    "type": "RECURRING",
    "cronExpression": "0 0 2 * * ?",
    "payload": {
      "operation": "cleanup",
      "tables": ["logs", "temp_data"],
      "retentionDays": 30
    },
    "retryPolicy": {
      "maxRetries": 2,
      "initialDelaySeconds": 60,
      "backoffMultiplier": 1.5
    }
  }'
```

### Use Case 4: Natural Language Job Creation

```bash
# Parse natural language to job config
curl -X POST http://localhost:8080/api/ai/parse-job \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Send email notifications every Monday at 9am, retry 3 times if failed"
  }'

# Response:
# {
#   "cronExpression": "0 0 9 ? * MON",
#   "maxRetries": 3,
#   "timeoutSeconds": 300
# }
```

## Troubleshooting

### Services won't start

```bash
# Check logs
docker-compose logs

# Restart specific service
docker-compose restart job-service

# Rebuild and restart
docker-compose up -d --build job-service
```

### Jobs not executing

```bash
# Check Kafka topics exist
docker-compose exec kafka kafka-topics --list --bootstrap-server localhost:9092

# Should see: job-events, job-results

# Check worker service logs
docker-compose logs worker-service | grep -i error

# Check Kafka consumer group
docker-compose exec kafka kafka-consumer-groups \
  --bootstrap-server localhost:9092 \
  --describe --group worker-service
```

### Database connection errors

```bash
# Check PostgreSQL is running
docker-compose ps postgres

# Check database exists
docker-compose exec postgres psql -U pulsequeue -c "\l"

# View database logs
docker-compose logs postgres
```

### Redis connection errors

```bash
# Check Redis is running
docker-compose ps redis

# Test Redis connection
docker-compose exec redis redis-cli ping
# Should return: PONG
```

## Scaling

### Scale Worker Service

```bash
# Scale to 5 workers
docker-compose up -d --scale worker-service=5

# Verify
docker-compose ps worker-service
```

### Scale Job Service

```bash
# Scale to 3 instances
docker-compose up -d --scale job-service=3
```

## Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (clean slate)
docker-compose down -v

# Stop specific service
docker-compose stop worker-service
```

## Next Steps

1. **Explore the code**: Start with `job-service/src/main/java/com/pulsequeue/job/service/JobService.java`
2. **Read architecture docs**: See `ARCHITECTURE.md` for design decisions
3. **Review interview guide**: See `INTERVIEW_GUIDE.md` for discussion topics
4. **Run tests**: See `TESTING.md` for comprehensive testing guide
5. **Customize**: Modify job execution logic in `worker-service/src/main/java/com/pulsequeue/worker/service/JobExecutor.java`

## Production Considerations

Before deploying to production:

1. **Change JWT secret**: Update `JWT_SECRET` environment variable
2. **Use managed services**: Replace Docker containers with managed PostgreSQL, Redis, Kafka
3. **Enable TLS**: Add HTTPS/TLS for all service communication
4. **Set up monitoring**: Configure Prometheus + Grafana for metrics
5. **Configure logging**: Use ELK stack or similar for centralized logging
6. **Add circuit breakers**: Implement Resilience4j for fault tolerance
7. **Database migrations**: Review and test all Flyway migrations
8. **Resource limits**: Set appropriate CPU/memory limits in Docker/K8s
9. **Backup strategy**: Configure automated backups for PostgreSQL
10. **Security scanning**: Run security scans on Docker images

## Support

For issues or questions:
1. Check logs: `docker-compose logs [service-name]`
2. Review documentation in this repository
3. Check service health endpoints
4. Verify environment variables are set correctly
