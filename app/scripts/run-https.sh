#!/usr/bin/env bash
set -euo pipefail

./scripts/generate-dev-cert.sh
export SPRING_PROFILES_ACTIVE=https
export KEYSTORE_PASSWORD="${KEYSTORE_PASSWORD:-changeit-local-dev-only}"
echo "Starting University Library System on https://localhost:8443 (HTTP 8080 redirects to HTTPS)..."
./mvnw spring-boot:run
