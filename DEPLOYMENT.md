# Deployment Guide

## ⚠️ Pre-Deployment Checklist

Before deploying PulseQueue to any environment, complete this checklist:

### Security
- [ ] Changed all default passwords and secrets
- [ ] Generated strong JWT secret (32+ characters)
- [ ] Configured TLS/SSL certificates
- [ ] Enabled Redis authentication
- [ ] Enabled Kafka SASL/SSL
- [ ] Configured PostgreSQL SSL connections
- [ ] Reviewed and applied [SECURITY.md](SECURITY.md) recommendations

### Configuration
- [ ] Set appropriate environment variables
- [ ] Configured connection pools
- [ ] Set resource limits (CPU, memory)
- [ ] Configured logging levels
- [ ] Disabled Swagger UI (or added authentication)
- [ ] Configured CORS policies
- [ ] Set up health check endpoints

### Infrastructure
- [ ] Provisioned managed database (RDS)
- [ ] Provisioned managed cache (ElastiCache)
- [ ] Provisioned managed messaging (MSK/Kafka)
- [ ] Configured VPC and security groups
- [ ] Set up load balancers
- [ ] Configured auto-scaling policies
- [ ] Set up monitoring and alerting

### Data
- [ ] Planned backup strategy
- [ ] Configured automated backups
- [ ] Tested restore procedures
- [ ] Planned data retention policies
- [ ] Configured database replication

## Local Development

```bash
# 1. Copy environment template
cp .env.example .env

# 2. Update .env with your values
# Edit .env file

# 3. Build and start
./build-all.sh
docker-compose up -d

# 4. Verify health
./startup-check.sh
```

## Staging/Production Deployment

### Option 1: Docker Compose (Small Scale)

```bash
# 1. Set environment variables
export JWT_SECRET=$(openssl rand -base64 32)
export POSTGRES_PASSWORD=$(openssl rand -base64 24)
export REDIS_PASSWORD=$(openssl rand -base64 24)

# 2. Use production compose file
docker-compose -f docker-compose.prod.yml up -d

# 3. Verify deployment
./startup-check.sh
```

### Option 2: Kubernetes (Recommended for Production)

#### Prerequisites
- Kubernetes cluster (EKS, GKE, AKS)
- kubectl configured
- Helm 3.x installed

#### Deploy Infrastructure

```bash
# Create namespace
kubectl create namespace pulsequeue

# Create secrets
kubectl create secret generic pulsequeue-secrets \
  --from-literal=jwt-secret=$(openssl rand -base64 32) \
  --from-literal=db-password=$(openssl rand -base64 24) \
  --from-literal=redis-password=$(openssl rand -base64 24) \
  -n pulsequeue

# Deploy PostgreSQL (or use managed RDS)
helm install postgres bitnami/postgresql \
  --set auth.existingSecret=pulsequeue-secrets \
  --set auth.secretKeys.adminPasswordKey=db-password \
  -n pulsequeue

# Deploy Redis (or use managed ElastiCache)
helm install redis bitnami/redis \
  --set auth.existingSecret=pulsequeue-secrets \
  --set auth.existingSecretPasswordKey=redis-password \
  -n pulsequeue

# Deploy Kafka (or use managed MSK)
helm install kafka bitnami/kafka \
  -n pulsequeue
```

#### Deploy Services

```bash
# Build and push images
docker build -t your-registry/auth-service:latest ./auth-service
docker push your-registry/auth-service:latest

# Apply Kubernetes manifests
kubectl apply -f k8s/ -n pulsequeue

# Verify deployment
kubectl get pods -n pulsequeue
kubectl get services -n pulsequeue
```

### Option 3: AWS ECS/Fargate

```bash
# 1. Create ECR repositories
aws ecr create-repository --repository-name pulsequeue/auth-service
aws ecr create-repository --repository-name pulsequeue/job-service
# ... repeat for all services

# 2. Build and push images
$(aws ecr get-login --no-include-email)
docker build -t pulsequeue/auth-service:latest ./auth-service
docker tag pulsequeue/auth-service:latest ${ECR_URL}/pulsequeue/auth-service:latest
docker push ${ECR_URL}/pulsequeue/auth-service:latest

# 3. Create ECS cluster
aws ecs create-cluster --cluster-name pulsequeue-cluster

# 4. Create task definitions and services
aws ecs register-task-definition --cli-input-json file://ecs/auth-service-task.json
aws ecs create-service --cluster pulsequeue-cluster --service-name auth-service \
  --task-definition auth-service --desired-count 2
```

## Environment Variables

### Required for All Environments

```bash
# JWT Configuration
JWT_SECRET=<generate-with-openssl-rand-base64-32>
JWT_EXPIRATION=86400000

# Database
POSTGRES_DB=pulsequeue
POSTGRES_USER=pulsequeue
POSTGRES_PASSWORD=<strong-password>

# Redis
REDIS_HOST=<redis-host>
REDIS_PORT=6379
REDIS_PASSWORD=<strong-password>

# Kafka
KAFKA_BOOTSTRAP_SERVERS=<kafka-brokers>
```

### Optional

```bash
# OpenAI (for enhanced AI features)
OPENAI_API_KEY=<your-api-key>

# Worker Configuration
WORKER_CONCURRENCY=10

# Logging
LOG_LEVEL=INFO
```

## Database Migrations

Migrations run automatically on service startup via Flyway.

### Manual Migration

```bash
# Connect to database
psql -h <db-host> -U pulsequeue -d pulsequeue

# Check migration status
SELECT * FROM flyway_schema_history;

# Rollback (if needed)
# Flyway doesn't support automatic rollback
# Manual rollback required
```

## Monitoring Setup

### Prometheus

```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'pulsequeue'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets:
        - 'api-gateway:8080'
        - 'auth-service:8081'
        - 'job-service:8082'
        - 'scheduler-service:8083'
        - 'worker-service:8084'
        - 'ai-service:8085'
```

### Grafana Dashboards

Import dashboards for:
- JVM metrics
- Spring Boot metrics
- Kafka consumer lag
- Database connections
- Redis operations

### Alerting Rules

```yaml
# alerts.yml
groups:
  - name: pulsequeue
    rules:
      - alert: HighErrorRate
        expr: rate(http_server_requests_seconds_count{status=~"5.."}[5m]) > 0.05
        for: 5m
        annotations:
          summary: "High error rate detected"
      
      - alert: HighConsumerLag
        expr: kafka_consumer_lag > 1000
        for: 10m
        annotations:
          summary: "Kafka consumer lag is high"
```

## Backup and Recovery

### Database Backup

```bash
# Automated backup (cron job)
0 2 * * * pg_dump -h <db-host> -U pulsequeue pulsequeue | gzip > /backups/pulsequeue-$(date +\%Y\%m\%d).sql.gz

# Restore
gunzip < backup.sql.gz | psql -h <db-host> -U pulsequeue pulsequeue
```

### Redis Backup

```bash
# Enable RDB snapshots
redis-cli CONFIG SET save "900 1 300 10 60 10000"

# Manual backup
redis-cli BGSAVE
```

## Scaling Guidelines

### Horizontal Scaling

```bash
# Scale workers
kubectl scale deployment worker-service --replicas=5 -n pulsequeue

# Scale job service
kubectl scale deployment job-service --replicas=3 -n pulsequeue
```

### Vertical Scaling

```yaml
# Update resource limits
resources:
  limits:
    cpu: "2"
    memory: "2Gi"
  requests:
    cpu: "1"
    memory: "1Gi"
```

### Auto-scaling

```yaml
# HPA for worker service
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: worker-service-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: worker-service
  minReplicas: 2
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
```

## Troubleshooting

### Service Won't Start

```bash
# Check logs
kubectl logs -f deployment/job-service -n pulsequeue

# Check events
kubectl get events -n pulsequeue --sort-by='.lastTimestamp'

# Check resource usage
kubectl top pods -n pulsequeue
```

### Database Connection Issues

```bash
# Test connection
psql -h <db-host> -U pulsequeue -d pulsequeue

# Check connection pool
curl http://job-service:8082/actuator/metrics/hikari.connections.active
```

### Kafka Issues

```bash
# Check consumer lag
kafka-consumer-groups --bootstrap-server <kafka> --describe --group worker-service

# List topics
kafka-topics --bootstrap-server <kafka> --list
```

## Rollback Procedures

### Docker Compose

```bash
# Stop current version
docker-compose down

# Deploy previous version
docker-compose up -d
```

### Kubernetes

```bash
# Rollback deployment
kubectl rollout undo deployment/job-service -n pulsequeue

# Check rollout status
kubectl rollout status deployment/job-service -n pulsequeue
```

## Health Checks

### Liveness Probe

```yaml
livenessProbe:
  httpGet:
    path: /actuator/health/liveness
    port: 8080
  initialDelaySeconds: 60
  periodSeconds: 10
```

### Readiness Probe

```yaml
readinessProbe:
  httpGet:
    path: /actuator/health/readiness
    port: 8080
  initialDelaySeconds: 30
  periodSeconds: 5
```

## Performance Tuning

### JVM Options

```bash
JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"
```

### Database Connection Pool

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### Kafka Consumer

```yaml
spring:
  kafka:
    consumer:
      max-poll-records: 100
      fetch-min-size: 1024
      fetch-max-wait: 500
```

## Cost Optimization

1. **Use Spot Instances** for worker services
2. **Right-size resources** based on actual usage
3. **Enable auto-scaling** to scale down during low traffic
4. **Use reserved instances** for predictable workloads
5. **Implement caching** to reduce database load
6. **Optimize Kafka retention** policies

## Support

For deployment issues:
1. Check logs: `kubectl logs` or `docker-compose logs`
2. Review [TROUBLESHOOTING.md](TESTING.md#troubleshooting)
3. Check [FAQ.md](FAQ.md)
4. Open an issue on GitHub
