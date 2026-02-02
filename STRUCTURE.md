# PulseQueue Project Structure

## Complete Directory Tree

```
pulsequeue/
│
├── README.md                          # Main project overview
├── QUICKSTART.md                      # Quick start guide
├── ARCHITECTURE.md                    # Architecture decisions and trade-offs
├── INTERVIEW_GUIDE.md                 # Interview discussion topics
├── TESTING.md                         # Comprehensive testing guide
├── SYSTEM_DIAGRAM.md                  # Visual architecture diagrams
├── PROJECT_SUMMARY.md                 # Project overview and statistics
├── CONTRIBUTING.md                    # Contribution guidelines
├── EXTENDING.md                       # Guide for extending the system
├── FAQ.md                             # Frequently asked questions
├── CHANGELOG.md                       # Version history
├── STRUCTURE.md                       # This file
├── LICENSE                            # MIT License
│
├── .gitignore                         # Git ignore patterns
├── .env.example                       # Environment variables template
├── pom.xml                            # Parent Maven POM
├── docker-compose.yml                 # Docker Compose orchestration
├── build-all.sh                       # Build script for all services
├── test-api.sh                        # API testing script
│
├── common-lib/                        # Shared library
│   ├── pom.xml
│   └── src/
│       └── main/
│           └── java/com/pulsequeue/common/
│               ├── dto/
│               │   ├── JobDto.java
│               │   ├── JobType.java
│               │   ├── JobStatus.java
│               │   └── RetryPolicyDto.java
│               ├── event/
│               │   ├── JobEvent.java
│               │   └── JobEventType.java
│               └── exception/
│                   └── ErrorResponse.java
│
├── api-gateway/                       # API Gateway Service (Port 8080)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       └── main/
│           ├── java/com/pulsequeue/gateway/
│           │   ├── ApiGatewayApplication.java
│           │   ├── config/
│           │   │   └── WebConfig.java
│           │   ├── controller/
│           │   │   └── ProxyController.java
│           │   ├── filter/
│           │   │   ├── JwtAuthenticationFilter.java
│           │   │   └── RateLimitFilter.java
│           │   └── security/
│           │       └── JwtUtil.java
│           └── resources/
│               └── application.yml
│
├── auth-service/                      # Authentication Service (Port 8081)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/pulsequeue/auth/
│       │   │   ├── AuthServiceApplication.java
│       │   │   ├── config/
│       │   │   │   └── SecurityConfig.java
│       │   │   ├── controller/
│       │   │   │   └── AuthController.java
│       │   │   ├── dto/
│       │   │   │   ├── LoginRequest.java
│       │   │   │   ├── RegisterRequest.java
│       │   │   │   └── AuthResponse.java
│       │   │   ├── entity/
│       │   │   │   ├── User.java
│       │   │   │   └── UserRole.java
│       │   │   ├── exception/
│       │   │   │   └── GlobalExceptionHandler.java
│       │   │   ├── repository/
│       │   │   │   └── UserRepository.java
│       │   │   ├── security/
│       │   │   │   └── JwtUtil.java
│       │   │   └── service/
│       │   │       └── AuthService.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       │           └── V1__create_users_table.sql
│       └── test/
│           └── java/com/pulsequeue/auth/
│
├── job-service/                       # Job Management Service (Port 8082)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/pulsequeue/job/
│       │   │   ├── JobServiceApplication.java
│       │   │   ├── config/
│       │   │   │   └── KafkaConfig.java
│       │   │   ├── controller/
│       │   │   │   └── JobController.java
│       │   │   ├── dto/
│       │   │   │   └── CreateJobRequest.java
│       │   │   ├── entity/
│       │   │   │   ├── Job.java
│       │   │   │   ├── JobExecution.java
│       │   │   │   ├── RetryPolicy.java
│       │   │   │   └── DeadLetterJob.java
│       │   │   ├── listener/
│       │   │   │   └── JobResultListener.java
│       │   │   ├── mapper/
│       │   │   │   └── JobMapper.java
│       │   │   ├── repository/
│       │   │   │   ├── JobRepository.java
│       │   │   │   ├── JobExecutionRepository.java
│       │   │   │   └── DeadLetterJobRepository.java
│       │   │   └── service/
│       │   │       ├── JobService.java
│       │   │       └── IdempotencyService.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       │           └── V1__create_jobs_tables.sql
│       └── test/
│           └── java/com/pulsequeue/job/
│
├── scheduler-service/                 # Job Scheduler Service (Port 8083)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/pulsequeue/scheduler/
│       │   │   ├── SchedulerServiceApplication.java
│       │   │   ├── entity/
│       │   │   │   └── ScheduledJob.java
│       │   │   ├── listener/
│       │   │   │   └── JobEventListener.java
│       │   │   ├── repository/
│       │   │   │   └── ScheduledJobRepository.java
│       │   │   └── service/
│       │   │       ├── JobSchedulerService.java
│       │   │       ├── LeaderElectionService.java
│       │   │       └── CronService.java
│       │   └── resources/
│       │       ├── application.yml
│       │       └── db/migration/
│       │           └── V1__create_scheduled_jobs_table.sql
│       └── test/
│           └── java/com/pulsequeue/scheduler/
│               └── service/
│                   └── CronServiceTest.java
│
├── worker-service/                    # Job Execution Service (Port 8084)
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/pulsequeue/worker/
│       │   │   ├── WorkerServiceApplication.java
│       │   │   ├── config/
│       │   │   │   └── AsyncConfig.java
│       │   │   ├── listener/
│       │   │   │   └── JobEventListener.java
│       │   │   └── service/
│       │   │       ├── JobExecutor.java
│       │   │       ├── DistributedLockService.java
│       │   │       └── RetryService.java
│       │   └── resources/
│       │       └── application.yml
│       └── test/
│           └── java/com/pulsequeue/worker/
│               └── service/
│                   └── DistributedLockServiceTest.java
│
└── ai-intelligence-service/           # AI Intelligence Service (Port 8085)
    ├── Dockerfile
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/pulsequeue/ai/
        │   │   ├── AiIntelligenceServiceApplication.java
        │   │   ├── controller/
        │   │   │   └── AiController.java
        │   │   ├── dto/
        │   │   │   ├── FailureAnalysisResponse.java
        │   │   │   ├── RetryRecommendationResponse.java
        │   │   │   └── ParsedJobConfig.java
        │   │   ├── entity/
        │   │   │   ├── FailureAnalysis.java
        │   │   │   ├── FailureCategory.java
        │   │   │   └── RetryMetric.java
        │   │   ├── listener/
        │   │   │   └── JobResultListener.java
        │   │   ├── repository/
        │   │   │   ├── FailureAnalysisRepository.java
        │   │   │   └── RetryMetricRepository.java
        │   │   └── service/
        │   │       ├── FailureAnalysisService.java
        │   │       ├── RetryOptimizationService.java
        │   │       └── NaturalLanguageJobParser.java
        │   └── resources/
        │       ├── application.yml
        │       └── db/migration/
        │           └── V1__create_ai_tables.sql
        └── test/
            └── java/com/pulsequeue/ai/
                └── service/
                    └── NaturalLanguageJobParserTest.java
```

## Service Breakdown

### API Gateway (8080)
**Purpose**: Single entry point for all client requests
**Key Components**:
- JWT authentication filter
- Rate limiting (Redis-based)
- Request routing to backend services
- Swagger UI aggregation

### Auth Service (8081)
**Purpose**: User authentication and authorization
**Key Components**:
- User registration and login
- JWT token generation
- Password hashing (BCrypt)
- Role-based access control

**Database Tables**:
- `users`: User accounts and credentials

### Job Service (8082)
**Purpose**: Job lifecycle management
**Key Components**:
- Job CRUD operations
- Idempotency handling
- Job status tracking
- Kafka event publishing

**Database Tables**:
- `jobs`: Job metadata
- `retry_policies`: Retry configurations
- `job_executions`: Execution history
- `dead_letter_jobs`: Failed jobs

### Scheduler Service (8083)
**Purpose**: Delayed and recurring job scheduling
**Key Components**:
- Leader election (Redis-based)
- Cron expression parsing
- Scheduled job management
- Job triggering at scheduled times

**Database Tables**:
- `scheduled_jobs`: Scheduled job metadata

### Worker Service (8084)
**Purpose**: Job execution
**Key Components**:
- Kafka consumer for job events
- Distributed locking (Redis)
- Retry logic with exponential backoff
- Job execution and result publishing

**No Database**: Stateless service

### AI Intelligence Service (8085)
**Purpose**: AI-powered job analysis
**Key Components**:
- Failure classification
- Retry optimization
- Natural language parsing
- Historical analysis

**Database Tables**:
- `failure_analyses`: Failure analysis results
- `retry_metrics`: Historical retry data

## Infrastructure Components

### PostgreSQL
**Purpose**: Primary data store
**Port**: 5432
**Databases**: pulsequeue
**Tables**: 8 tables across services

### Redis
**Purpose**: Caching, locking, rate limiting
**Port**: 6379
**Use Cases**:
- Distributed locks
- Leader election
- Rate limiting
- Idempotency keys

### Apache Kafka
**Purpose**: Event-driven messaging
**Port**: 9092
**Topics**:
- `job-events`: Job lifecycle events
- `job-results`: Job execution results
**Partitions**: 6 per topic

### Zookeeper
**Purpose**: Kafka coordination
**Port**: 2181

## Configuration Files

### docker-compose.yml
Orchestrates all services and infrastructure components

### application.yml (per service)
Service-specific configuration:
- Server port
- Database connection
- Kafka configuration
- Redis connection
- JWT settings
- Logging configuration

### pom.xml (per service)
Maven dependencies and build configuration

### Dockerfile (per service)
Multi-stage Docker build:
1. Build stage: Compile Java code
2. Runtime stage: Run JAR file

## Database Migrations

Each service with database access has Flyway migrations:
- `src/main/resources/db/migration/V1__*.sql`
- Versioned, sequential migrations
- Automatically applied on startup

## Testing Structure

```
src/test/java/com/pulsequeue/[service]/
├── service/
│   └── *ServiceTest.java          # Unit tests
├── integration/
│   └── *IntegrationTest.java      # Integration tests
└── controller/
    └── *ControllerTest.java       # API tests
```

## Documentation Structure

```
docs/
├── README.md                      # Main overview
├── QUICKSTART.md                  # Getting started
├── ARCHITECTURE.md                # Design decisions
├── INTERVIEW_GUIDE.md             # Interview prep
├── TESTING.md                     # Testing guide
├── SYSTEM_DIAGRAM.md              # Visual diagrams
├── PROJECT_SUMMARY.md             # Project stats
├── CONTRIBUTING.md                # Contribution guide
├── EXTENDING.md                   # Extension guide
├── FAQ.md                         # Common questions
├── CHANGELOG.md                   # Version history
└── STRUCTURE.md                   # This file
```

## Key Design Patterns

### Microservices Patterns
- API Gateway
- Service Discovery (configured URLs)
- Event-Driven Architecture
- Database per Service
- Saga Pattern (for distributed transactions)

### Distributed Systems Patterns
- Leader Election
- Distributed Locking
- Circuit Breaker (ready for Resilience4j)
- Retry with Exponential Backoff
- Dead Letter Queue

### Spring Boot Patterns
- Repository Pattern
- Service Layer
- DTO Pattern
- Builder Pattern (Lombok)
- Dependency Injection

## Technology Stack Summary

| Component | Technology | Version |
|-----------|-----------|---------|
| Language | Java | 17 |
| Framework | Spring Boot | 3.2.0 |
| Build Tool | Maven | 3.8+ |
| Database | PostgreSQL | 15 |
| Cache | Redis | 7 |
| Messaging | Apache Kafka | 7.5.0 |
| ORM | Hibernate/JPA | 6.3 |
| Migration | Flyway | 9.x |
| Security | Spring Security | 6.x |
| JWT | JJWT | 0.12.3 |
| Metrics | Micrometer | 1.x |
| API Docs | SpringDoc OpenAPI | 2.3.0 |
| Testing | JUnit 5 | 5.x |
| Mocking | Mockito | 5.x |
| Containers | Docker | 20+ |
| Orchestration | Docker Compose | 2.x |

## Lines of Code (Approximate)

| Component | Java | YAML | SQL | Total |
|-----------|------|------|-----|-------|
| Common Lib | 200 | 50 | 0 | 250 |
| API Gateway | 400 | 100 | 0 | 500 |
| Auth Service | 600 | 150 | 50 | 800 |
| Job Service | 900 | 200 | 100 | 1200 |
| Scheduler Service | 700 | 150 | 50 | 900 |
| Worker Service | 600 | 100 | 0 | 700 |
| AI Service | 800 | 150 | 50 | 1000 |
| Tests | 500 | 0 | 0 | 500 |
| **Total** | **4700** | **900** | **250** | **5850** |

## File Count

- Java files: ~60
- Configuration files: ~15
- SQL migrations: ~6
- Docker files: ~7
- Documentation files: ~15
- Test files: ~10
- **Total**: ~113 files
