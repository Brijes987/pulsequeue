# PulseQueue - Interview Discussion Guide

## Key Topics to Discuss

### 1. Microservices Communication
**Question**: "How do services communicate in your system?"

**Answer**:
- Synchronous: REST APIs via API Gateway (auth, job CRUD)
- Asynchronous: Kafka events for job processing
- Gateway uses HTTP proxy pattern to route requests
- Services are loosely coupled through events

**Deep Dive**:
- Why Kafka over RabbitMQ? (Durability, replay, partitioning)
- How do you handle service discovery? (Configured URLs, could use Consul/Eureka)
- What about circuit breakers? (RestTemplate with Resilience4j would be next step)

### 2. Distributed Locking
**Question**: "How do you ensure exactly-once job execution?"

**Answer**:
- Redis distributed locks with TTL
- Lock key: `job:lock:{jobId}`
- Worker acquires lock before execution
- Lock auto-expires if worker crashes
- ThreadLocal token prevents accidental release

**Deep Dive**:
- What if Redis fails? (Fail-open, accept duplicate risk temporarily)
- Clock skew issues? (Use Redis time, not local time)
- Lock contention? (Exponential backoff, increase timeout)

### 3. Retry Strategies
**Question**: "Explain your retry mechanism"

**Answer**:
- Configurable per job: maxRetries, initialDelay, backoffMultiplier
- Exponential backoff: delay = initialDelay * (multiplier ^ attemptNumber)
- Capped at maxDelay to prevent infinite delays
- Dead-letter queue after exhausting retries
- AI service analyzes patterns to optimize retry config

**Deep Dive**:
- Why exponential backoff? (Reduces load on failing dependencies)
- How do you handle transient vs permanent failures? (AI classification)
- Retry storms? (Jitter, max delay cap)

### 4. Kafka Partitioning
**Question**: "How do you partition jobs in Kafka?"

**Answer**:
- Partition by job ID hash (Kafka default)
- Ensures same job always goes to same partition
- Maintains ordering for job events
- Consumer group with multiple workers for parallelism
- Each partition processed by one consumer at a time

**Deep Dive**:
- How many partitions? (Start with 3-6, scale based on throughput)
- Rebalancing impact? (Brief pause, jobs redelivered)
- Hot partitions? (Use better partition key, e.g., userId + jobId)

### 5. Hibernate Performance
**Question**: "What Hibernate optimizations did you implement?"

**Answer**:
- Batch inserts (batch_size=20)
- Lazy loading for relationships
- Optimistic locking (@Version) to reduce DB locks
- Indexes on frequently queried columns
- JSONB for flexible payload storage
- Connection pooling with HikariCP

**Deep Dive**:
- N+1 query problem? (Use JOIN FETCH, EntityGraph)
- When to use pessimistic locking? (High contention scenarios)
- Caching strategy? (Second-level cache with Redis for read-heavy data)

### 6. AI Integration
**Question**: "How does AI enhance your job scheduler?"

**Answer**:
Three features:
1. **Failure Analysis**: Classifies errors (transient, permanent, config, resource, timeout)
2. **Retry Optimization**: Analyzes historical data to recommend retry config
3. **NLP Job Parsing**: Converts "run daily at midnight, retry 3 times" to config

**Deep Dive**:
- Why not use OpenAI API? (Latency, cost, reliability - rule-based is sufficient)
- How accurate is classification? (60-95% confidence based on pattern matches)
- Could you add LLM? (Yes, for complex stack trace analysis)

### 7. Scalability
**Question**: "How would you scale this to 1M jobs/day?"

**Answer**:
- Horizontal scaling: Add more workers (stateless)
- Kafka partitions: Increase to 20-30 for parallelism
- Database: Read replicas for queries, write to primary
- Redis: Redis Cluster for distributed caching
- Job Service: Multiple instances behind load balancer
- Batch processing: Group similar jobs

**Bottlenecks**:
- Scheduler: Single leader (could shard by time range)
- Database writes: Batch inserts, async writes
- Kafka: Add brokers, increase replication

### 8. Failure Recovery
**Question**: "What happens if a worker crashes mid-execution?"

**Answer**:
1. Kafka consumer group detects failure (heartbeat timeout)
2. Partition rebalanced to another worker
3. Job redelivered after visibility timeout
4. Distributed lock expired automatically
5. New worker acquires lock and processes job
6. Idempotency ensures no duplicate side effects

**Edge Cases**:
- Zombie worker: Lock TTL prevents indefinite blocking
- Network partition: Kafka handles with replication
- Partial completion: Job should be idempotent or use saga pattern

### 9. Monitoring
**Question**: "How do you monitor system health?"

**Answer**:
- Prometheus metrics: Request rate, latency, error rate
- Kafka consumer lag: Indicates worker capacity
- Database connection pool: Detects resource exhaustion
- Job execution metrics: Success rate, duration
- Health endpoints: Liveness and readiness probes

**Alerts**:
- Consumer lag > 1000 messages
- Error rate > 5%
- Database connection pool > 80%
- Dead-letter queue growth

### 10. Trade-offs
**Question**: "What are the main trade-offs in your design?"

**Answer**:
1. **Eventual Consistency**: Job status updates lag slightly (acceptable for async jobs)
2. **Kafka Overhead**: Adds latency vs in-memory queues (gains durability)
3. **Single Scheduler**: Not horizontally scalable (acceptable for most workloads)
4. **Redis Dependency**: Critical for locks (mitigated with Sentinel)
5. **Microservices Complexity**: More moving parts (gains independent scaling)

## Code Walkthrough Suggestions

1. **Start with**: Job creation flow (API → Job Service → Kafka → Worker)
2. **Show**: Distributed lock implementation in Worker Service
3. **Explain**: Leader election in Scheduler Service
4. **Demonstrate**: Retry logic with exponential backoff
5. **Discuss**: AI failure classification algorithm

## Questions to Ask Interviewer

1. What's the expected job throughput?
2. What types of jobs would this system handle?
3. Are there compliance requirements (data retention, audit logs)?
4. What's the acceptable job execution latency?
5. How critical is exactly-once execution vs at-least-once?
