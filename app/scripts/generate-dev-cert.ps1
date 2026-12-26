$ErrorActionPreference = "Stop"

$OutDir = "src/main/resources/keystore"
$OutFile = Join-Path $OutDir "library-dev.p12"
$Password = if ($env:KEYSTORE_PASSWORD) { $env:KEYSTORE_PASSWORD } else { "changeit-local-dev-only" }

if (-not (Test-Path $OutDir)) {
    New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
}

if (Test-Path $OutFile) {
    Write-Host "Keystore already exists at $OutFile. Delete it to regenerate."
    exit 0
}

keytool -genkeypair `
  -alias "library-tls" `
  -keyalg RSA `
  -keysize 2048 `
  -storetype PKCS12 `
  -keystore $OutFile `
  -storepass $Password `
  -keypass $Password `
  -validity 365 `
  -dname "CN=localhost, OU=University Library, O=University, L=Campus, C=US" `
  -ext "SAN=dns:localhost,ip:127.0.0.1"

Write-Host "Generated local dev TLS keystore at $OutFile."
