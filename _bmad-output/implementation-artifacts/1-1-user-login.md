# Story 1.1: User Login

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to log in with my email and password,  
So that I can access the system.

---

## Acceptance Criteria

### AC1: Successful Login
**Given** I am on the login screen  
**When** I enter valid email and password and submit  
**Then** I am authenticated and receive a JWT token  
**And** I am redirected to the main application

### AC2: Invalid Credentials
**Given** I enter invalid credentials  
**When** I submit  
**Then** I see an error message and remain on login screen

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/auth/login`
- Request body: `{ "email": "string", "password": "string" }`
- Response: `{ "token": "string", "type": "Bearer" }`

**Implementation Details:**
- Use Spring Security with JWT (jjwt library)
- BCrypt password hashing (minimum 10 rounds)
- Token expiration: 24 hours
- Validate credentials against User table
- Return descriptive error messages for invalid credentials

**Files to Create/Update:**
- `backend/spring-boot/src/main/java/com/oms/security/AuthController.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/security/JwtUtil.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/security/JwtAuthFilter.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/security/UserDetailsServiceImpl.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/config/SecurityConfig.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/user/User.java` (NEW - Entity)
- `backend/spring-boot/src/main/java/com/oms/user/UserRepository.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/common/ApiError.java` (NEW - shared error format)

**Database:**
- Table: `user` (id, email, password_hash, name, active)
- Passwords stored as BCrypt hashes

### Frontend (Angular)

**Component:**
- `frontend/angular/src/app/features/auth/login/login.component.ts`
- `frontend/angular/src/app/features/auth/login/login.component.html`

**Implementation Details:**
- Reactive form with email and password fields
- Form validation: required fields, email format
- Error handling: display API error messages
- On success: store JWT in localStorage, navigate to dashboard
- HttpInterceptor for automatic token attachment to subsequent requests

**Files to Create/Update:**
- `frontend/angular/src/app/features/auth/login/login.component.ts` (NEW)
- `frontend/angular/src/app/features/auth/login/login.component.html` (NEW)
- `frontend/angular/src/app/core/services/auth.service.ts` (NEW)
- `frontend/angular/src/app/core/interceptors/auth.interceptor.ts` (NEW)
- `frontend/angular/src/app/core/guards/auth.guard.ts` (NEW)
- `frontend/angular/src/app/app.routes.ts` (UPDATE - add auth routes)

---

## Architecture Compliance

### Security Requirements
- JWT tokens expire after 24 hours (FR2)
- Passwords hashed using BCrypt with minimum 10 rounds (FR1, NFR4)
- All API endpoints (except login) require valid JWT token (NFR4)
- Rate limiting on login endpoint for brute-force protection (NFR4)

### API Patterns
- REST endpoint: `POST /api/v1/auth/login`
- Error format: `ApiError {status, message, timestamp, errors[]}`
- CORS configured for Angular frontend origin

### Data Formats
- JSON field naming: camelCase
- Dates: ISO 8601 string
- Enums: serialized as strings

---

## Testing Requirements

### Backend Tests
- Unit tests for JwtUtil (token generation/validation)
- Integration tests for AuthController
- Test BCrypt password hashing
- Test JWT expiration handling

### Frontend Tests
- Unit tests for AuthService
- E2E tests for login flow
- Test form validation
- Test error handling

### Test Coverage Target
- Minimum 70% coverage for business logic

---

## Dependencies

### Preceded By
- None (foundation story)

### Followed By
- 1-2-jwt-session-management
- 1-3-user-account-management
- All other stories (authentication required)

---

## Implementation Notes

### Backend Implementation
1. Add dependencies: `spring-boot-starter-security`, `jjwt-api`, `jjwt-impl`, `jjwt-jackson`
2. Create User entity with JPA annotations
3. Implement UserDetailsServiceImpl for Spring Security
4. Create JwtUtil for token generation and validation
5. Create JwtAuthFilter to validate tokens on each request
6. Create AuthController with login endpoint
7. Configure SecurityConfig with JWT filter chain

### Frontend Implementation
1. Create AuthService with login method
2. Create LoginComponent with reactive form
3. Implement AuthInterceptor for automatic token attachment
4. Create AuthGuard for route protection
5. Configure routes with lazy loading

### Key Considerations
- Ensure proper CORS configuration for Angular dev server (localhost:4200)
- Handle 401 responses globally via HttpInterceptor
- Store token securely (localStorage or sessionStorage)
- Implement token refresh mechanism (deferred to Story 1.2)

---

## Definition of Done

- [ ] Backend login endpoint implemented and tested
- [ ] Frontend login form implemented with validation
- [ ] JWT token generation and validation working
- [ ] BCrypt password hashing implemented
- [ ] Error handling consistent across frontend and backend
- [ ] Unit tests passing (70%+ coverage)
- [ ] Integration tests passing
- [ ] Code review approved
- [ ] Story status updated to "done" in sprint-status.yaml
