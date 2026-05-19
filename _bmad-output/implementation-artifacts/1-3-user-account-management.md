# Story 1.3: User Account Management

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As an administrator,  
I want to manage user accounts,  
So that I can control who has access to the system.

---

## Acceptance Criteria

### AC1: Create User Account
**Given** I am an administrator  
**When** I create a new user account with unique email  
**Then** the account is created with hashed password

### AC2: Prevent Duplicate Email
**Given** I try to create an account with existing email  
**When** I submit  
**Then** I see an error and account is not created

### AC3: Update User Profile
**Given** I update a user's profile  
**When** I save changes  
**Then** the user's information is updated

### AC4: Deactivate User
**Given** I deactivate a user account  
**When** I confirm deactivation  
**Then** the user can no longer log in

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/users` - Create user
- `GET /api/v1/users/{id}` - Get user details
- `PUT /api/v1/users/{id}` - Update user
- `DELETE /api/v1/users/{id}` - Deactivate user

**Implementation Details:**
- User entity: id, email, passwordHash, name, active, createdAt
- BCrypt password hashing
- Email uniqueness validation
- Soft delete (deactivate) rather than hard delete

**Files:**
- `backend/spring-boot/src/main/java/com/oms/user/User.java`
- `backend/spring-boot/src/main/java/com/oms/user/UserController.java`
- `backend/spring-boot/src/main/java/com/oms/user/UserService.java`
- `backend/spring-boot/src/main/java/com/oms/user/UserRepository.java`

### Frontend (Angular)

**Components:**
- User list component
- User form component (create/edit)
- User detail component

**Files:**
- `frontend/angular/src/app/features/users/user-list.component.ts`
- `frontend/angular/src/app/features/users/user-form.component.ts`

---

## Dependencies

- Preceded By: 1-1-user-login
- Followed By: None

---

## Definition of Done

- [ ] User CRUD endpoints implemented
- [ ] BCrypt password hashing
- [ ] Email uniqueness validation
- [ ] Soft delete implementation
- [ ] Frontend user management UI
- [ ] Unit tests passing
