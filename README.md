# PulseQueue - AI-Enhanced Distributed Job Scheduling Platform

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

> **⚠️ SECURITY NOTICE**: This project uses default credentials for local development. **NEVER deploy to production without changing secrets!** See [SECURITY.md](SECURITY.md) for details.

## What is PulseQueue?

### Architecture Overview
PulseQueue is a microservices-based distributed job scheduling platform that provides:
- Exactly-once job execution guarantees
- Distributed worker pools with auto-scaling capabilities
- AI-powered failure analysis and retry optimization
- Support for immediate, delayed, and recurring jobs

### Microservices

1. **API Gateway** (Port 8080)
   - Request routing and load balancing
   - JWT authentication
   - Rate limiting using Redis

2. **Auth Service** (Port 8081)
   - User registration and authentication
   - JWT token generation and validation
   - Role-based access control (ADMIN, CLIENT)

3. **Job Service** (Port 8082)
   - Job CRUD operations
   - Job metadata persistence (PostgreSQL)
   - Idempotency key support
   - Job status tracking

4. **Scheduler Service** (Port 8083)
   - Delayed job scheduling
   - Cron-based recurring jobs
   - Leader election using Redis
   - Publishes jobs to Kafka

5. **Worker Service** (Port 8084+)
   - Consumes jobs from Kafka
   - Executes job tasks
   - Retry with exponential backoff
   - Dead-letter queue handling

6. **AI Intelligence Service** (Port 8085)
   - Failure root cause analysis
   - Retry optimization using ML
   - Natural language job parsing

### Technology Stack

- **Backend**: Java 17, Spring Boot 3
- **Persistence**: PostgreSQL, Hibernate/JPA, Flyway
- **Messaging**: Kafka
- **Caching**: Redis (distributed locks, rate limiting, idempotency)
- **Observability**: Micrometer, Prometheus
- **Testing**: JUnit 5, Mockito, Testcontainers
- **Documentation**: OpenAPI 3 / Swagger

### Data Flow

```
Client → API Gateway → Job Service → PostgreSQL
                                   ↓
                            Kafka (job.created)
                                   ↓
                    ┌──────────────┴──────────────┐
                    ↓                             ↓
            Scheduler Service              Worker Service
            (delayed/cron)                 (immediate)
                    ↓                             ↓
            Kafka (job.scheduled)         Execute Job
                    ↓                             ↓
            Worker Service                Success/Failure
                    ↓                             ↓
            Execute Job                   Kafka (job.completed)
                    ↓                             ↓
            Success/Failure               Job Service (update)
                    ↓
            AI Intelligence Service
            (failure analysis)
```

### Distributed Systems Guarantees

1. **Exactly-Once Execution**
   - Redis distributed locks per job ID
   - Idempotency keys for API operations
   - Kafka consumer offset management

2. **Fault Tolerance**
   - Retry with exponential backoff
   - Dead-letter queue for failed jobs
   - Circuit breaker patterns
   - Graceful shutdown handling

3. **High Availability**
   - Stateless services (horizontal scaling)
   - Leader election for scheduler
   - Database connection pooling
   - Health checks and readiness probes

### AI Integration

1. **Intelligent Retry Optimization**
   - Collects historical failure patterns
   - Predicts optimal retry delays
   - Reduces unnecessary retries

2. **Failure Classification**
   - Analyzes stack traces and logs
   - Categories: TRANSIENT, PERMANENT, CONFIGURATION, RESOURCE
   - Provides remediation suggestions

3. **Natural Language Job Parsing**
   - Converts plain English to job configuration
   - Extracts cron expressions, retry policies, timeouts

### Scaling Strategy

- **Horizontal Scaling**: All services are stateless
- **Kafka Partitioning**: Jobs distributed by job ID hash
- **Worker Pool**: Auto-scale based on queue depth
- **Database**: Read replicas for query optimization
- **Redis Cluster**: For high-throughput caching

### Trade-offs

1. **Eventual Consistency**: Job status updates may lag slightly
2. **Kafka Overhead**: Adds latency vs in-memory queues (gains durability)
3. **Redis Dependency**: Critical for distributed locks (mitigated with Redis Sentinel)
4. **AI Latency**: Failure analysis is async to avoid blocking execution

### Failure Scenarios

1. **Worker Crash**: Job redelivered after visibility timeout
2. **Kafka Down**: Jobs buffered in Job Service, retry publishing
3. **Database Down**: Circuit breaker opens, return 503
4. **Redis Down**: Fallback to local rate limiting, disable distributed locks temporarily
5. **Scheduler Leader Failure**: New leader elected within 5 seconds

## Quick Start

> **⚠️ Prerequisites**: Docker, Docker Compose, Java 17, Maven 3.8+

### 1. Clone and Setup

```bash
# Clone repository
git clone <repository-url>
cd pulsequeue

# Copy environment template
cp .env.example .env

# (Optional) Generate secure JWT secret for local testing
# openssl rand -base64 32
# Then update JWT_SECRET in .env file
```

### 2. Build and Start

```bash
# Build all services
chmod +x build-all.sh
./build-all.sh

# Start infrastructure and services
docker-compose up -d

# Wait for services to be healthy (30-60 seconds)
docker-compose ps
```

### 3. Verify and Test

```bash
# Check health
curl http://localhost:8080/actuator/health

# Run API tests
chmod +x test-api.sh
./test-api.sh

# Access Swagger UI
open http://localhost:8080/swagger-ui.html
```

## System Design

### Build Individual Service
```bash
cd job-service
mvn clean package
```

### Run Tests
```bash
mvn test
```

### Database Migrations
```bash
# Migrations run automatically on startup via Flyway
# Located in: src/main/resources/db/migration/
```

## Monitoring

- **Metrics**: Exposed via `/actuator/prometheus` on each service
- **Logs**: Structured JSON logging to stdout
- **Health**: `/actuator/health` endpoints

## 📚 Documentation

### Getting Started
- **[QUICKSTART.md](QUICKSTART.md)** - Step-by-step setup guide
- **[README.md](README.md)** - This file - project overview

### Security & Deployment
- **[SECURITY.md](SECURITY.md)** - ⚠️ **CRITICAL: Read before production!**
- **[DEPLOYMENT.md](DEPLOYMENT.md)** - Production deployment guide
- **[PRODUCTION_CHECKLIST.md](PRODUCTION_CHECKLIST.md)** - Pre-deployment checklist
- **[HARDENING_SUMMARY.md](HARDENING_SUMMARY.md)** - Security improvements applied

### Architecture & Design
- **[ARCHITECTURE.md](ARCHITECTURE.md)** - Design decisions and trade-offs
- **[SYSTEM_DIAGRAM.md](SYSTEM_DIAGRAM.md)** - Visual architecture diagrams
- **[STRUCTURE.md](STRUCTURE.md)** - Project structure and file organization

### Development
- **[CONTRIBUTING.md](CONTRIBUTING.md)** - Contribution guidelines
- **[EXTENDING.md](EXTENDING.md)** - How to add new features
- **[TESTING.md](TESTING.md)** - Comprehensive testing guide

### Reference
- **[INTERVIEW_GUIDE.md](INTERVIEW_GUIDE.md)** - Discussion topics for interviews
- **[FAQ.md](FAQ.md)** - Frequently asked questions
- **[PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)** - Project statistics and overview
- **[CHANGELOG.md](CHANGELOG.md)** - Version history

## ⚠️ Production Deployment Warning

**This project is configured for local development and demos.** Before production:

1. **Change all default secrets** (see [SECURITY.md](SECURITY.md))
2. **Enable TLS/SSL** for all communication
3. **Use managed services** (RDS, ElastiCache, MSK)
4. **Implement proper monitoring** and alerting
5. **Add security hardening** (see security checklist)
6. **Review and test** all failure scenarios

## License

MIT License - See [LICENSE](LICENSE) for details

**Disclaimer**: This software is provided "as is" for educational purposes. Use in production at your own risk.
