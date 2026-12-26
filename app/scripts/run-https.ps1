$ErrorActionPreference = "Stop"

& ./scripts/generate-dev-cert.ps1
$env:SPRING_PROFILES_ACTIVE = "https"
if (-not $env:KEYSTORE_PASSWORD) { $env:KEYSTORE_PASSWORD = "changeit-local-dev-only" }
Write-Host "Starting University Library System on https://localhost:8443 (HTTP 8080 redirects to HTTPS)..."
& ./mvnw.cmd spring-boot:run
