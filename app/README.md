# University Library System

A complete, security-hardened full-stack **University Library System** built with **Java 17**, **Spring Boot 3.5.13**, **Spring Security 6**, **Spring Data JPA**, **Maven**, **JJWT 0.12.6**, and a responsive, zero-build **Archival Folio** single-page frontend (`src/main/resources/static/`).

## Key Features

- **Public Catalogue & Book Monograph Sheets:** Search by title, author, or ISBN, filter by category, sort by title or availability, inspect cloth-bound monograph detail views, and check copy-level barcodes and shelf locations.
- **Student Circulation Workspace:** Request loans, renew eligible loans, cancel pending pickup requests, track reservation queue positions (`#1`, `#2`, ...), review fines, and settle unpaid balances to unlock borrowing.
- **Staff Operations Desk:** Live KPIs (Pending pickups, Returns due today, Overdue loans, Active loans), confirm pickups, process returns (auto-calculates overdue fines at `$1.50/day` and promotes the next waiting reservation), and log overdue reminders.
- **Administrator Governance:** Full catalogue and physical copy barcode CRUD, account creation, role filtering, account suspension/reactivation (with self-suspension guard), and an immutable security audit log.
- **Defense-in-Depth Security:**
  - PKCS12 HTTPS/TLSv1.3 + TLSv1.2 profile with automatic HTTP `:8080` → HTTPS `:8443` redirect
  - Stateless HS256 JWT authentication (JJWT `0.12.6`) + BCrypt (cost `12`) password hashing
  - Strict role-based access control (`STUDENT`, `STAFF`, `ADMIN`) enforced at both URL filter chain and `@PreAuthorize` method levels
  - Hardened headers: strict `Content-Security-Policy` (zero inline scripts or inline styles), HSTS, `X-Content-Type-Options: nosniff`, `X-Frame-Options`, `Referrer-Policy`, `Permissions-Policy`, `Cross-Origin-Opener-Policy`, and `Cache-Control: no-store` on sensitive APIs
  - Ownership checks (IDOR protection), mass-assignment protection on registration, neutral password-reset anti-enumeration responses, and safe global error handling (no stack traces leaked)

---

## Prerequisites

- **JDK 17 or JDK 21** (`java -version`, `keytool` included with JDK)
- **Maven 3.8+** (or use the included `./mvnw` / `mvnw.cmd` wrapper)

---

## Quick Start

### 1. Run Locally (HTTP on `http://localhost:8080`)
Uses embedded H2 with authentic demo data seeded automatically (`library.seed.enabled=true`):

```bash
# macOS / Linux / WSL
./mvnw spring-boot:run

# Windows PowerShell
.\mvnw.cmd spring-boot:run
```

Open **http://localhost:8080** in your browser.
Optional H2 dev console: **http://localhost:8080/h2-console** (JDBC URL: `jdbc:h2:mem:librarydb`, user: `sa`, blank password).

### 2. Run Locally with HTTPS / TLSv1.3 (`https://localhost:8443`)
Generates a local self-signed PKCS12 certificate (excluded from git via `.gitignore`) and starts Tomcat with HTTP→HTTPS redirection:

```bash
# macOS / Linux / WSL
chmod +x scripts/*.sh mvnw
./scripts/run-https.sh

# Windows PowerShell
.\scripts\run-https.ps1
```

Open **https://localhost:8443** (accept your browser's local self-signed certificate warning) and visit **#/security** to confirm TLS and active security headers.

### 3. Run with MySQL 8 via Docker Compose
```bash
docker compose up --build
```

### 4. Run Automated Tests & Coverage Report
```bash
./mvnw test      # Run all JUnit 5 unit & MockMvc integration tests
./mvnw verify    # Run tests + JaCoCo coverage report (target/site/jacoco/index.html)
```

---

## Seeded Local Dev Accounts

> Seeded **only** when `library.seed.enabled=true` (disabled in `test` and `prod` profiles).

| Name | Email | Password | Role | Status / Notes |
| --- | --- | --- | --- | --- |
| Samira Khan | `samira.khan@university.edu` | `AdminPass!2026` | `ADMIN` | Full access, users & audit logs |
| Elena Martinez | `staff@university.edu` | `StaffPass!2026` | `STAFF` | Pickups, returns, reminders, catalogue |
| Maya Patel | `maya.patel@university.edu` | `StudentPass!2026` | `STUDENT` | `$20.00` unpaid fine (borrowing paused) |
| Daniel Wu | `daniel.wu@university.edu` | `StudentPass!2026` | `STUDENT` | Zero unpaid fines (eligible to borrow) |
| Jordan Lee | `jordan.lee@university.edu` | `StudentPass!2026` | `STUDENT` | Active/pending pickup & reservations |
| Alex Morgan | `alex.morgan@university.edu` | `StudentPass!2026` | `STUDENT` | Active loans & pickup request |
| Priya Nair | `priya.nair@university.edu` | `StudentPass!2026` | `STUDENT` | `SUSPENDED` (demonstrates 403 login block) |

---

## Documentation Index

- **[PRODUCT.md](PRODUCT.md)** — Product goals, audiences, and business rules
- **[DESIGN.md](DESIGN.md)** — Archival Folio design tokens, typography, and accessibility notes
- **[docs/API.md](docs/API.md)** — Endpoint reference, payloads, and `curl` examples
- **[docs/openapi.yaml](docs/openapi.yaml)** — OpenAPI 3.0.3 specification (also served at `/api-docs/openapi.yaml`)
- **[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)** — Layered architecture & circulation state machines
- **[docs/SECURITY.md](docs/SECURITY.md)** — TLS, JWT, RBAC, headers, and production hardening checklist
- **[docs/TESTING.md](docs/TESTING.md)** — Test suite matrix, coverage, and CI workflow guide
