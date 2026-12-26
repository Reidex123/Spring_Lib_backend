# REST API Reference

Base URL: `https://localhost:8443/api/v1` (or `http://localhost:8080/api/v1` in default HTTP dev profile).
OpenAPI 3.0.3 spec: [`openapi.yaml`](openapi.yaml).

All endpoints return a consistent JSON envelope:

```json
{
  "success": true,
  "message": "OK",
  "data": { },
  "errors": null,
  "timestamp": "2026-12-17T11:30:00Z"
}
```

## Authentication & Authorization
Send the JWT returned by `/api/v1/auth/login` or `/api/v1/auth/register` in the header:

```text
Authorization: Bearer <accessToken>
```

| Method | Path | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/health` | Public | Lightweight uptime check |
| `GET` | `/security/status` | Public | Live TLS/HTTPS, JWT, and header posture |
| `POST` | `/auth/login` | Public | Authenticate email/password and issue JWT |
| `POST` | `/auth/register` | Public | Self-register a `STUDENT` account |
| `POST` | `/auth/forgot-password` | Public | Anti-enumeration reset request |
| `GET` | `/auth/me` | Authenticated | Current user profile |
| `POST` | `/auth/logout` | Authenticated | Record sign-out audit log |
| `GET` | `/books?q=&category=` | Public | Search catalogue by title/author/ISBN & category |
| `GET` | `/books/{id}` | Public | Full monograph detail & physical copies |
| `GET` | `/categories` | Public | Distinct catalogue categories |
| `GET` | `/loans/my` | Authenticated | User's loan history & active requests |
| `POST` | `/loans/request` | Authenticated | Request a copy (`{"bookId": 1}`) |
| `POST` | `/loans/{id}/renew` | Authenticated (owner) | Renew active eligible loan |
| `DELETE` | `/loans/{id}` | Authenticated (owner) | Cancel `REQUESTED` loan pickup |
| `GET` | `/reservations/my` | Authenticated | User's reservation queue items |
| `POST` | `/reservations` | Authenticated | Reserve title (`{"bookId": 2}`) |
| `DELETE` | `/reservations/{id}` | Authenticated (owner) | Cancel & re-index queue |
| `GET` | `/fines/my` | Authenticated | Fines list, balance, `borrowingPaused` flag |
| `POST` | `/fines/{id}/pay` | Authenticated (owner) | Pay single unpaid fine (simulated) |
| `POST` | `/fines/pay-all` | Authenticated | Pay all unpaid fines |
| `GET` | `/staff/dashboard` | `STAFF`, `ADMIN` | KPIs and pickup/overdue/due-today queues |
| `GET` | `/staff/loans?status=` | `STAFF`, `ADMIN` | All loans with optional status filter |
| `POST` | `/staff/loans/{id}/confirm-pickup` | `STAFF`, `ADMIN` | Confirm pickup (`REQUESTED` → `ACTIVE`) |
| `POST` | `/staff/loans/{id}/return` | `STAFF`, `ADMIN` | Process return, auto-fine overdue, promote queue |
| `POST` | `/staff/loans/{id}/remind` | `STAFF`, `ADMIN` | Record reminder for borrower |
| `POST` | `/admin/books` | `STAFF`, `ADMIN` | Create book title |
| `PUT` | `/admin/books/{id}` | `STAFF`, `ADMIN` | Update book title |
| `DELETE` | `/admin/books/{id}` | `ADMIN` | Delete book title |
| `GET` | `/admin/books/{bookId}/copies` | `STAFF`, `ADMIN` | List physical copies |
| `POST` | `/admin/books/{bookId}/copies` | `STAFF`, `ADMIN` | Register barcode copy |
| `PUT` | `/admin/copies/{copyId}` | `STAFF`, `ADMIN` | Update copy status/condition |
| `DELETE` | `/admin/copies/{copyId}` | `ADMIN` | Delete copy not currently on loan |
| `GET` | `/admin/users?role=` | `ADMIN` | Directory of accounts |
| `GET` | `/admin/users/{id}` | `ADMIN` | Single account summary |
| `POST` | `/admin/users` | `ADMIN` | Create user account with explicit role |
| `PATCH` | `/admin/users/{id}/status` | `ADMIN` | Suspend or reactivate account |
| `GET` | `/admin/audit-logs` | `ADMIN` | Latest 100 security & circulation audit events |

## Quick `curl` Verification Examples

```bash
# Public catalogue search
curl -s "http://localhost:8080/api/v1/books?q=Clean" | head

# Authenticate (dev seeded student)
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"daniel.wu@university.edu","password":"StudentPass!2026"}' \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['accessToken'])")

# Inspect profile & headers
curl -i -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/auth/me

# HTTPS verification (self-signed dev certificate)
curl -ik https://localhost:8443/api/v1/security/status
```
