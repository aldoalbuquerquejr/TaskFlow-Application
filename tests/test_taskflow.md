# Test Plan: Project and Task Management

## Feature: Core TaskFlow Functionality

**Objective:** To verify that users can create and manage projects and tasks.
**Prerequisite:** User must be logged in and have a valid JWT for all test cases.

### Test Case 1: Successful Project Creation
-   **ID:** FLOW-001
-   **Description:** A logged-in user should be able to create a new project.
-   **Steps:**
    1.  Send a `POST` request to `/api/projects` with a valid JWT.
    2.  Provide a `name` and `description` for the project in the request body.
-   **Expected Result:**
    -   The API should return a `201 Created` status code.
    -   The response should contain the details of the newly created project.
    -   The project should be saved in the `projects` table with the correct `owner_id`.

### Test Case 2: View All Projects
-   **ID:** FLOW-002
-   **Description:** A user should be able to retrieve a list of all projects.
-   **Steps:**
    1.  Create one or more projects.
    2.  Send a `GET` request to `/api/projects` with a valid JWT.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
    -   The response body should be a JSON array of project objects.

### Test Case 3: Successful Task Creation
-   **ID:** FLOW-003
-   **Description:** A user should be able to create a task within a project.
-   **Steps:**
    1.  Create a project to get a valid `projectId`.
    2.  Send a `POST` request to `/api/tasks`.
    3.  Provide a `title`, `description`, and the `projectId` in the request body.
-   **Expected Result:**
    -   The API should return a `201 Created` status code.
    -   The response should contain the details of the new task.
    -   The task's default `status` should be "To Do".

### Test Case 4: View Tasks for a Project
-   **ID:** FLOW-004
-   **Description:** A user should be able to see all tasks associated with a project.
-   **Steps:**
    1.  Create a project and add several tasks to it.
    2.  Send a `GET` request to `/api/projects/{projectId}/tasks`.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
    -   The response body should be a JSON array of tasks belonging to that project.

### Test Case 5: Update Task Status
-   **ID:** FLOW-005
-   **Description:** A user should be able to update the status of a task.
-   **Steps:**
    1.  Create a task to get a `taskId`.
    2.  Send a `PUT` request to `/api/tasks/{taskId}`.
    3.  Provide the new `status` (e.g., "In Progress") in the request body.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
    -   The response should contain the task details with the updated status.

### Test Case 6: Assign a Task to a User
-   **ID:** FLOW-006
-   **Description:** A user should be able to assign a task to another registered user.
-   **Steps:**
    1.  Ensure there are at least two registered users.
    2.  Create a task.
    3.  Send a `PUT` request to `/api/tasks/{taskId}`.
    4.  Provide the `assignee_id` (the ID of the second user) in the request body.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
    -   The task details in the response should show the correct `assignee_id`.
