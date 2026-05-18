# Lab 1 — Testing System

Stack: **Java Servlets + Filters + JDBC + PostgreSQL + JWT (Auth0 java-jwt) + Lombok + MapStruct + log4j2 + Maven + Tomcat** (backend), **React + Vite** (frontend).

## Architecture / Patterns
- **MVC**: Servlets — Controller, Service + DAO — Model, React — View.
- **GOF**:
  - *Singleton* — `ConnectionPool` (HikariCP)
  - *DAO* — `UserDao`, `SubjectDao`, `TestDao`, `AttemptDao`
  - *Builder* — Lombok `@Builder` for DTOs and entities
  - *Factory* — `DaoFactory`
  - *Strategy* — `ScoringStrategy` (single-choice / multi-choice)
- **Filter chain**: `CorsFilter` → `JwtAuthFilter`.

## Database (6 tables)
`users, subjects, tests, questions, answer_options, attempts` — see `db/schema.sql`.

## Roles
- `TEACHER` — creates `Subject`, `Test`, `Question`, `AnswerOption`.
- `STUDENT` — browses available tests and takes them.

## Run — local (no Docker)
```bash
# 1. PostgreSQL
createdb -U postgres testing
psql -U postgres -d testing -f db/schema.sql

# 2. Backend
cd backend
mvn clean package cargo:run -DskipTests
# Deploys backend/target/testing.war to embedded Tomcat 10 on http://localhost:8080

# 3. Frontend
cd frontend
npm install
npm run dev
# Vite dev server on http://localhost:5173 (proxies /api → 8080)
```

## Run — Docker Compose (one command)
```bash
docker compose up --build
# Frontend: http://localhost:5173
# Backend:  http://localhost:8080
# Postgres: localhost:5432 (auto-initialised with db/schema.sql)
```

## Deploy — AWS ECS via Pulumi
See [`infra/README.md`](infra/README.md). TL;DR:
```bash
cd infra
npm install
pulumi stack init dev
pulumi config set --secret dbPassword <strong-password>
pulumi config set --secret jwtSecret  <random-string>
pulumi up
```
Provisions VPC, ECR (with images built & pushed), RDS PostgreSQL, ECS Fargate cluster with backend + frontend services, ALB. Outputs the public URL.

## Endpoints
- `POST /api/auth/login` — `{ username, password }` → `{ token, role, username }`
- `GET  /api/subjects` — list subjects
- `POST /api/subjects` — create (TEACHER)
- `GET  /api/tests` — list tests
- `POST /api/tests` — create (TEACHER)
- `GET  /api/tests/{id}` — test with questions for taking (correct flags hidden)
- `POST /api/attempts` — submit attempt: `{ testId, answers: [{ questionId, optionIds: [] }] }`

## Demo credentials
- `teacher / pass`
- `student / pass`

You can also register new accounts via the **Sign up** link on the login page.

## Unit tests
JUnit 5 + AssertJ + Mockito. 22 tests covering business logic and mappers.

```bash
cd backend
mvn test
```

Covered:
- `ScoringStrategyTest` — Strategy pattern: single/multi-choice grading edge cases (correct/partial/empty/extra picks).
- `TestMapperTest` — MapStruct round-trip for `Subject` and `Test` summaries.
- `AuthServiceTest` — login (valid/invalid/unknown), registration (success, duplicate, invalid role, weak password). Uses `Mockito.mockStatic` on `DaoFactory`.
- `TestServiceTest` — `grade()` full/partial/zero score paths with mocked DAOs.

## Deploy (CI/CD & IaC)
- GitHub Actions → `docker build` → push to **AWS ECR** → **Pulumi** provisions **AWS ECS Fargate** (Tomcat container + RDS PostgreSQL).
