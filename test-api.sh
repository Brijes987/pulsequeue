#!/bin/bash

BASE_URL="http://localhost:8080"

echo "PulseQueue API Test Script"
echo "=========================="
echo ""

# 1. Register a user
echo "1. Registering user..."
REGISTER_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "role": "CLIENT"
  }')

echo "Response: $REGISTER_RESPONSE"
TOKEN=$(echo $REGISTER_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo "Token: $TOKEN"
echo ""

# 2. Login
echo "2. Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }')

echo "Response: $LOGIN_RESPONSE"
TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo ""

# 3. Create immediate job
echo "3. Creating immediate job..."
JOB_RESPONSE=$(curl -s -X POST "$BASE_URL/api/jobs" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: test-job-1" \
  -d '{
    "name": "data-sync-job",
    "type": "IMMEDIATE",
    "payload": {
      "source": "database-1",
      "target": "database-2",
      "tables": ["users", "orders"]
    },
    "retryPolicy": {
      "maxRetries": 3,
      "initialDelaySeconds": 2,
      "backoffMultiplier": 2.0,
      "maxDelaySeconds": 60
    },
    "timeoutSeconds": 300
  }')

echo "Response: $JOB_RESPONSE"
JOB_ID=$(echo $JOB_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "Job ID: $JOB_ID"
echo ""

# 4. Create recurring job
echo "4. Creating recurring job (daily at midnight)..."
RECURRING_JOB=$(curl -s -X POST "$BASE_URL/api/jobs" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "daily-report",
    "type": "RECURRING",
    "cronExpression": "0 0 0 * * ?",
    "payload": {
      "reportType": "sales",
      "format": "pdf"
    },
    "retryPolicy": {
      "maxRetries": 2,
      "initialDelaySeconds": 5,
      "backoffMultiplier": 1.5
    }
  }')

echo "Response: $RECURRING_JOB"
echo ""

# 5. Get job details
echo "5. Getting job details..."
sleep 2
JOB_DETAILS=$(curl -s -X GET "$BASE_URL/api/jobs/$JOB_ID" \
  -H "Authorization: Bearer $TOKEN")

echo "Response: $JOB_DETAILS"
echo ""

# 6. List user jobs
echo "6. Listing all user jobs..."
USER_JOBS=$(curl -s -X GET "$BASE_URL/api/jobs?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN")

echo "Response: $USER_JOBS"
echo ""

# 7. Parse natural language job
echo "7. Parsing natural language job description..."
NLP_RESPONSE=$(curl -s -X POST "$BASE_URL/api/ai/parse-job" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Run payment reconciliation every day at midnight, retry 3 times with timeout of 5 minutes"
  }')

echo "Response: $NLP_RESPONSE"
echo ""

# 8. Get retry recommendation
echo "8. Getting retry recommendation..."
RETRY_REC=$(curl -s -X POST "$BASE_URL/api/ai/retry-recommendation" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "jobName": "data-sync-job"
  }')

echo "Response: $RETRY_REC"
echo ""

# 9. Check health
echo "9. Checking system health..."
HEALTH=$(curl -s -X GET "$BASE_URL/actuator/health")
echo "Response: $HEALTH"
echo ""

echo "Test completed!"
echo "Check job execution in logs: docker-compose logs -f worker-service"
