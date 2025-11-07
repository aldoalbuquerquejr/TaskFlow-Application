# TaskFlow Technical Architecture

## 1. Overview

This document describes the technical architecture for the TaskFlow MVP. The architecture is based on a classic three-tier model, ensuring a separation of concerns and promoting scalability and maintainability.

## 2. Technology Stack

-   **Backend:** Java 17 + Spring Boot 3.x
-   **Database:** PostgreSQL
-   **Authentication:** Spring Security with JSON Web Tokens (JWT)
-   **Build Tool:** Maven
-   **Testing:** JUnit 5
-   **Frontend (Planned):** React.js

## 3. Architectural Layers

The backend follows a standard layered architecture:

1.  **Controller Layer (Presentation):** Exposes RESTful API endpoints to the client. It handles incoming HTTP requests, validates input, and delegates business logic to the Service Layer.
2.  **Service Layer (Business Logic):** Contains the core application logic. It orchestrates calls to the Repository Layer and implements the business rules defined in the PRD.
3.  **Repository Layer (Data Access):** Responsible for all data persistence and retrieval operations. It uses Spring Data JPA to interact with the PostgreSQL database.

### Text-Based Diagram

```
   +-----------------+      +-----------------+      +-----------------+
   |   Client (UI)   | <--> | Controller Layer| <--> |  Service Layer  | <--> | Repository Layer | <--> (PostgreSQL)
   +-----------------+      +-----------------+      +-----------------+      +------------------+
                           (REST API Endpoints)      (Business Logic)        (Data Access)
```

## 4. API Design

The API will be RESTful. Key endpoints for the MVP will include:

-   `POST /api/auth/register`: Register a new user.
-   `POST /api/auth/login`: Authenticate a user and receive a JWT.
-   `POST /api/projects`: Create a new project.
-   `GET /api/projects`: Get a list of all projects.
-   `POST /api/tasks`: Create a new task within a project.
-   `GET /api/projects/{projectId}/tasks`: Get tasks for a specific project.
-   `PUT /api/tasks/{taskId}`: Update a task (e.g., change status or assignee).

## 5. Data Model

The initial database schema will consist of three main tables:

### `users`
-   `id` (Primary Key)
-   `username` (varchar, unique)
-   `email` (varchar, unique)
-   `password` (varchar, hashed)

### `projects`
-   `id` (Primary Key)
-   `name` (varchar)
-   `description` (text)
-   `owner_id` (Foreign Key to `users.id`)

### `tasks`
-   `id` (Primary Key)
-   `title` (varchar)
-   `description` (text)
-   `status` (varchar)
-   `project_id` (Foreign Key to `projects.id`)
-   `assignee_id` (Foreign Key to `users.id`, nullable)

## 6. Security

Authentication will be handled by Spring Security. Once a user logs in, the system will issue a JWT containing user information (like user ID and roles). This token must be included in the `Authorization` header for all subsequent requests to protected endpoints. Passwords will be stored in the database using a strong hashing algorithm like BCrypt.