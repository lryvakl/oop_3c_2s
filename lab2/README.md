# Lab 2 — Testing System (Spring stack)

Same domain as `lab1/` (subjects → tests → questions → answer options → attempts), reimplemented on the required stack.

## Stack
- **Spring Boot 3** (Web, Validation)
- **Spring Data JPA + Hibernate** (PostgreSQL)
- **Spring Security + OAuth2 Resource Server** (JWT)
- **Liquibase** (schema + seed data)
- **Auth0 java-jwt** (HS256 token issuance for local auth)
- **Keycloak** (optional OIDC issuer — switch via env var)
- **MapStruct** (DTO mapping), **Lombok**, **JUnit 5 + AssertJ + Mockito**

## Architecture / Patterns
- **MVC**: `@RestController` (Controller), `@Service` (Service), `@Entity` + `@Repository` (Model). React frontend (reuse `lab1/frontend`) is the View.
- **GOF**:
  - *Repository / DAO* — Spring Data `JpaRepository`
  - *Builder* — Lombok `@Builder`
  - *Strategy* — `ScoringStrategy` (single / multi choice)
  - *DI Container* — Spring application context (factory under the hood)
- **Filter chain**: Spring Security `SecurityFilterChain` → CORS → OAuth2 JWT auth converter.

## Tables (Liquibase)
`users, subjects, tests, questions, answer_options, attempts` — see [src/main/resources/db/changelog](backend/src/main/resources/db/changelog).

## Auth modes
Configured by `KEYCLOAK_ISSUER` env var.

1. **Local (default)** — no issuer set:
   - `POST /api/auth/register` and `POST /api/auth/login` issue HS256 JWTs (Auth0 `java-jwt`).
   - Spring Security `NimbusJwtDecoder` validates the same shared secret.
   - Claims: `sub`=userId, `username`, `role` (TEACHER|STUDENT).

2. **Keycloak** — set `KEYCLOAK_ISSUER=http://localhost:8081/realms/testing`:
   - Spring auto-configures `JwtDecoders.fromIssuerLocation` (JWKs).
   - Roles read from `realm_access.roles` claim.
   - Local `/api/auth/*` endpoints still mounted but Keycloak issues the tokens you actually use.

## Run — local (no Docker)

```bash
# Postgres
createdb -U postgres testing_lab2

# Backend
cd backend
mvn spring-boot:run
# Listens on http://localhost:8080
# Liquibase applies schema + seeds (users: teacher/pass, student/pass)
```

Frontend: reuse `../lab1/frontend` (set its API base to `http://localhost:8080`).

## Run — Docker Compose

```bash
docker compose up --build
# Backend:  http://localhost:8080
# Postgres: localhost:5432
# Keycloak: http://localhost:8081 (admin/admin), realm "testing" auto-imported
```

To switch backend to Keycloak auth, uncomment `KEYCLOAK_ISSUER` in [docker-compose.yml](docker-compose.yml) and restart `backend`.

## Endpoints
| Method | Path                       | Role        | Description                              |
|--------|----------------------------|-------------|------------------------------------------|
| POST   | `/api/auth/login`          | public      | `{username,password}` → `{token,role,…}` |
| POST   | `/api/auth/register`       | public      | Self-registration                        |
| GET    | `/api/subjects`            | any         | List subjects                            |
| POST   | `/api/subjects`            | TEACHER     | Create subject                           |
| GET    | `/api/tests`               | any         | List tests (STUDENT sees last scores)    |
| GET    | `/api/tests/{id}`          | any         | Test with questions (correct flags hidden) |
| POST   | `/api/tests`               | TEACHER     | Create test                              |
| GET    | `/api/tests/{id}/attempts` | TEACHER     | All attempts on a test                   |
| POST   | `/api/attempts`            | STUDENT     | Submit attempt → score                   |

## Demo credentials (Liquibase seed)
- `teacher / pass`
- `student / pass`

## Tests

```bash
cd backend
mvn test
```

- `ScoringStrategyTest` — single/multi-choice grading edge cases.
- `AuthServiceTest` — register/login happy + error paths (Mockito).
