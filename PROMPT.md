# QuestLog — Build Prompt

> Paste everything below the line into Claude Code (or any coding agent), run from an empty `QuestLog/` folder.

---

You are building **QuestLog**, a small team task management web app for a university **Advanced Software Engineering** course. The goal is a clean, honest student project that clearly demonstrates software engineering principles. It should look like good student work, not a startup product. **Keep it simple. Do not add features beyond this spec.**

## 1. What the app does

One team. Two roles: **ADMIN** and **MEMBER**.

- Admin creates a task (title, description, due date) and assigns it to a member.
- Member sees only their own tasks and moves status: `TODO → IN_PROGRESS → DONE`.
- Admin sees all tasks, can edit/reassign/delete, and sees summary cards: total, To Do, In Progress, Done.
- Both can filter tasks by status; Admin can also filter by assignee.
- Every status change is recorded in a history table (who, old → new, when). Admin can view a task's history.

**Out of scope — do not build:** registration, password reset, chat, file uploads, email, notifications, drag-and-drop boards, multiple teams, dark mode, AI, Docker/Kubernetes, cloud deployment, any external service.

## 2. Tech stack (fixed)

- **Backend:** Java 21, Spring Boot 3.x, Maven, Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation, MySQL 8.
- **Frontend:** Angular (current stable LTS), standalone components, plain CSS (no UI library needed; a tiny bit of styling is fine).
- **Tests:** JUnit 5, Mockito, Spring Boot Test + MockMvc. Use H2 in a `test` profile so tests run without MySQL.
- **CI:** GitHub Actions.

## 3. Repository layout

```
QuestLog/
├── backend/            Spring Boot app
├── frontend/           Angular app
├── docs/               SRS + diagrams (Mermaid in Markdown)
├── .github/workflows/ci.yml
├── .gitignore
└── README.md
```

## 4. Backend design

Package by layer under `com.questlog`:

```
config/       SecurityConfig, DataSeeder
controller/   AuthController, TaskController, UserController
service/      TaskService, UserService (+ interfaces only if it stays light)
repository/   UserRepository, TaskRepository, TaskStatusHistoryRepository
model/        User, Task, TaskStatusHistory, Role (enum), TaskStatus (enum)
dto/          request/response records (never expose entities directly)
exception/    custom exceptions + @RestControllerAdvice GlobalExceptionHandler
```

Rules:
- **Constructor injection only** (no `@Autowired` on fields).
- Controllers are thin: validate input, call service, return DTO. All business rules live in services.
- `@Transactional` on the status-change method: updating the task and inserting the history row happen in **one transaction**.
- Status transitions are validated in the service: only `TODO→IN_PROGRESS`, `IN_PROGRESS→DONE`, and allow moving back one step (`IN_PROGRESS→TODO`, `DONE→IN_PROGRESS`). Anything else → 400.
- Consistent error JSON: `{ "status": 400, "error": "Bad Request", "message": "...", "timestamp": "..." }`.

### Database (JPA entities → MySQL)

| Table | Columns |
|---|---|
| `users` | id, name, email (unique), password_hash, role (`ADMIN`/`MEMBER`) |
| `tasks` | id, title (required, ≤100), description (≤1000), due_date, status, assignee_id → users, created_by_id → users, created_at, updated_at |
| `task_status_history` | id, task_id → tasks, changed_by_id → users, old_status, new_status, changed_at |

Use `spring.jpa.hibernate.ddl-auto=update` (keep it simple; no Flyway).

### REST API

| Method | Path | Who | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | public | session login |
| POST | `/api/auth/logout` | logged in | logout |
| GET | `/api/auth/me` | logged in | current user + role |
| GET | `/api/users/members` | ADMIN | list members (for assign dropdown) |
| GET | `/api/tasks?status=&assigneeId=` | both | Admin: all tasks; Member: own tasks only (ignore `assigneeId`) |
| POST | `/api/tasks` | ADMIN | create |
| PUT | `/api/tasks/{id}` | ADMIN | edit / reassign |
| DELETE | `/api/tasks/{id}` | ADMIN | delete (also deletes its history) |
| PATCH | `/api/tasks/{id}/status` | ADMIN or assignee | change status |
| GET | `/api/tasks/{id}/history` | ADMIN | status history |
| GET | `/api/tasks/summary` | both | counts per status (scoped like the list) |

### Security
- Session-based login (`JSESSIONID`), **not JWT**.
- BCrypt password hashing.
- Role checks with `@PreAuthorize` **and** ownership check in the service (member cannot change another member's task → 403).
- CSRF enabled with `CookieCsrfTokenRepository.withHttpOnlyFalse()` so Angular's `HttpClient` sends `X-XSRF-TOKEN` automatically.
- Unauthenticated API calls return **401 JSON**, not a redirect to a login page.
- DB credentials read from environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) with an `application.properties.example` committed; real values never committed.

### Seed data (`DataSeeder`, runs only if `users` is empty)
- `admin@questlog.local` / `admin123` (ADMIN)
- `sara@questlog.local` / `member123`, `omar@questlog.local` / `member123` (MEMBER)
- 5–6 sample tasks across statuses.

Document these demo credentials in the README.

## 5. Frontend design

Pages (standalone components, Angular Router):
- `/login` — email + password form, error message on failure.
- `/tasks` — task table: title, assignee, due date, status badge, actions. Summary cards on top. Status filter (+ assignee filter for admin). Overdue tasks (past due, not done) shown in red text.
- `/tasks/new` and `/tasks/:id/edit` — admin form with reactive forms validation (title required, due date required, assignee required).
- Task history shown in a simple modal or expandable row (admin only).
- Small top bar: app name, logged-in user name + role, Logout button.

Structure:
```
src/app/
  core/       auth.service, task.service, user.service, auth.guard, admin.guard, http interceptor (withCredentials + 401 → /login)
  models/     task.ts, user.ts
  pages/      login/, task-list/, task-form/
  shared/     summary-cards/, status-badge/
```

- Use an Angular dev **proxy** (`proxy.conf.json` → `http://localhost:8080`) during development.
- For the final demo, the Maven build copies the Angular `dist` output into Spring Boot's `static/` so **one jar serves both UI and API on the same origin** (use `frontend-maven-plugin` or a documented manual copy step — pick the simpler one and document it).
- Members don't see admin-only buttons (but the backend enforces it anyway).

## 6. Testing (required — this is graded)

Backend, aim for meaningful tests not 100% coverage:

**Unit tests (Mockito) — `TaskServiceTest`:**
- create task with valid data succeeds
- create task with missing title / unknown assignee fails
- valid status transition saves task **and** a history record
- invalid transition (e.g. `TODO → DONE`) throws
- member changing someone else's task throws access exception

**Integration tests (`@SpringBootTest` + MockMvc, H2):**
- login with correct / wrong password
- unauthenticated request → 401
- member calling `POST /api/tasks` → 403
- member listing tasks only sees own tasks
- full flow: admin creates → member moves to IN_PROGRESS → DONE → history has 2 rows, summary counts update

Frontend: keep the default Angular spec files passing; add one simple test for `AuthService` or `status-badge`. Don't over-invest here.

Also export a **Postman collection** to `docs/QuestLog.postman_collection.json` covering the main endpoints.

## 7. CI (`.github/workflows/ci.yml`)

On push and pull_request:
1. Job `backend`: setup Java 21 → `mvn -B verify` (runs tests, packages jar) → upload jar as artifact.
2. Job `frontend`: setup Node LTS → `npm ci` → `npm run build` (and `npm test -- --watch=false --browsers=ChromeHeadless`) → upload `dist` as artifact.

No deployment step.

## 8. Documentation (`docs/`)

Short and clear, Markdown with **Mermaid** diagrams so they render on GitHub:
- `SRS.md` — purpose, scope, actors, functional requirements (numbered FR-1…), non-functional requirements (security, usability, maintainability), constraints.
- `diagrams.md` — use-case diagram, architecture/layer diagram, class diagram (entities + services), ERD, and one sequence diagram for "member changes status".
- `test-plan.md` — table of test cases: ID, description, type (unit/integration/manual), expected result, status.
- `security.md` — one page: threats considered (unauthorized access, privilege escalation, CSRF, password storage, SQL injection, credential leaks) and how each is mitigated.
- `README.md` (root) — what it is, prerequisites, how to set up MySQL, env vars, run backend, run frontend, build single jar, demo accounts, demo scenario, team members.

## 9. Git workflow

- Initialize git. Use **small focused commits** with clear messages (e.g. `feat(task): add status transition validation`).
- Work in feature branches in this order, merging each to `main` when its tests pass:
  1. `setup/project-skeleton`
  2. `feature/auth`
  3. `feature/task-crud`
  4. `feature/status-history`
  5. `feature/frontend`
  6. `test/integration-tests`
  7. `ci/github-actions`
  8. `docs/srs-and-diagrams`
- Do **not** push to any remote; I will create the GitHub repo and PRs myself.

## 10. How to work

1. First, show me a short plan and the final folder tree. Wait for my OK.
2. Build backend first, run its tests, then frontend, then CI and docs.
3. After each phase, run the build/tests and tell me honestly what passes and what doesn't.
4. Code style: readable over clever, small methods, meaningful names, brief comments only where the *why* isn't obvious. No dead code, no TODOs left behind.
5. If something in this spec is ambiguous, pick the simplest reasonable option and note it in the README under "Design decisions".

## 11. Definition of done

- `mvn verify` passes; `ng build` passes.
- Demo works end to end: admin assigns a task → member moves it to In Progress then Done → admin sees updated counts and the 2 history records.
- A member cannot see or modify other members' tasks, even by calling the API directly.
- No secrets in the repo.
- All docs in section 8 exist.
