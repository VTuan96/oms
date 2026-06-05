# Story 1.1: User Login

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to log in with my email and password,  
So that I can access the system.

---

## Acceptance Criteria

### AC1: Successful Login
**Given** I am on the login screen  
**When** I enter a valid email and password and submit  
**Then** I receive a JWT token (type: Bearer, expires in 24h)  
**And** I am redirected to the main application

### AC2: Invalid Credentials
**Given** I enter an invalid email or password  
**When** I submit the login form  
**Then** I see an error message "Invalid email or password"  
**And** I remain on the login screen

### AC3: Form Validation
**Given** I leave the email or password field empty  
**When** I click submit  
**Then** I see "required" validation errors on both fields

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/auth/login`
- Request: `{ "email": "string", "password": "string" }`
- Response (200): `{ "token": "string", "type": "Bearer" }`
- Error (401): `ApiError { status: 401, message: "Invalid email or password", timestamp, errors: [] }`

**Entities:**
- `User` — id (CHAR(36) UUID PK), email (VARCHAR(255) UNIQUE), password_hash (VARCHAR(255) BCrypt), name (VARCHAR(255)), active (BOOLEAN DEFAULT TRUE), created_at (TIMESTAMP)

**Security:**
- Spring Security 6.x with `SecurityFilterChain` bean (not deprecated `WebSecurityConfigurerAdapter`)
- BCrypt password hashing with strength 10
- `JwtAuthFilter` extends `OncePerRequestFilter`, skips `/api/v1/auth/login`, validates `Authorization: Bearer <token>` header
- `UserDetailsServiceImpl` implements `UserDetailsService`, loads user by email
- `JwtUtil` — `generateToken(email)`, `extractEmail(token)`, `validateToken(token)`, `extractExpiration(token)`
- `SecurityConfig` permits `/api/v1/auth/**` and `/h2-console/**`, all other endpoints require authentication

**API Patterns:**
- Error format: `ApiError { status, message, timestamp, errors[] }`
- CORS configured for Angular frontend origin

### Frontend (Angular)

**Components:**
- `LoginComponent` — reactive FormGroup with email/password fields, validation (required, email format), error message display, submit calls `AuthService.login()`
- `AuthService` — `login(token)` stores token in localStorage under `'token'` key, `logout()` clears token, `getToken()`, `isLoggedIn()`
- `AuthInterceptor` (functional HttpInterceptorFn) — adds `Authorization: Bearer <token>` header to all requests, catches 401 → calls logout and navigates to `/login`
- `AuthGuard` (CanActivate) — checks `AuthService.isLoggedIn()`, redirects to `/login` if not authenticated

**Routes:**
- `/login` → `LoginComponent` (lazy loaded)
- Protected routes wrapped with `AuthGuard`

---

## Dependencies

### Preceded By
- None (foundation story)

### Followed By
- 1-2-jwt-session-management
- 1-3-user-account-management
- All other stories (authentication required)

---

## Definition of Done

- [ ] `POST /api/v1/auth/login` endpoint returns JWT token on valid credentials
- [ ] Returns 401 with descriptive error on invalid credentials
- [ ] BCrypt password hashing (strength 10)
- [ ] `JwtAuthFilter` validates Bearer tokens on all protected endpoints
- [ ] Frontend login form with reactive form validation
- [ ] `AuthInterceptor` attaches token to all API requests
- [ ] `AuthGuard` protects routes
- [ ] Unit tests passing
