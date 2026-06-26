#!/bin/bash

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$(dirname "$SCRIPT_DIR")")"

echo "🔨 Building and testing project..."
cd "$PROJECT_DIR"

# Build and test
./mvnw clean package -DskipTests
./mvnw test

echo ""
echo "🚀 Starting application in background..."
./mvnw spring-boot:run &
APP_PID=$!

# Wait for app to start
echo "⏳ Waiting for app to be ready..."
MAX_RETRIES=30
RETRY_COUNT=0

while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
  if curl -s http://localhost:8080/api/hello > /dev/null 2>&1; then
    echo "✅ App is running!"
    break
  fi
  RETRY_COUNT=$((RETRY_COUNT + 1))
  echo "   Attempt $RETRY_COUNT/$MAX_RETRIES..."
  sleep 1
done

if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
  echo "❌ App failed to start within 30 seconds"
  kill $APP_PID 2>/dev/null || true
  exit 1
fi

echo ""
echo "🏥 Checking health API..."
HEALTH_RESPONSE=$(curl -s http://localhost:8080/api/hello)
echo "Response: $HEALTH_RESPONSE"

echo ""
echo "✨ Development environment is ready!"
echo "   App running at: http://localhost:8080"
echo "   Swagger UI: http://localhost:8080/swagger-ui/index.html"
echo "   App PID: $APP_PID"
echo ""
echo "Press Ctrl+C to stop the application"

wait $APP_PID