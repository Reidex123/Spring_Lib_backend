# System Architecture

## Layered Design

```text
Browser (Archival Folio SPA — HTML/CSS/ES6 Modules, strict CSP)
        │  HTTPS/TLSv1.3 + Bearer JWT
        ▼
Spring Security 6 Filter Chain
  • SecurityHeadersFilter (Permissions-Policy, COOP, no-store)
  • JwtAuthenticationFilter (verifies HS256 JWT signature & issuer)
  • Role & Method Authorization (URL matchers + @PreAuthorize)
        │
        ▼
REST Controllers (com.university.library.controller)
  • Bean Validation (@Valid) & @AuthenticationPrincipal SecurityUser
        │
        ▼
Service Layer (com.university.library.service — @Transactional)
  • Enforces business invariants, ownership checks, fine rules, audit logs
  • Maps JPA entities to immutable Java 17 record DTOs (open-in-view=false)
        │
        ▼
Spring Data JPA Repositories → H2 (default/test) | MySQL 8 (mysql profile)
```

## Circulation State Machines

### Loan Lifecycle
`REQUESTED` → *(staff confirms pickup)* → `ACTIVE` → *(past due)* → `OVERDUE` → *(staff processes return)* → `RETURNED`
`REQUESTED` → *(student cancels)* → `CANCELLED`

### Physical Copy Lifecycle
`ON_SHELF` → *(student loan request)* → `RESERVED` → *(staff pickup confirm)* → `ON_LOAN` → *(staff return)* → `ON_SHELF` (or `RESERVED` if a `WAITING` reservation is promoted to `READY_FOR_PICKUP`).

### Reservation Queue
- New reservations are appended at `queuePosition = activeCount + 1` with status `WAITING`.
- Cancelling any active reservation marks it `CANCELLED` (`queuePosition = 0`) and re-indexes remaining `WAITING` / `READY_FOR_PICKUP` rows sequentially starting at `1`.
- Returning a loaned copy promotes the lowest-position `WAITING` reservation to `READY_FOR_PICKUP` with a 4-day expiry window.

### Fine & Borrowing Hold Rule
- Returning a loan where `today > dueDate` automatically creates an `UNPAID` fine calculated at `daysLate * library.daily-overdue-fine` (`$1.50/day`).
- While `unpaidCount > 0`, new loan requests and renewals are blocked with HTTP `409 Conflict` until settled.

## Frontend Module Architecture
- `index.html` — Semantic shell with skip link, landmarks, and `<script type="module" src="/js/app.js">`.
- `css/tokens.css` — Archival Folio palette, typography scale, spacing, motion curves.
- `css/base.css` — Reset, buttons, forms, badges, callouts, tables, modals, toasts, print styles.
- `css/layout.css` — Header, drawer, hero, catalogue grid, detail sheet, dashboards, CSP utility classes.
- `js/state.js` — `sessionStorage` auth state, role helpers, hash route parser.
- `js/api.js` — Centralized `fetch` wrapper attaching Bearer JWT and handling `401` expiry.
- `js/components.js` — `esc()` XSS sanitizer, bespoke cloth-bound SVG cover generator, badges, modal/toast helpers.
- `js/views.js` — Pure HTML template renderers for all 12 screens.
- `js/app.js` — Router, delegated click/submit/change handlers (zero inline JS), modal workflows.
