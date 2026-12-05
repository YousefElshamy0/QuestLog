# QuestLog

**Team task management system** — *every task is a quest. Track it to completion.*

Advanced Software Engineering course project. An admin creates tasks and assigns them to team members; members move their tasks through **To Do → In Progress → Done**; everyone sees simple progress counts, and every status change is recorded.

[![CI](https://github.com/YousefElshamy0/QuestLog/actions/workflows/ci.yml/badge.svg)](https://github.com/YousefElshamy0/QuestLog/actions/workflows/ci.yml)

## Team

| Name | ID |
|---|---|
| Yousef Khaled Mahmoud (Leader) | 2023030075 |
| Amar Sayed Mohamed | 2023030074 |
| Mohamed Wael Elsherbiny | 2023030156 |
| Ahmed Asar | 2023030085 |
| Omar Ahmed Helal | 2023030050 |

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | Angular 19 (standalone components) |
| Backend | Spring Boot 3.5, Java 21, Spring Security, Spring Data JPA |
| Database | MySQL 8 (H2 in-memory for tests) |
| Tests | JUnit 5, Mockito, MockMvc, Jasmine/Karma, Postman |
| CI | GitHub Actions |

## Project structure

```
QuestLog/
├── backend/     Spring Boot REST API (controller → service → repository)
├── frontend/    Angular app
├── docs/        SRS, diagrams, test plan, security analysis, Postman collection
└── .github/workflows/ci.yml
```

## Prerequisites

- Java 21 and Maven 3.9+
- Node.js 20 or 22 LTS, and npm
- MySQL 8 running locally

## Setup and run

### 1. Database

MySQL only needs to be running. The app creates the `questlog` database and tables on first start (`createDatabaseIfNotExist=true`, `ddl-auto=update`) and seeds demo data.

### 2. Backend (port 8080)

Set your MySQL credentials as environment variables (see [`backend/application.properties.example`](backend/application.properties.example)). Never put real passwords in the repository.

PowerShell:

```powershell
$env:DB_USERNAME="root"; $env:DB_PASSWORD="your-mysql-password"
cd backend
mvn spring-boot:run
```

Bash:

```bash
export DB_USERNAME=root DB_PASSWORD=your-mysql-password
cd backend && mvn spring-boot:run
```

`DB_URL` defaults to `jdbc:mysql://localhost:3306/questlog?createDatabaseIfNotExist=true`.

### 3. Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Open http://localhost:4200. The dev server forwards `/api` calls to the backend ([`proxy.conf.json`](frontend/proxy.conf.json)), so both run on the same origin.

### 4. Single jar for the final demo

Builds one jar that serves the UI and the API at http://localhost:8080:

```bash
cd frontend && npm run build
cd ../backend && mvn package -Pbundle-frontend
java -jar target/questlog-1.0.0.jar
```

## Demo accounts

Created automatically on an empty database:

| Name | Role | Email | Password |
|---|---|---|---|
| Yousef Khaled | Admin | `yousef@questlog.local` | `admin123` |
| Amar Sayed | Member | `amar@questlog.local` | `member123` |
| Mohamed Wael | Member | `mohamed@questlog.local` | `member123` |
| Ahmed Asar | Member | `ahmed@questlog.local` | `member123` |
| Omar Helal | Member | `omar@questlog.local` | `member123` |

## Demo scenario

1. Log in as **Yousef** (admin), create a task and assign it to **Amar**.
2. Log out, log in as **Amar**, click **Start** then **Mark Done**.
3. Log back in as **Yousef**: the *Done* count went up, and **History** shows both changes by Amar.

## Tests

```bash
cd backend && mvn verify        # 33 unit + integration tests (uses H2, no MySQL needed)
cd frontend && npm test          # Angular unit tests
```

Manual API checks: import [`docs/QuestLog.postman_collection.json`](docs/QuestLog.postman_collection.json) into Postman.

## API

| Method | Path | Who |
|---|---|---|
| POST | `/api/auth/login` | public |
| POST | `/api/auth/logout` | logged in |
| GET | `/api/auth/me` | logged in |
| GET | `/api/users/members` | admin |
| GET | `/api/tasks?status=&assigneeId=` | admin: all; member: own only |
| GET | `/api/tasks/summary` | both (scoped like the list) |
| GET | `/api/tasks/{id}` | admin or assignee |
| POST | `/api/tasks` | admin |
| PUT | `/api/tasks/{id}` | admin |
| DELETE | `/api/tasks/{id}` | admin |
| PATCH | `/api/tasks/{id}/status` | admin or assignee |
| GET | `/api/tasks/{id}/history` | admin |

Errors always use the same JSON shape: `{ "status", "error", "message", "timestamp" }`.

## Documentation

- [Software Requirements Specification](docs/SRS.md)
- [Diagrams](docs/diagrams.md): use case, architecture, class, ERD, sequence
- [Test plan](docs/test-plan.md)
- [Security analysis](docs/security.md)

## Development workflow

- Each major change is developed on its own branch (`setup/…`, `feature/…`, `test/…`, `ci/…`, `docs/…`) and merged into `main` through a pull request.
- GitHub Actions runs all backend and frontend tests on every push and pull request.
- Commit messages follow the `type(scope): summary` style, for example `feat(task): add status history`.

## Design decisions

- **Session login instead of JWT**: simpler and safer for a same-origin app; the browser keeps the session cookie.
- **Status moves one step at a time**, and one step back is allowed to correct mistakes (`TODO ↔ IN_PROGRESS ↔ DONE`). Skipping (`TODO → DONE`) is rejected.
- **Tasks can only be assigned to members**, not to the admin.
- **`GET /api/tasks/{id}`** was added (not in the proposal) so the edit form can load a task.
- **`ddl-auto=update`** instead of migration scripts, to keep setup to "start MySQL and run".
- **Database credentials** come from environment variables with safe defaults, so `application.properties` can be committed without secrets.
- **Frontend bundling** uses a Maven profile that copies the Angular build into the jar, instead of building Node inside Maven.
