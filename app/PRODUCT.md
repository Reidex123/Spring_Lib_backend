# Product Brief — University Library System

## Purpose
A full-stack university library circulation and catalogue platform enabling students to discover, reserve, borrow, and renew textbooks and manage fines online; library staff to process pickups, returns, and overdue reminders; and administrators to govern catalogue records, physical copies, role-based access, and security audit logs.

## Audiences & Modes
- **Landing (`#/`) — Persuade:** Introduces students and staff to the catalogue and three-step borrowing model with instant search and clear entry points.
- **Student Workspace (`#/catalogue`, `#/books/{id}`, `#/loans`, `#/reservations`, `#/fines`) — Operate:** Fast scanning, clear shelf availability, queue positions, and unpaid-fine borrowing hold alerts.
- **Staff Desk (`#/staff`) — Operate:** High-density daily KPIs, pickup confirmations, returns processing, and overdue loan follow-up.
- **Admin Governance (`#/admin/books`, `#/admin/users`) — Operate:** Catalogue CRUD, barcode copy tracking, condition states, account suspension/reactivation.
- **Security & Help (`#/security`, `#/help`) — Read:** Live TLS/HTTPS & security header inspection, FAQs, accessibility commitments, and contact details.

## Core Business Rules
1. Unpaid fines pause new loan requests until the student clears their outstanding balance.
2. Loan period defaults to 14 days; pickups must be collected within 4 days of request.
3. Returned items automatically calculate overdue fines (`$1.50/day` past due date) and promote the next waiting reservation to `READY_FOR_PICKUP`.
4. Only `STAFF` and `ADMIN` can confirm pickups, process returns, and modify catalogue records. Only `ADMIN` can delete titles, manage accounts/roles, and view security audit logs.
