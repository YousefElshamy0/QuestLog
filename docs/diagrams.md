# QuestLog — Design Diagrams

All diagrams use [Mermaid](https://mermaid.js.org/), so GitHub renders them directly.

## 1. Use-case diagram

```mermaid
flowchart LR
    Admin(["👤 Admin"])
    Member(["👤 Member"])

    subgraph QuestLog
        UC1([Log in / Log out])
        UC2([Create task])
        UC3([Edit / reassign task])
        UC4([Delete task])
        UC5([Update task status])
        UC6([View status history])
        UC7([Filter tasks])
        UC8([View progress summary])
    end

    Admin --- UC1
    Admin --- UC2
    Admin --- UC3
    Admin --- UC4
    Admin --- UC5
    Admin --- UC6
    Admin --- UC7
    Admin --- UC8

    Member --- UC1
    Member --- UC5
    Member --- UC7
    Member --- UC8
```

## 2. Architecture (layers)

```mermaid
flowchart TB
    subgraph Browser
        UI["Angular app<br/>pages · shared components · services · guards"]
    end

    subgraph "Spring Boot application"
        SEC["Spring Security<br/>session login · CSRF · roles"]
        CTRL["Controllers<br/>AuthController · TaskController · UserController"]
        SVC["Services<br/>TaskService · UserService"]
        REPO["Repositories (Spring Data JPA)<br/>UserRepository · TaskRepository · TaskStatusHistoryRepository"]
    end

    DB[("MySQL<br/>users · tasks · task_status_history")]

    UI -- "HTTP/JSON (same origin)" --> SEC --> CTRL --> SVC --> REPO --> DB
```

Rules: controllers only validate input and convert DTOs; business rules (ownership, allowed transitions, assignee must be a member) live in services; repositories only access data.

## 3. Class diagram (backend core)

```mermaid
classDiagram
    direction LR

    class User {
        Long id
        String name
        String email
        String passwordHash
        Role role
        isMember() boolean
    }

    class Task {
        Long id
        String title
        String description
        LocalDate dueDate
        TaskStatus status
        Instant createdAt
        Instant updatedAt
        updateDetails(...)
        isAssignedTo(Long userId) boolean
    }

    class TaskStatusHistory {
        Long id
        TaskStatus oldStatus
        TaskStatus newStatus
        Instant changedAt
    }

    class Role {
        <<enumeration>>
        ADMIN
        MEMBER
    }

    class TaskStatus {
        <<enumeration>>
        TODO
        IN_PROGRESS
        DONE
        canMoveTo(TaskStatus next) boolean
    }

    class TaskService {
        findTasks(actor, status, assigneeId)
        findTask(id, actor)
        createTask(request, actor)
        updateTask(id, request)
        deleteTask(id)
        changeStatus(id, status, actor)
        getHistory(id)
        getSummary(actor)
    }

    class UserService {
        findMembers()
    }

    class TaskController
    class UserController
    class AuthController
    class TaskRepository {
        <<interface>>
    }
    class UserRepository {
        <<interface>>
    }
    class TaskStatusHistoryRepository {
        <<interface>>
    }

    User --> Role
    Task --> TaskStatus
    Task "*" --> "1" User : assignee
    Task "*" --> "1" User : createdBy
    TaskStatusHistory "*" --> "1" Task
    TaskStatusHistory "*" --> "1" User : changedBy

    TaskController --> TaskService
    UserController --> UserService
    TaskService --> TaskRepository
    TaskService --> UserRepository
    TaskService --> TaskStatusHistoryRepository
    UserService --> UserRepository
```

## 4. Entity-relationship diagram

```mermaid
erDiagram
    USERS ||--o{ TASKS : "is assigned"
    USERS ||--o{ TASKS : "creates"
    TASKS ||--o{ TASK_STATUS_HISTORY : "has"
    USERS ||--o{ TASK_STATUS_HISTORY : "changes"

    USERS {
        bigint id PK
        varchar name
        varchar email UK
        varchar password_hash
        varchar role "ADMIN or MEMBER"
    }

    TASKS {
        bigint id PK
        varchar title "max 100"
        varchar description "max 1000"
        date due_date
        varchar status "TODO, IN_PROGRESS, DONE"
        bigint assignee_id FK
        bigint created_by_id FK
        timestamp created_at
        timestamp updated_at
    }

    TASK_STATUS_HISTORY {
        bigint id PK
        bigint task_id FK
        bigint changed_by_id FK
        varchar old_status
        varchar new_status
        timestamp changed_at
    }
```

## 5. Sequence diagram — member changes a task's status

```mermaid
sequenceDiagram
    actor M as Member
    participant UI as Angular (TaskListComponent)
    participant S as Spring Security
    participant C as TaskController
    participant TS as TaskService
    participant TR as TaskRepository
    participant HR as TaskStatusHistoryRepository
    participant DB as MySQL

    M->>UI: Click "Start"
    UI->>S: PATCH /api/tasks/7/status {status: IN_PROGRESS}<br/>(session cookie + X-XSRF-TOKEN)
    S->>S: Check session and CSRF token
    S->>C: Authenticated request
    C->>TS: changeStatus(7, IN_PROGRESS, currentUser)
    activate TS
    Note over TS: @Transactional starts
    TS->>TR: findById(7)
    TR->>DB: SELECT task
    TS->>TS: Is the user the assignee (or admin)?<br/>Is TODO → IN_PROGRESS allowed?
    alt not allowed
        TS-->>C: AccessDeniedException / InvalidStatusTransitionException
        C-->>UI: 403 / 400 JSON error
    else allowed
        TS->>HR: save(history TODO → IN_PROGRESS)
        TS->>TR: save(task)
        TR->>DB: INSERT history + UPDATE task (one commit)
        Note over TS: Transaction commits
        TS-->>C: TaskResponse
        C-->>UI: 200 OK
        UI->>UI: Reload list and summary cards
    end
    deactivate TS
```
