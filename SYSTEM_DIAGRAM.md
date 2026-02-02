# PulseQueue System Architecture Diagrams

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                           Client Applications                        │
└────────────────────────────────┬────────────────────────────────────┘
                                 │ HTTPS/REST
                                 ▼
┌─────────────────────────────────────────────────────────────────────┐
│                          API Gateway (8080)                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────────┐  │
│  │ JWT Auth     │  │ Rate Limiting│  │ Request Routing          │  │
│  │ Filter       │  │ (Redis)      │  │ (Proxy Pattern)          │  │
│  └──────────────┘  └──────────────┘  └──────────────────────────┘  │
└────────────────────────────────┬────────────────────────────────────┘
                                 │
        ┌────────────────────────┼────────────────────────┐
        │                        │                        │
        ▼                        ▼                        ▼
┌──────────────┐        ┌──────────────┐        ┌──────────────┐
│ Auth Service │        │ Job Service  │        │ AI Service   │
│   (8081)     │        │   (8082)     │        │   (8085)     │
│              │        │              │        │              │
│ • Register   │        │ • Create Job │        │ • Analyze    │
│ • Login      │        │ • Get Job    │        │ • Optimize   │
│ • Validate   │        │ • List Jobs  │        │ • Parse NLP  │
└──────┬───────┘        └──────┬───────┘        └──────┬───────┘
       │                       │                       │
       ▼                       ▼                       ▼
┌─────────────────────────────────────────────────────────────┐
│                      PostgreSQL Database                     │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────┐   │
│  │  users   │  │   jobs   │  │ failure_ │  │  retry_  │   │
│  │          │  │          │  │ analyses │  │ metrics  │   │
│  └──────────┘  └──────────┘  └──────────┘  └──────────┘   │
└─────────────────────────────────────────────────────────────┘

                    ┌──────────────────────┐
                    │   Job Service (8082) │
                    │   Publishes Events   │
                    └──────────┬───────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                      Apache Kafka                            │
│  ┌──────────────────────┐    ┌──────────────────────┐      │
│  │   job-events         │    │   job-results        │      │
│  │   (6 partitions)     │    │   (6 partitions)     │      │
│  └──────────────────────┘    └──────────────────────┘      │
└────────┬──────────────────────────────┬─────────────────────┘
         │                              │
         ▼                              ▼
┌──────────────────┐          ┌──────────────────┐
│ Scheduler Service│          │  Worker Service  │
│     (8083)       │          │     (8084)       │
│                  │          │                  │
│ • Leader Election│          │ • Execute Jobs   │
│ • Cron Jobs      │          │ • Retry Logic    │
│ • Delayed Jobs   │          │ • Distributed    │
│                  │          │   Locks          │
└────────┬─────────┘          └────────┬─────────┘
         │                              │
         ▼                              ▼
┌─────────────────────────────────────────────────────────────┐
│                          Redis                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │ Leader Lock  │  │ Job Locks    │  │ Rate Limits  │     │
│  │ Idempotency  │  │              │  │              │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└─────────────────────────────────────────────────────────────┘
```

## Job Execution Flow

```
1. Client Creates Job
   │
   ├─► API Gateway (JWT Auth + Rate Limit)
   │
   ├─► Job Service
   │   ├─► Check Idempotency (Redis)
   │   ├─► Save to PostgreSQL
   │   └─► Publish to Kafka (job-events)
   │
   ├─► Scheduler Service (if DELAYED/RECURRING)
   │   ├─► Leader Election Check
   │   ├─► Save to scheduled_jobs table
   │   └─► Wait for scheduled time
   │       └─► Publish to Kafka (job-events)
   │
   └─► Worker Service
       ├─► Consume from Kafka
       ├─► Acquire Distributed Lock (Redis)
       ├─► Execute Job Logic
       │   ├─► Success → Publish JOB_COMPLETED
       │   └─► Failure → Check Retry Policy
       │       ├─► Retry Available → Schedule Retry
       │       └─► No Retry → Move to Dead Letter
       │
       └─► Release Lock
           └─► Publish Result to Kafka (job-results)
               │
               ├─► Job Service (Update Status)
               └─► AI Service (Analyze Failure)
```

## Data Flow Diagram

```
┌──────────┐
│  Client  │
└────┬─────┘
     │ POST /api/jobs
     ▼
┌─────────────────┐
│  API Gateway    │
│  - Authenticate │
│  - Rate Limit   │
└────┬────────────┘
     │
     ▼
┌─────────────────┐         ┌──────────────┐
│  Job Service    │────────►│  PostgreSQL  │
│  - Validate     │         │  (Save Job)  │
│  - Idempotency  │◄────────┤              │
└────┬────────────┘         └──────────────┘
     │
     │ Publish Event
     ▼
┌─────────────────┐
│     Kafka       │
│  job-events     │
└────┬────────────┘
     │
     ├──────────────────┬─────────────────┐
     │                  │                 │
     ▼                  ▼                 ▼
┌──────────┐    ┌──────────┐    ┌──────────┐
│Scheduler │    │ Worker 1 │    │ Worker 2 │
│ Service  │    │          │    │          │
└──────────┘    └────┬─────┘    └────┬─────┘
                     │               │
                     │ Acquire Lock  │
                     ▼               ▼
                ┌─────────────────────┐
                │       Redis         │
                │  Distributed Locks  │
                └─────────────────────┘
                     │
                     │ Execute
                     ▼
                ┌─────────────────────┐
                │   Job Execution     │
                │   (Business Logic)  │
                └─────────────────────┘
                     │
                     │ Publish Result
                     ▼
                ┌─────────────────────┐
                │      Kafka          │
                │   job-results       │
                └─────────────────────┘
                     │
                     ├──────────┬──────────┐
                     ▼          ▼          ▼
              ┌──────────┐ ┌──────────┐ ┌──────────┐
              │   Job    │ │   AI     │ │Monitoring│
              │ Service  │ │ Service  │ │ Service  │
              └──────────┘ └──────────┘ └──────────┘
```

## Failure Handling Flow

```
Job Execution Fails
       │
       ▼
┌──────────────────┐
│ Check Retry      │
│ Policy           │
└────┬─────────────┘
     │
     ├─► Retries Available?
     │   │
     │   ├─► YES
     │   │   │
     │   │   ├─► Calculate Delay (Exponential Backoff)
     │   │   │   delay = initialDelay * (multiplier ^ attempt)
     │   │   │
     │   │   ├─► Schedule Retry
     │   │   │   └─► Wait → Re-execute
     │   │   │
     │   │   └─► Publish JOB_RETRY Event
     │   │
     │   └─► NO
     │       │
     │       ├─► Move to Dead Letter Queue
     │       │   └─► Save to dead_letter_jobs table
     │       │
     │       ├─► Publish JOB_DEAD_LETTER Event
     │       │
     │       └─► AI Service Analyzes Failure
     │           ├─► Classify (Transient/Permanent/Config/etc)
     │           ├─► Generate Remediation
     │           └─► Save to failure_analyses table
     │
     └─► Update Job Status in Database
```

## Scaling Architecture

```
                    ┌──────────────┐
                    │ Load Balancer│
                    └──────┬───────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
        ▼                  ▼                  ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ API Gateway 1│  │ API Gateway 2│  │ API Gateway 3│
└──────┬───────┘  └──────┬───────┘  └──────┬───────┘
       │                 │                 │
       └─────────────────┼─────────────────┘
                         │
        ┌────────────────┼────────────────┐
        │                │                │
        ▼                ▼                ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│Job Service 1 │  │Job Service 2 │  │Job Service 3 │
└──────┬───────┘  └──────┬───────┘  └──────┬───────┘
       │                 │                 │
       └─────────────────┼─────────────────┘
                         │
                         ▼
                ┌─────────────────┐
                │  Kafka Cluster  │
                │  (3 Brokers)    │
                │  (6 Partitions) │
                └────────┬────────┘
                         │
        ┌────────────────┼────────────────┬────────────┐
        │                │                │            │
        ▼                ▼                ▼            ▼
┌──────────┐    ┌──────────┐    ┌──────────┐  ┌──────────┐
│Worker 1  │    │Worker 2  │    │Worker 3  │  │Worker N  │
│(Pod 1)   │    │(Pod 2)   │    │(Pod 3)   │  │(Pod N)   │
└──────────┘    └──────────┘    └──────────┘  └──────────┘
     │                │                │            │
     └────────────────┼────────────────┼────────────┘
                      │                │
                      ▼                ▼
              ┌──────────────┐  ┌──────────────┐
              │ Redis Cluster│  │  PostgreSQL  │
              │ (Sentinel)   │  │ (Primary +   │
              │              │  │  Replicas)   │
              └──────────────┘  └──────────────┘
```

## Security Architecture

```
┌──────────────────────────────────────────────────────────┐
│                    Internet/Client                        │
└────────────────────────┬─────────────────────────────────┘
                         │ HTTPS
                         ▼
┌─────────────────────────────────────────────────────────┐
│                    API Gateway                           │
│  ┌────────────────────────────────────────────────┐    │
│  │  1. JWT Authentication Filter                  │    │
│  │     - Validate Bearer Token                    │    │
│  │     - Extract User Claims                      │    │
│  │     - Check Token Expiration                   │    │
│  └────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────┐    │
│  │  2. Rate Limiting Filter                       │    │
│  │     - Check Redis for Request Count            │    │
│  │     - Enforce Limits (100 req/min)             │    │
│  │     - Return 429 if Exceeded                   │    │
│  └────────────────────────────────────────────────┘    │
│  ┌────────────────────────────────────────────────┐    │
│  │  3. Request Routing                            │    │
│  │     - Add X-User-Id Header                     │    │
│  │     - Forward to Backend Service               │    │
│  └────────────────────────────────────────────────┘    │
└────────────────────────┬────────────────────────────────┘
                         │ Internal Network
                         ▼
┌─────────────────────────────────────────────────────────┐
│              Backend Services (Private Network)          │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐             │
│  │   Auth   │  │   Job    │  │   AI     │             │
│  │ Service  │  │ Service  │  │ Service  │             │
│  └──────────┘  └──────────┘  └──────────┘             │
└─────────────────────────────────────────────────────────┘
```

## Monitoring & Observability

```
┌─────────────────────────────────────────────────────────┐
│                    All Services                          │
│  ┌────────────┐  ┌────────────┐  ┌────────────┐       │
│  │ Structured │  │ Prometheus │  │   Health   │       │
│  │   Logging  │  │  Metrics   │  │   Checks   │       │
│  └─────┬──────┘  └─────┬──────┘  └─────┬──────┘       │
└────────┼────────────────┼────────────────┼──────────────┘
         │                │                │
         ▼                ▼                ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ ELK Stack    │  │  Prometheus  │  │   Grafana    │
│ (Logs)       │  │  (Metrics)   │  │ (Dashboards) │
└──────────────┘  └──────────────┘  └──────────────┘
         │                │                │
         └────────────────┼────────────────┘
                          │
                          ▼
                 ┌──────────────────┐
                 │  Alert Manager   │
                 │  - PagerDuty     │
                 │  - Slack         │
                 │  - Email         │
                 └──────────────────┘
```
