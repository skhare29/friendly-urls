#!/bin/bash

set -e

echo "🔨 Building project..."
./mvnw clean package -DskipTests

echo "✅ Tests passing..."
./mvnw test

echo "🚀 Starting application..."
./mvnw spring-boot:run