#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="src/main/resources/keystore"
OUT_FILE="${OUT_DIR}/library-dev.p12"
PASSWORD="${KEYSTORE_PASSWORD:-changeit-local-dev-only}"
ALIAS="library-tls"

mkdir -p "$OUT_DIR"

if ! command -v keytool >/dev/null 2>&1; then
  echo "Error: keytool not found. Install JDK 17+ and ensure JAVA_HOME/bin is on PATH." >&2
  exit 1
fi

if [ -f "$OUT_FILE" ]; then
  echo "Keystore already exists at ${OUT_FILE}. Remove it first if you want to regenerate."
  exit 0
fi

keytool -genkeypair \
  -alias "$ALIAS" \
  -keyalg RSA \
  -keysize 2048 \
  -storetype PKCS12 \
  -keystore "$OUT_FILE" \
  -storepass "$PASSWORD" \
  -keypass "$PASSWORD" \
  -validity 365 \
  -dname "CN=localhost, OU=University Library, O=University, L=Campus, C=US" \
  -ext "SAN=dns:localhost,ip:127.0.0.1"

echo "Generated local dev TLS keystore at ${OUT_FILE} (valid 365 days, SAN: localhost, 127.0.0.1)."
echo "Do NOT commit *.p12 files to git (already listed in .gitignore)."
