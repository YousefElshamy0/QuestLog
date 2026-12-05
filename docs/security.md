# QuestLog — Security Analysis

QuestLog is a small internal app, but it still handles accounts and team data. This page lists the threats we considered and how each one is handled.

| # | Threat | Example | Mitigation | Where |
|---|---|---|---|---|
| 1 | Unauthorized access | Someone calls `/api/tasks` without logging in | Every `/api/**` endpoint except login requires an authenticated session; otherwise **401 JSON** | `SecurityConfig` |
| 2 | Privilege escalation (role) | A member calls `POST /api/tasks` or `DELETE /api/tasks/{id}` directly | Every endpoint except login requires `@PreAuthorize("hasAnyRole('ADMIN', 'MEMBER')")`; admin endpoints narrow this to `hasRole('ADMIN')` → **403**. Hiding buttons in Angular is only for convenience | `TaskController`, `UserController`, `AuthController`, `RoleAccessIntegrationTest` |
| 3 | Privilege escalation (ownership) | Amar changes Omar's task by guessing its id, or lists tasks with `?assigneeId=<Omar>` | The service checks that the member is the task's assignee before reading or changing it; the list query always uses the member's own id | `TaskService.checkCanAccess`, `TaskService.findTasks` |
| 4 | Cross-site request forgery (CSRF) | A malicious site submits a form to `/api/tasks/1/status` using the victim's cookie | Spring Security CSRF protection with a cookie token (`XSRF-TOKEN`). Angular sends it back in the `X-XSRF-TOKEN` header; requests without it get **403** | `SecurityConfig`, `SpaCsrfTokenRequestHandler` |
| 5 | Password theft from the database | Database dump is leaked | Passwords are stored as **BCrypt** hashes (salted, slow). The hash is erased from the session object after login | `SecurityConfig.passwordEncoder`, `CurrentUser.eraseCredentials` |
| 6 | Session fixation | Attacker plants a session id before the victim logs in | The session id is changed on successful login | `AuthController.login` |
| 7 | SQL injection | `title = "x'); DROP TABLE tasks;--"` | All queries go through Spring Data JPA with bound parameters; no SQL is built from strings | Repositories |
| 8 | Invalid / malicious input | Huge description, missing fields, unknown status value | Bean Validation on DTOs (`@NotBlank`, `@Size`, `@NotNull`), enum parsing, and service-level checks → **400** with a clear message | `dto/*`, `GlobalExceptionHandler` |
| 9 | Credential leaks in source control | DB password committed to GitHub | Credentials come from environment variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`; only an example file is committed; `.env` is git-ignored | `application.properties`, `application.properties.example`, `.gitignore` |
| 10 | Information leakage in errors | Stack traces shown to users | A global exception handler returns a short JSON error; login failures do not reveal whether the email exists | `GlobalExceptionHandler` |

## Known limitations (acceptable for a course project)

- **Demo passwords** (`admin123`, `member123`) are weak and public. They are seed data for the local demo only.
- **No HTTPS** in the local demo. In a real deployment the app must run behind HTTPS so session cookies cannot be intercepted.
- **No login rate limiting**, so brute-force attempts are not slowed down.
- **No audit log** beyond the task status history.

## How it is tested

Security rules are covered by automated integration tests: login success/failure, missing CSRF token, 401 without login, 403 for member calls to admin endpoints, 403 for changing another member's task, and members only seeing their own tasks. See [test-plan.md](test-plan.md) (TC-12 to TC-20).
