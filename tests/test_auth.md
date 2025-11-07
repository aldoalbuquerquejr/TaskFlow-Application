# Test Plan: Authentication

## Feature: User Account Management

**Objective:** To verify that user registration, login, and session management functionalities are working as expected.

### Test Case 1: Successful User Registration
-   **ID:** AUTH-001
-   **Description:** A new user should be able to create an account successfully.
-   **Steps:**
    1.  Send a `POST` request to `/api/auth/register`.
    2.  Provide a valid `username`, `email`, and `password` in the request body.
-   **Expected Result:**
    -   The API should return a `201 Created` status code.
    -   A success message should be in the response body.
    -   The user's data (with a hashed password) should be saved in the `users` table.

### Test Case 2: Registration with Existing Email
-   **ID:** AUTH-002
-   **Description:** The system should prevent registration with an email that is already in use.
-   **Steps:**
    1.  Register a user with a specific email.
    2.  Send another `POST` request to `/api/auth/register` using the same email.
-   **Expected Result:**
    -   The API should return a `400 Bad Request` status code.
    -   The response body should contain an error message indicating the email is already taken.

### Test Case 3: Successful User Login
-   **ID:** AUTH-003
-   **Description:** A registered user should be able to log in.
-   **Steps:**
    1.  Ensure a user is already registered.
    2.  Send a `POST` request to `/api/auth/login` with the correct `email` and `password`.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
    -   The response body should contain a valid JWT (JSON Web Token).

### Test Case 4: Login with Incorrect Password
-   **ID:** AUTH-004
-   **Description:** The system should deny access if the password is incorrect.
-   **Steps:**
    1.  Send a `POST` request to `/api/auth/login` with a valid `email` but an incorrect `password`.
-   **Expected Result:**
    -   The API should return a `401 Unauthorized` status code.

### Test Case 5: Accessing Protected Route without Token
-   **ID:** AUTH-005
-   **Description:** Protected API endpoints should be inaccessible without a valid JWT.
-   **Steps:**
    1.  Send a `GET` request to a protected endpoint (e.g., `/api/projects`) without an `Authorization` header.
-   **Expected Result:**
    -   The API should return a `401 Unauthorized` or `403 Forbidden` status code.

### Test Case 6: Accessing Protected Route with a Valid Token
-   **ID:** AUTH-006
-   **Description:** Protected API endpoints should be accessible with a valid JWT.
-   **Steps:**
    1.  Log in to get a valid JWT.
    2.  Send a `GET` request to `/api/projects` with the JWT in the `Authorization: Bearer <token>` header.
-   **Expected Result:**
    -   The API should return a `200 OK` status code.
