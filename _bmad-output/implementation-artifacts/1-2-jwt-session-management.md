# Story 1.2: JWT Session Management

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a logged-in user,  
I want my session to be managed securely,  
So that I stay authenticated without re-entering credentials.

---

## Acceptance Criteria

### AC1: Access Protected Resources
**Given** I am logged in with a valid JWT  
**When** I access any protected API endpoint  
**Then** my request is authorized and the resource is returned

### AC2: Token Expiration Handling
**Given** my JWT expires after 24 hours  
**When** I try to access a protected resource  
**Then** I receive a 401 response and am redirected to the login screen

### AC3: Logout
**Given** I am logged in  
**When** I click logout  
**Then** my JWT token is cleared from localStorage  
**And** I am redirected to the login screen  
**And** subsequent requests to protected endpoints return 401

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation Details:**
- JWT tokens expire after 24 hours (configurable via `SECRET_KEY` and `EXPIRATION_TIME` constants in `JwtUtil`)
- `JwtAuthFilter` extends `OncePerRequestFilter`, validates `Authorization: Bearer <token>` on every request
- Filter skips only `/api/v1/auth/login` path
- `SecurityContextHolder` holds authentication state per request
- `UserDetailsServiceImpl` loads user by email, returns Spring Security `UserDetails`

**Key Files:**
- `JwtUtil` — token generation, extraction, validation
- `JwtAuthFilter` — request filter for JWT validation
- `SecurityConfig` — `SecurityFilterChain` bean, permits `/api/v1/auth/**`

### Frontend (Angular)

**Implementation Details:**
- `AuthInterceptor` (functional `HttpInterceptorFn`) attaches `Authorization: Bearer <token>` header to all API requests
- 401 responses trigger automatic logout and redirect to `/login`
- Token stored in `localStorage` under key `'token'`
- `AuthService.logout()` clears token and navigates to `/login`
- `AuthGuard` (CanActivate) checks `isLoggedIn()` on protected routes

---

## Dependencies

### Preceded By
- 1-1-user-login

### Followed By
- All other stories (authentication required)

---

## Definition of Done

- [ ] `JwtAuthFilter` validates tokens on all protected endpoints
- [ ] 401 response on expired/invalid tokens
- [ ] `AuthInterceptor` attaches Bearer token to all requests
- [ ] Logout clears token and redirects to login
- [ ] Unit tests passing
