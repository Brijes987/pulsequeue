#!/bin/bash

# PulseQueue Startup Health Check Script
# Validates all services are running and healthy

set -e

echo "🔍 PulseQueue Startup Health Check"
echo "===================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to check if service is healthy
check_service() {
    local service_name=$1
    local port=$2
    local max_attempts=30
    local attempt=1
    
    echo -n "Checking $service_name (port $port)... "
    
    while [ $attempt -le $max_attempts ]; do
        if curl -sf "http://localhost:$port/actuator/health" > /dev/null 2>&1; then
            echo -e "${GREEN}✓ Healthy${NC}"
            return 0
        fi
        sleep 2
        attempt=$((attempt + 1))
    done
    
    echo -e "${RED}✗ Failed${NC}"
    return 1
}

# Function to check infrastructure
check_infrastructure() {
    local service=$1
    local port=$2
    
    echo -n "Checking $service (port $port)... "
    
    if nc -z localhost $port 2>/dev/null; then
        echo -e "${GREEN}✓ Running${NC}"
        return 0
    else
        echo -e "${RED}✗ Not running${NC}"
        return 1
    fi
}

echo "📦 Infrastructure Services"
echo "-------------------------"
check_infrastructure "PostgreSQL" 5432 || exit 1
check_infrastructure "Redis" 6379 || exit 1
check_infrastructure "Kafka" 9092 || exit 1
echo ""

echo "🚀 Application Services"
echo "----------------------"
check_service "API Gateway" 8080 || exit 1
check_service "Auth Service" 8081 || exit 1
check_service "Job Service" 8082 || exit 1
check_service "Scheduler Service" 8083 || exit 1
check_service "Worker Service" 8084 || exit 1
check_service "AI Intelligence Service" 8085 || exit 1
echo ""

echo "🔐 Security Check"
echo "----------------"
if grep -q "CHANGE_ME" .env 2>/dev/null; then
    echo -e "${YELLOW}⚠ Warning: Default secrets detected in .env${NC}"
    echo "  Run: openssl rand -base64 32"
    echo "  Then update JWT_SECRET in .env"
else
    echo -e "${GREEN}✓ No default secrets found${NC}"
fi
echo ""

echo "📊 System Status"
echo "---------------"
echo "All services are healthy and ready!"
echo ""
echo "🌐 Access Points:"
echo "  - API Gateway: http://localhost:8080"
echo "  - Swagger UI:  http://localhost:8080/swagger-ui.html"
echo "  - Metrics:     http://localhost:8080/actuator/prometheus"
echo ""
echo "📝 Next Steps:"
echo "  1. Run: ./test-api.sh"
echo "  2. Open Swagger UI in browser"
echo "  3. Check logs: docker-compose logs -f"
echo ""
echo -e "${GREEN}✓ Startup check complete!${NC}"
