# QuestLog — Test Plan

## 1. Approach

| Level | Tool | What it covers | Where |
|---|---|---|---|
| Unit | JUnit 5 + Mockito | Business rules in `TaskService` and `TaskStatus` with mocked repositories | `backend/src/test/java/com/questlog/service`, `.../model` |
| Integration | Spring Boot Test + MockMvc + H2 | Real controllers, security, services and database together | `backend/src/test/java/com/questlog/controller` |
| Frontend unit | Jasmine + Karma | `AuthService`, `StatusBadgeComponent`, `AppComponent` | `frontend/src/app/**/*.spec.ts` |
| Manual API | Postman | Main endpoints by hand | `docs/QuestLog.postman_collection.json` |
| Manual UI | Browser | Demo scenario end to end | Section 3 |

All automated tests run on every push and pull request in GitHub Actions (`.github/workflows/ci.yml`).

Run them locally:

```bash
cd backend && mvn verify
cd frontend && npm test
```

## 2. Test cases

| ID | Description | Type | Expected result | Status |
|---|---|---|---|---|
| TC-01 | Create task with valid data | Unit | Saved with status `TODO`, title trimmed | Pass |
| TC-02 | Create task with blank title | Unit | `BadRequestException`, nothing saved | Pass |
| TC-03 | Create task with unknown assignee | Unit | `BadRequestException`, nothing saved | Pass |
| TC-04 | Assign task to the admin | Unit | `BadRequestException` ("only team members") | Pass |
| TC-05 | Member opens another member's task | Unit | `AccessDeniedException` | Pass |
| TC-06 | Valid transition TODO → IN_PROGRESS | Unit | Task updated **and** one history record saved with old/new status and user | Pass |
| TC-07 | Skip a step TODO → DONE | Unit | `InvalidStatusTransitionException`, status unchanged, no history | Pass |
| TC-08 | Move to the same status | Unit | `InvalidStatusTransitionException` | Pass |
| TC-09 | Member changes another member's task | Unit | `AccessDeniedException`, no history | Pass |
| TC-10 | Delete task | Unit | History deleted before the task | Pass |
| TC-11 | All allowed / forbidden status moves (8 cases) | Unit | Only one-step moves allowed | Pass |
| TC-12 | Login with correct password | Integration | 200, user returned, session works for `/api/auth/me` | Pass |
| TC-13 | Login with wrong password | Integration | 401 "Invalid email or password" | Pass |
| TC-14 | Login without CSRF token | Integration | 403 | Pass |
| TC-15 | Call API without logging in | Integration | 401 JSON (no redirect) | Pass |
| TC-16 | Logout | Integration | 204, then `/api/auth/me` returns 401 | Pass |
| TC-17 | Member calls `POST /api/tasks` | Integration | 403 | Pass |
| TC-18 | Member calls `GET /api/users/members` | Integration | 403 | Pass |
| TC-19 | Member lists tasks with `?assigneeId=<other member>` | Integration | Only own tasks returned | Pass |
| TC-20 | Member changes another member's task via API | Integration | 403 | Pass |
| TC-21 | Admin filters by status `DONE` | Integration | Only DONE tasks | Pass |
| TC-22 | Create task with blank title via API | Integration | 400 JSON | Pass |
| TC-23 | Skip a status via API | Integration | 400 "Cannot move a task from TODO to DONE" | Pass |
| TC-24 | Full flow: admin creates → member IN_PROGRESS → DONE | Integration | 2 history rows in order; summary *done* +1 | Pass |
| TC-25 | Delete task with history | Integration | 204, then 404 | Pass |
| TC-26 | `AuthService.login` stores the user | Frontend unit | `currentUser()` set, `isAdmin()` true | Pass |
| TC-27 | `AuthService.loadCurrentUser` when not logged in | Frontend unit | Returns `null` | Pass |
| TC-28 | Status badge labels and colours | Frontend unit | "In Progress" / "Done" with matching CSS class | Pass |
| TC-29 | Top bar hidden when logged out | Frontend unit | No `.top-bar` element | Pass |
| TC-30 | Demo scenario in the browser | Manual | See section 3 | Pass |
| TC-31 | Member calls admin endpoints from the browser console | Manual | 403 for each | Pass |

## 3. Manual demo scenario (TC-30)

1. Log in as `yousef@questlog.local` / `admin123`. Summary shows the seeded counts.
2. Click **+ New task**, enter a title, due date and assign to **Amar**. Save. *Total* and *To Do* increase by 1.
3. Log out. Log in as `amar@questlog.local` / `member123`. Only Amar's tasks are shown; no admin buttons.
4. Click **Start** on the new task → *In Progress*. Click **Mark Done** → *Done*.
5. Log out. Log in as admin. *Done* count increased by 1.
6. Click **History** on the task → two entries: To Do → In Progress, In Progress → Done, both by Amar.
