# Security Architecture & Hardening Guide

## Controls Implemented

| Control | Implementation |
| --- | --- |
| **Transport Encryption (HTTPS/TLS)** | `application-https.properties` binds Tomcat on `:8443` with `PKCS12` keystore, `TLSv1.3,TLSv1.2`, and `HttpsRedirectConfig` redirects HTTP `:8080` → HTTPS `:8443`. |
| **HSTS** | Enabled via Spring Security (`maxAge=31536000; includeSubDomains`). |
| **Strict Content-Security-Policy** | `default-src 'self'; script-src 'self'; style-src 'self' https://fonts.googleapis.com; font-src 'self' https://fonts.gstatic.com; img-src 'self' data:; connect-src 'self'; object-src 'none'; base-uri 'self'; frame-ancestors 'self'`. Zero inline `<script>`, zero inline `onclick`, zero inline `style=""` attributes. |
| **Additional Browser Headers** | `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy: camera=(), microphone=(), geolocation=(), payment=()`, `Cross-Origin-Opener-Policy: same-origin`, `X-Permitted-Cross-Domain-Policies: none`, `X-Frame-Options` (`DENY` in prod, `SAMEORIGIN` only when H2 dev console is enabled). |
| **Cache Control** | `Cache-Control: no-store, no-cache, must-revalidate, private` and `Pragma: no-cache` on sensitive API paths (`/auth`, `/loans`, `/reservations`, `/fines`, `/staff`, `/admin`). |
| **Password Hashing** | `BCryptPasswordEncoder(12)` — never stored or logged in plaintext. |
| **Stateless JWT (JJWT 0.12.6)** | `HS256` signed with ≥256-bit key (`base64:` supported), validates signature, `exp`, and `iss`. Rejects weak `<32`-byte secrets at startup. |
| **Stateless CSRF Rationale** | CSRF protection is disabled only because auth uses explicit `Authorization: Bearer` headers (not ambient session cookies). If migrating tokens into cookies for browser XSS isolation, enable Spring CSRF with `CookieCsrfTokenRepository` and set `HttpOnly; Secure; SameSite=Strict`. |
| **CORS** | Explicit allow-listed origins (`cors.allowed-origins`) — never wildcard `*` with credentials. |
| **Authorization (RBAC + IDOR)** | Dual enforcement: URL rules in `SecurityConfig` and `@PreAuthorize` on controllers, plus owner ID checks in `LoanService`, `ReservationService`, and `FineService`. |
| **Mass-Assignment Prevention** | Public registration DTO excludes `role`/`status`; `AuthService.register` forces `Role.STUDENT` and `AccountStatus.ACTIVE`. |
| **Anti-Enumeration** | `/api/v1/auth/forgot-password` always returns the exact same `200 OK` message. |
| **Error Hygiene** | `server.error.include-stacktrace=never`, `include-exception=false`, `GlobalExceptionHandler` logs unexpected exceptions server-side and returns generic messages. |
| **Audit Trail** | `AuditService` records logins, failed logins, registrations, logouts, loans, pickups, returns, fine payments, book/copy changes, and account suspensions. |

## Production Deployment Checklist
1. Activate `SPRING_PROFILES_ACTIVE=prod` (disables H2 console, disables demo seeding, requires env secrets with zero fallback).
2. Generate a strong secret (`openssl rand -base64 48`) and supply `JWT_SECRET=base64:<output>`.
3. Provide CA-issued TLS certificate (via reverse proxy such as Nginx/Caddy/ALB or Tomcat `server.ssl.*`). Never commit `.p12`, `.jks`, `.pem`, `.key`, or `.env` files.
4. Configure PostgreSQL/MySQL with TLS, migrations (Flyway/Liquibase), and `spring.jpa.hibernate.ddl-auto=validate`.
5. Add API rate limiting at the reverse proxy or gateway (especially on `/api/v1/auth/login` and `/api/v1/auth/register`).
6. Consider migrating JWT storage from `sessionStorage` to `HttpOnly; Secure; SameSite=Strict` cookies for production browser deployments.
