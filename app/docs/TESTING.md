# Testing & Verification Guide

## Running the Test Suite

```bash
./mvnw test      # Unit + MockMvc Integration Tests (uses H2 test profile)
./mvnw verify    # Runs tests + generates JaCoCo HTML coverage report
```

Coverage report output: `target/site/jacoco/index.html`.

## Automated Test Matrix (11 Test Classes)

| Layer | Test Class | Coverage |
| --- | --- | --- |
| Context | `LibrarySystemApplicationTests` | Full Spring Boot 3.5 context wiring |
| Security Unit | `JwtServiceTest` | HS256 issue/parse, `base64:` secrets, short-key rejection, expiry, tampered signature, issuer mismatch |
| Service Unit | `BookServiceTest` | Unique ISBN creation, duplicate ISBN `409`, barcode normalization, block deleting `ON_LOAN` copy |
| Service Unit | `LoanServiceTest` | Unpaid-fine pause rule, copy reservation on request, IDOR ownership check, overdue block, eligible renewal |
| Service Unit | `ReservationServiceTest` | Queue numbering, duplicate conflict, cancel + queue re-indexing, IDOR rejection |
| Service Unit | `FineServiceTest` | Pay-all clears pause flag, IDOR cross-user rejection, double-payment conflict |
| Controller Integration | `AuthControllerIntegrationTest` | Self-registration forces `STUDENT` role, `/me` with JWT, bad password `401`, suspended user `403`, neutral forgot-password response |
| Controller Integration | `BookControllerIntegrationTest` | Public search/category filter, copy availability counts, `404` missing book, categories endpoint |
| Controller Integration | `LoanReservationFineIntegrationTest` | End-to-end unpaid-fine block → pay-all → request loan → staff confirm pickup → staff return restores shelf count |
| Controller Integration | `AdminControllerIntegrationTest` | Book & copy CRUD, admin self-suspension block `400`, suspend student `200`, delete book `200` |
| Controller Integration | `SecurityIntegrationTest` | CSP / nosniff / Referrer / Permissions / COOP / `no-store` headers, `401` unauthenticated, `403` RBAC matrix across `STUDENT`, `STAFF`, `ADMIN` |

## GitHub Actions CI
`.github/workflows/ci.yml` executes `mvn -B verify --no-transfer-progress` on both **JDK 17** and **JDK 21** on every push/PR to `main` and `develop`, and uploads the JaCoCo coverage report artifact.

> Note: No Lombok annotation processor is required anywhere in the project, eliminating a frequent cause of Maven CI compilation failures across JDK versions.
