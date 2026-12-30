# Flowdesk

A full-stack Kanban project management tool — Spring Boot 4 + React 19 + PostgreSQL.

**🔗 [Try the live demo →](https://flow-desk011.vercel.app)** — no signup required

![Selenium E2E](https://github.com/dihal955/Flow-Desk011/actions/workflows/e2e.yml/badge.svg)
![Playwright E2E](https://github.com/dihal955/Flow-Desk011/actions/workflows/e2e-playwright.yml/badge.svg)

![Flowdesk Kanban board](docs/screenshot-board.png)

## About
Flowdesk is a Jira-style project management tool built as a portfolio project. It has full JWT authentication, two-tier role management (global + per-project), a Kanban board, and a one-click demo login so recruiters can explore the app without creating an account.

## Features

**Authentication & authorization**
- JWT-based stateless auth (HS384-signed, 24h TTL for regular users)
- Global roles: `USER`, `SUPER_ADMIN`
- Per-project roles: `ADMIN`, `MEMBER`, `VIEWER`
- Every mutation guarded by `@PreAuthorize` with a centralized `ProjectSecurity` bean
- Last-super-admin protection (prevents locking yourself out)
- Demo login: creates a fresh ephemeral super-admin account per click, purged after 2 hours

**Collaboration**
- Invite teammates by email
- Role-based access: viewers are read-only, members can edit tasks, project admins manage everything
- Project visibility enforced at every layer — non-members get 403s, not partial data

**Kanban board**
- Three columns: To do / In progress / Completed
- Create, edit, and delete tasks via modal
- Priority badges (High / Medium / Low)
- Task author avatars (deterministic color per user)
- Comments on tasks (backend API ready, UI pending)
- Sprints (backend API ready, UI pending)

**Engineering**
- Flyway migrations (V1–V5) — schema is versioned
- Optimistic locking on tasks (`@Version`)
- Pessimistic lock on the last-admin guard — prevents race conditions
- Demo users excluded from admin counts — no accidental lockout
- Global exception handler returning RFC 7807 `ProblemDetail` responses

## Tech stack

| Backend | Frontend |
|---|---|
| Spring Boot 4.1 | React 19 + TypeScript |
| Spring Security 7 | Vite 8 |
| Spring Data JPA / Hibernate 7 | TanStack Query 5 |
| PostgreSQL 18 | React Router 7 |
| Flyway 12 | Axios (with auth interceptor) |
| JWT (jjwt 0.13) | TailwindCSS 4 |
| BCrypt password hashing | Lucide icons, react-hot-toast |
| Docker | Vercel |

## Architecture

```mermaid
flowchart LR
    subgraph FE["Frontend — Vercel"]
        React["React 19 + Vite"]
        Query["TanStack Query"]
        Router["React Router 7"]
    end

    subgraph BE["Backend — Spring Boot 4 (Render / Docker)"]
        Filter["JwtAuthFilter"]
        Security["ProjectSecurity<br/>@PreAuthorize"]
        Services["Services<br/>last-admin guard<br/>demo isolation"]
    end

    subgraph DB["PostgreSQL 18 — Render"]
        Flyway["Flyway V1–V5"]
    end

    FE -- "HTTPS · JWT Bearer" --> Filter
    Filter --> Security
    Security --> Services
    Services -- "JPA / Hibernate" --> DB
```

**Request lifecycle:**
1. `JwtAuthFilter` reads the `Authorization: Bearer <token>` header and validates the JWT
2. `CustomUserDetailsService` loads the user and attaches `ROLE_*` authorities
3. `@PreAuthorize` expressions delegate to `ProjectSecurity`, which checks project membership and roles
4. Service layer applies business rules (last-admin guard, demo isolation, optimistic locking)

## Security decisions worth noting

- **Demo users are not trusted for admin actions.** Demo login creates a `SUPER_ADMIN` user, but `ProjectSecurity.isSuperAdmin()` requires `!user.isDemo()`. Demo tokens can't promote real users or touch real projects.
- **Last-admin guard uses `countByRoleAndDemoFalse`.** Without excluding demo accounts, a demo user and a real admin would count as "2 admins" — and the real admin could be demoted. The demo purge job would then leave the system with zero admins.
- **Pessimistic lock on the admin demote check.** `findRealAdminsForUpdate` locks the admin rows before counting. Two admins demoting each other simultaneously can't both pass the "at least one admin remains" check.
- **Optimistic locking on tasks.** Concurrent task edits return 409, not last-write-wins.

## Quick start (local)

**Prerequisites:** Java 21+ (built with 25), Node 20+, PostgreSQL 16+

```bash
# 1. Clone
git clone https://github.com/dihal955/Flow-Desk011.git
cd Flow-Desk011

# 2. Start Postgres (or use your local install)
docker run -d --name flowdesk-pg \
  -e POSTGRES_DB=jira_clone \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=admin \
  -p 5432:5432 postgres:18

# 3. Backend
cd backend
./mvnw spring-boot:run
# → http://localhost:8080

# 4. Frontend (new terminal)
cd frontend
npm install
npm run dev
# → http://localhost:5173
```

### Optional: super admin seeding

Set these env vars before starting the backend to seed a super-admin account:

```bash
SUPER_ADMIN_EMAIL=admin@example.com
SUPER_ADMIN_PASSWORD=your-strong-password
```

Without them, you can still register a `USER` account or use the demo login.

## Demo login

Click **"Try the live demo"** on the login page. This:

1. Creates a fresh ephemeral `SUPER_ADMIN` user (`is_demo = true`)
2. Seeds a sample project with 3 tasks
3. Returns a JWT with a 2-hour TTL

Each click creates a **separate** demo account — two recruiters don't see each other's data. Demo accounts are purged 2 hours after creation by `DemoCleanupScheduler`.

## Deployment

| Component | Platform | URL |
|---|---|---|
| Backend | Render (Docker) | `https://flowdesk-backend-06rf.onrender.com` |
| PostgreSQL | Render | internal (managed) |
| Frontend | Vercel | `https://flow-desk011.vercel.app` |

**Note:** The Render backend runs on the free tier, which sleeps after 15 minutes of inactivity. The **first request after idle may take 30–60 seconds** to wake the container.

## Environment variables

**Backend (Render):**

| Variable | Purpose |
|---|---|
| `SPRING_DATASOURCE_URL` | PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | DB user |
| `SPRING_DATASOURCE_PASSWORD` | DB password |
| `JWT_SECRET` | 64+ char HMAC secret for signing tokens |
| `SUPER_ADMIN_EMAIL` | Email for the seeded super admin |
| `SUPER_ADMIN_PASSWORD` | Password for the seeded super admin |

**Frontend (Vercel):**

| Variable | Value |
|---|---|
| `VITE_API_URL` | `https://flowdesk-backend-06rf.onrender.com` |

## Project structure

```text
flowdesk/
├── backend/
│   ├── src/main/java/com/jira/demo/
│   │   ├── config/        # SuperAdminSeeder, DemoCleanupScheduler
│   │   ├── controller/    # REST endpoints
│   │   ├── dto/           # Request/response records
│   │   ├── entity/        # JPA entities + enums
│   │   ├── exception/     # Custom exceptions + GlobalExceptionHandler
│   │   ├── repository/    # Spring Data interfaces
│   │   ├── security/      # JwtService, JwtAuthFilter, ProjectSecurity, DemoAuthService
│   │   └── Service/       # Business logic
│   ├── src/main/resources/db/migration/   # Flyway V1–V5
│   └── Dockerfile
├── frontend/
│   └── src/
│       ├── api/           # Axios client + endpoint functions
│       ├── auth/          # AuthContext, ProtectedRoute
│       ├── components/    # Layout, TaskModal, MembersModal, Avatar, TaskCard
│       ├── pages/         # LoginPage, RegisterPage, ProjectsPage, BoardPage
│       └── types/         # TypeScript interfaces
└── README.md
```

## What I'd add next

- Drag-and-drop task ordering (backend endpoint exists, frontend UI pending)
- Comment section UI (backend API complete)
- User management UI for super admins
- Automated test suite (MockMvc + Playwright)
- `docker compose up` for one-command local start


### Selenium + Cucumber BDD — 18 scenarios

The `e2e/` folder contains a Selenium 4 + Cucumber BDD suite covering the deployed app.

| Feature | Scenarios | What it tests |
|---|---|---|
| `authentication.feature` | 5 | Register, login (valid + invalid), logout, unknown email |
| `protected-routes.feature` | 2 | Unauthenticated redirect to `/login` |
| `projects.feature` | 3 | Create project, project appears in list, duplicate key error |
| `board.feature` | 7 | Add task, priority badge, edit, delete, change status, drag-drop |
| `members.feature` | 2 | Members modal, current user as admin, invite unknown email error |

**Design:**
- **Page Object Model** — each page has its own class with locators + actions
- **Explicit waits** (`WebDriverWait`) — no `Thread.sleep`
- **Screenshot on failure** — attached automatically to the Cucumber HTML report
- **Backend warmup** — `Hooks` pings Render before the first scenario
- **API helper** — fast user registration via `POST /api/auth/register`
- **Headless mode** — `-Dheadless=true` for CI (no display on Ubuntu runner)

**Run locally:**
```bash
cd e2e
mvn test -Dcucumber.filter.tags="not @demo"

### Playwright (TypeScript) — 10 scenarios

The `e2e-playwright/` folder contains a Playwright + TypeScript suite covering the same deployed app.

| Test File | What it demonstrates |
| :--- | :--- |
| `api/auth-api.spec.ts` | `request` fixture — pure API testing |
| `auth/register.spec.ts` | `getByLabel`, `getByRole`, `test.step` |
| `auth/login.spec.ts` | API-based setup + UI assertion |
| `auth/protected-routes.spec.ts` | Fresh browser context — no `storageState` |
| `projects.spec.ts` | Authenticated fixture → create project |
| `board.spec.ts` | Create task, verify column + priority badge |
| `drag-drop.spec.ts` | **Manual `page.mouse` steps** for `@dnd-kit` |

**Key Playwright patterns used:**
- **Auth fixture** — API setup (`request.post`), JWT injection into `localStorage` via `page.evaluate`. Tests start authenticated in ~200ms.
- **`test.step`** — Tests are broken into readable steps that appear in the trace viewer.
- **`trace: 'on-first-retry'`** — Traces are recorded only on retry or failure.
- **`getByRole` / `getByLabel`** — Accessibility-first locators.

**Run:**
```bash
cd e2e-playwright
npm run test:ci
```

