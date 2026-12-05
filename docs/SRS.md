# Software Requirements Specification — QuestLog

| | |
|---|---|
| Project | QuestLog – Team Task Management System |
| Course | Advanced Software Engineering |
| Team | Yousef Khaled Mahmoud (Leader), Amar Sayed Mohamed, Mohamed Wael Elsherbiny, Ahmed Asar, Omar Ahmed Helal |
| Version | 1.0 |

## 1. Introduction

### 1.1 Purpose
This document describes what QuestLog must do. It is the reference for design, implementation and testing.

### 1.2 Problem
Small student teams track work in chat messages. It becomes unclear who owns a task, progress is hard to follow and unfinished work is forgotten.

### 1.3 Scope
QuestLog is a small web application for **one team**. An administrator creates tasks and assigns them to members. Members update the status of their own tasks. Everyone sees simple progress counts.

**Out of scope:** public registration, password reset, chat, file uploads, email or push notifications, drag-and-drop boards, multiple teams, AI features and external services.

### 1.4 Definitions
| Term | Meaning |
|---|---|
| Admin | Team lead who manages tasks |
| Member | Team member who works on assigned tasks |
| Status | One of `TODO`, `IN_PROGRESS`, `DONE` |
| Status history | A record of each status change: who, from, to, when |

## 2. Overall description

### 2.1 Actors
| Actor | Description |
|---|---|
| Admin | Creates, edits, assigns and deletes tasks; views all tasks, history and team counts |
| Member | Views own tasks and changes their status |

### 2.2 Assumptions and constraints
- One team; accounts are created by the seed script (no sign-up).
- Runs locally for the demo: Angular UI, Spring Boot REST API, MySQL database.
- Tech stack is fixed: Angular, Spring Boot 3 (Java 21), Spring Security, Spring Data JPA, MySQL 8.

## 3. Functional requirements

| ID | Requirement | Actor |
|---|---|---|
| FR-1 | The system shall let a user log in with email and password. | All |
| FR-2 | The system shall let a logged-in user log out. | All |
| FR-3 | The system shall reject wrong credentials with a clear error message. | All |
| FR-4 | The admin shall be able to create a task with title, description, due date and assignee. | Admin |
| FR-5 | A new task shall start with status `TODO`. | System |
| FR-6 | The admin shall be able to edit a task's details and reassign it. | Admin |
| FR-7 | The admin shall be able to delete a task (its history is deleted too). | Admin |
| FR-8 | Tasks shall only be assignable to members, not to the admin. | System |
| FR-9 | The admin shall see all team tasks; a member shall see only their own tasks. | All |
| FR-10 | Users shall be able to filter tasks by status; the admin can also filter by assignee. | All |
| FR-11 | A member shall be able to change the status of their own tasks; the admin can change any task. | All |
| FR-12 | Status changes shall move one step at a time (`TODO ↔ IN_PROGRESS ↔ DONE`). | System |
| FR-13 | Every status change shall be recorded with the user, old status, new status and time. | System |
| FR-14 | The admin shall be able to view the status history of a task. | Admin |
| FR-15 | The system shall show summary cards: total tasks and count per status (scoped like the task list). | All |
| FR-16 | Overdue tasks (due date passed and not done) shall be highlighted. | All |

## 4. Non-functional requirements

| ID | Category | Requirement |
|---|---|---|
| NFR-1 | Security | Passwords are stored as BCrypt hashes, never in plain text. |
| NFR-2 | Security | Role and ownership rules are enforced on the server, not only hidden in the UI. |
| NFR-3 | Security | State-changing requests are protected against CSRF. |
| NFR-4 | Security | Database credentials are read from environment variables and never committed. |
| NFR-5 | Reliability | A status change and its history record are saved in one transaction. |
| NFR-6 | Usability | A new user can complete the demo scenario without training; errors are shown in plain language. |
| NFR-7 | Maintainability | Backend uses Controller → Service → Repository layers with constructor injection. |
| NFR-8 | Testability | Business rules are covered by unit tests; API rules by integration tests; CI runs them on every push. |
| NFR-9 | Portability | Tests run without MySQL (H2 in-memory database). |

## 5. Use cases (summary)

| ID | Use case | Actor | Main flow |
|---|---|---|---|
| UC-1 | Log in | All | Enter email and password → system opens the task list |
| UC-2 | Create task | Admin | Click *New task* → fill form → save → task appears as *To Do* |
| UC-3 | Edit / reassign task | Admin | Click *Edit* → change fields → save |
| UC-4 | Delete task | Admin | Click *Delete* → confirm |
| UC-5 | Update status | Member / Admin | Click *Start* / *Mark Done* / *Reopen* → status and counts update |
| UC-6 | View history | Admin | Click *History* → list of changes |
| UC-7 | Filter tasks | All | Choose a status (and assignee for admin) |

Diagrams are in [diagrams.md](diagrams.md).
