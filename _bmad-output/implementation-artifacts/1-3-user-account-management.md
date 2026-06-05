# Story 1.3: User Account Management

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As an administrator,  
I want to manage user accounts,  
So that I can control who has access to the system.

---

## Acceptance Criteria

### AC1: Create User Account
**Given** I am an administrator  
**When** I create a new user with a unique email, name, and password  
**Then** the account is created with the password stored as a BCrypt hash  
**And** I see a success message

### AC2: Prevent Duplicate Email
**Given** a user with email "test@example.com" already exists  
**When** I try to create another user with the same email  
**Then** I see an error "Email already exists" and the account is not created

### AC3: Update User Profile
**Given** I select a user to edit  
**When** I modify their name and/or email and save  
**Then** the user's information is updated

### AC4: Deactivate User
**Given** I select a user to deactivate  
**When** I confirm deactivation  
**Then** the user's `active` flag is set to `false`  
**And** the user can no longer log in

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/users` — Create user (name, email, password)
- `GET /api/v1/users/{id}` — Get user details
- `PUT /api/v1/users/{id}` — Update user
- `DELETE /api/v1/users/{id}` — Soft delete (sets active=false)

**Entities:**
- `User` — id (CHAR(36) UUID), email (VARCHAR(255) UNIQUE), password_hash (VARCHAR(255) BCrypt), name (VARCHAR(255)), active (BOOLEAN DEFAULT TRUE), created_at (TIMESTAMP)

**Implementation:**
- Email uniqueness validated via `UserRepository.findByEmail()` before save
- Passwords hashed with `BCryptPasswordEncoder` (strength 10)
- Soft delete: `active` field set to `false`, record retained

**Key Files:**
- `UserController` — REST endpoints for user CRUD
- `UserService` — business logic, email uniqueness, BCrypt hashing
- `UserRepository` — extends `JpaRepository<User, String>`, `findByEmail()`

### Frontend (Angular)

**Components:**
- `UserListComponent` — table view of users
- `UserFormComponent` — create/edit form with reactive forms

---

## Dependencies

### Preceded By
- 1-1-user-login

### Followed By
- None

---

## Definition of Done

- [ ] User CRUD endpoints implemented
- [ ] Email uniqueness validation
- [ ] BCrypt password hashing (strength 10)
- [ ] Soft delete (active=false)
- [ ] Frontend user management UI
- [ ] Unit tests passing
