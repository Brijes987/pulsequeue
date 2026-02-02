#!/bin/bash

echo "Building PulseQueue - Distributed Job Scheduling Platform"
echo "=========================================================="
echo ""

# Check for required tools
command -v mvn >/dev/null 2>&1 || { echo "Error: Maven is required but not installed. Aborting." >&2; exit 1; }
command -v java >/dev/null 2>&1 || { echo "Error: Java is required but not installed. Aborting." >&2; exit 1; }

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Error: Java 17 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

# Security check
if [ -f .env ]; then
    if grep -q "CHANGE_ME" .env; then
        echo "⚠️  WARNING: Default secrets detected in .env file!"
        echo "   Please update JWT_SECRET and POSTGRES_PASSWORD before deploying."
        echo ""
    fi
fi

# Build common library first
echo "Building common-lib..."
cd common-lib
mvn clean install -DskipTests
if [ $? -ne 0 ]; then
    echo "Error: Failed to build common-lib"
    exit 1
fi
cd ..

# Build all services
services=("auth-service" "job-service" "scheduler-service" "worker-service" "ai-intelligence-service" "api-gateway")

for service in "${services[@]}"
do
    echo "Building $service..."
    cd $service
    mvn clean package -DskipTests
    if [ $? -ne 0 ]; then
        echo "Error: Failed to build $service"
        exit 1
    fi
    cd ..
done

echo ""
echo "✓ Build completed successfully!"
echo ""
echo "Next steps:"
echo "  1. Review .env file and update secrets if needed"
echo "  2. Run: docker-compose up -d"
echo "  3. Run: ./startup-check.sh"
echo ""
