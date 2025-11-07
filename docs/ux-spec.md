# TaskFlow UX Specification (MVP)

## 1. Overview

The user experience (UX) for the TaskFlow MVP will be focused on simplicity, clarity, and efficiency. The goal is to provide a clean and intuitive interface that allows users to manage their tasks with minimal friction.

## 2. User Journeys

### 2.1. New User Registration & First Login
1.  **Start:** User lands on the Login page.
2.  **Action:** Clicks "Register" link.
3.  **System:** Displays the Registration page.
4.  **Action:** User fills in username, email, and password and clicks "Sign Up".
5.  **System:** Creates the account, logs the user in, and redirects to the main Dashboard.

### 2.2. Existing User Login
1.  **Start:** User lands on the Login page.
2.  **Action:** Enters email and password, clicks "Login".
3.  **System:** Verifies credentials, and on success, redirects to the main Dashboard.

### 2.3. Creating and Assigning a Task
1.  **Start:** User is on the Dashboard.
2.  **Action:** Clicks the "Create Project" button.
3.  **System:** Opens a modal to create a new project.
4.  **Action:** User fills in the project details and saves.
5.  **Action:** User clicks the "Create Task" button within a project view.
6.  **System:** Opens a modal for creating a new task.
7.  **Action:** User fills in the task title, description, selects a project, and assigns it to a team member from a dropdown. Clicks "Create".
8.  **System:** The new task appears in the project's task list on the Dashboard.

## 3. Wireframes (Text-based Description)

### 3.1. Login Page
-   **Layout:** Centered form on the page.
-   **Elements:**
    -   App Logo: "TaskFlow"
    -   Input Field: "Email"
    -   Input Field: "Password"
    -   Button: "Login"
    -   Link: "Don't have an account? Register"

### 3.2. Registration Page
-   **Layout:** Similar to the Login page.
-   **Elements:**
    -   App Logo: "TaskFlow"
    -   Input Field: "Username"
    -   Input Field: "Email"
    -   Input Field: "Password"
    -   Button: "Sign Up"
    -   Link: "Already have an account? Login"

### 3.3. Dashboard Page (Main View)
-   **Layout:** Two-column layout.
-   **Left Column (Projects):**
    -   A list of projects.
    -   "Create Project" button.
-   **Right Column (Tasks):**
    -   Displays tasks for the selected project.
    -   Tasks are grouped by status in columns: "To Do", "In Progress", "Done".
    -   Each task is a "card" showing the title and assignee.
    -   "Create Task" button at the top.
-   **Header:**
    -   App Logo
    -   Welcome message: "Hello, [Username]"
    -   "Logout" button.

### 3.4. Task Detail Modal
-   **Trigger:** Clicking on a task card.
-   **Layout:** A modal window overlaying the Dashboard.
-   **Elements:**
    -   Task Title
    -   Task Description
    -   Project Name
    -   Assignee (Dropdown to change)
    -   Status (Dropdown to change: "To Do", "In Progress", "Done")
    -   "Save" or "Close" button.

## 4. Navigation Flow

-   The primary navigation is centered around the Dashboard.
-   A persistent header provides access to user-specific actions (Logout).
-   Users select a project to view its associated tasks.
-   Task creation and editing are done through modals to keep the user in the main context.