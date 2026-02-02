# PulseQueue Architecture

## System Design Decisions

### 1. Microservices Architecture
**Decision**: Split functionality into 6 independent services
**Rationale**: 
- Each service has a single responsibility
- Independent scaling based on load
- Technology flexibility per service
- Fault isolation

**Trade-offs**:
- Increased operational complexity
- Network latency between services
- Distributed transaction challenges

### 2. Event-Driven Communication (Kafka)
**Decision**: Use Kafka for async job processing
**Rationale**:
- Decouples producers from consumers
- Durable message storage
- Replay capability for failures
- Natural partitioning for scalability

**Trade-offs**:
- Added infrastructure complexity
- Eventual consistency model
- Requires careful offset management

### 3. Distributed Locking (Redis)
**Decision**: Redis-based distributed locks for exactly-once execution
**Rationale**:
- Fast in-memory operations
- TTL support for automatic lock release
- Widely adopted pattern

**Trade-offs**:
- Single point of failure (mitigated with Redis Sentinel)
- Lock contention under high load
- Clock skew issues in distributed systems

### 4. Leader Election for Scheduler
**Decision**: Single active scheduler using Redis-based leader election
**Rationale**:
- Prevents duplicate job scheduling
- Simple implementation
- Automatic failover

**Trade-offs**:
- Scheduler is not horizontally scalable
- Brief scheduling gap during leader transition

### 5. PostgreSQL for Persistence
**Decision**: Relational database for job metadata
**Rationale**:
- ACID guarantees for critical data
- Rich query capabilities
- JSONB support for flexible payloads
- Mature ecosystem

**Trade-offs**:
- Vertical scaling limitations
- Write bottleneck for high-throughput scenarios

## Scaling Strategy

### Horizontal Scaling
- **API Gateway**: Scale based on request rate
- **Worker Service**: Scale based on Kafka consumer lag
- **Job Service**: Scale based on API request rate
- **Auth Service**: Scale based on authentication requests

### Vertical Scaling
- **PostgreSQL**: Increase resources for database
- **Redis**: Increase memory for caching/locking
- **Kafka**: Add brokers and partitions

### Partitioning Strategy
- **Kafka Topics**: Partition by job ID hash
- **Database**: Shard by user ID (future enhancement)
- **Redis**: Use Redis Cluster for horizontal scaling

## Failure Scenarios & Recovery

### 1. Worker Crash During Job Execution
**Scenario**: Worker dies while processing a job
**Detection**: Kafka consumer group rebalance
**Recovery**: 
- Job redelivered to another worker after visibility timeout
- Distributed lock expires automatically
- Retry policy applied

### 2. Kafka Broker Failure
**Scenario**: Kafka broker becomes unavailable
**Detection**: Producer/consumer connection errors
**Recovery**:
- Kafka replication ensures no data loss
- Producers retry with exponential backoff
- Consumers reconnect to available brokers

### 3. Database Connection Pool Exhaustion
**Scenario**: All DB connections in use
**Detection**: Connection timeout exceptions
**Recovery**:
- Circuit breaker opens, returns 503
- Connection pool auto-recovers as queries complete
- Horizontal scaling adds more connection capacity

### 4. Redis Failure
**Scenario**: Redis becomes unavailable
**Detection**: Connection timeout
**Recovery**:
- Rate limiting degrades to local (per-instance)
- Distributed locks fail-open (allow execution)
- Leader election triggers re-election
- Redis Sentinel promotes replica

### 5. Scheduler Leader Failure
**Scenario**: Scheduler leader crashes
**Detection**: Leader heartbeat timeout (10s)
**Recovery**:
- Another scheduler instance acquires leadership
- Scheduled jobs resume within 5-10 seconds
- No jobs lost (persisted in database)

### 6. Cascading Failures
**Scenario**: One service failure impacts others
**Prevention**:
- Circuit breakers on all service calls
- Timeouts on all external requests
- Bulkhead pattern for thread pools
- Graceful degradation

## Performance Optimizations

### Database
- Indexes on frequently queried columns
- Connection pooling (HikariCP)
- Batch inserts for job executions
- Optimistic locking to reduce contention

### Kafka
- Batch processing in consumers
- Compression enabled
- Appropriate partition count
- Consumer concurrency tuning

### Redis
- Pipeline commands where possible
- Appropriate TTLs to prevent memory bloat
- Connection pooling

### Application
- Async processing with thread pools
- Non-blocking I/O where possible
- Caching of frequently accessed data
- Lazy loading of relationships

## Security Considerations

### Authentication & Authorization
- JWT tokens with expiration
- Role-based access control
- Token validation at gateway

### Data Protection
- Passwords hashed with BCrypt
- Secrets externalized via environment variables
- No sensitive data in logs

### Network Security
- Service-to-service communication over private network
- API Gateway as single entry point
- Rate limiting to prevent abuse

## Monitoring & Observability

### Metrics (Prometheus)
- Request rate, latency, error rate per service
- Job execution duration and success rate
- Kafka consumer lag
- Database connection pool utilization
- Redis memory usage

### Logging
- Structured JSON logging
- Correlation IDs for request tracing
- Log levels configurable per service

### Health Checks
- Liveness probes for container orchestration
- Readiness probes for load balancer integration
- Dependency health checks (DB, Redis, Kafka)

## AI Integration Boundaries

### Failure Analysis
- **Input**: Error messages, stack traces
- **Processing**: Pattern matching + classification
- **Output**: Failure category, confidence, remediation
- **Async**: Runs after job failure, doesn't block execution

### Retry Optimization
- **Input**: Historical retry metrics
- **Processing**: Statistical analysis of success patterns
- **Output**: Recommended retry configuration
- **On-demand**: Called via API when tuning jobs

### Natural Language Parsing
- **Input**: Plain English job description
- **Processing**: Regex-based extraction + pattern matching
- **Output**: Cron expression, retry policy, timeout
- **Synchronous**: Returns immediately for job creation

**Note**: Current implementation uses rule-based AI (no external LLM calls) for reliability and low latency. Can be enhanced with OpenAI/Gemini API for more sophisticated analysis.
