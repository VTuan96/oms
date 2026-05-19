# Story 1.2: JWT Session Management

**Epic:** 1 - User Authentication  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a logged-in user,  
I want my session to be managed securely,  
So that I stay authenticated without re-entering credentials.

---

## Acceptance Criteria

### AC1: Access Protected Resources
**Given** I am logged in with a valid JWT  
**When** I access protected resources  
**Then** my requests are authorized

### AC2: Token Expiration Handling
**Given** my JWT expires after 24 hours  
**When** I try to access protected resources  
**Then** I am prompted to log in again

### AC3: Token Refresh
**Given** I have a valid session  
**When** my token is about to expire  
**Then** I can refresh the token without re-authentication

### AC4: Logout
**Given** I log out  
**When** I try to access protected resources  
**Then** I am denied access

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/auth/refresh` - Refresh JWT token
  - Response: `{ "token": "string", "type": "Bearer" }`
- `POST /api/v1/auth/logout` - Logout user
  - Response: `"Logged out successfully"`

**Implementation Details:**
- JWT tokens expire after 24 hours (configurable)
- Token refresh endpoint generates new token without requiring password
- JwtAuthFilter validates tokens on each request
- SecurityContextHolder holds authentication state
- Rate limiting on login endpoint (5 requests per minute per IP)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/security/JwtUtil.java`
- `backend/spring-boot/src/main/java/com/oms/security/JwtAuthFilter.java`
- `backend/spring-boot/src/main/java/com/oms/user/AuthController.java`
- `backend/spring-boot/src/main/java/com/oms/config/SecurityConfig.java`

### Frontend (Angular)

**Implementation Details:**
- HttpInterceptor attaches JWT to all API requests
- Automatic token refresh before expiration
- 401 responses trigger redirect to login
- Token stored in localStorage
- Logout clears token and redirects to login

**Files:**
- `frontend/angular/src/app/core/interceptors/auth.interceptor.ts`
- `frontend/angular/src/app/core/services/auth.service.ts`
- `frontend/angular/src/app/core/guards/auth.guard.ts`

---

## Dependencies

- Preceded By: 1-1-user-login
- Followed By: All other stories

---

## Definition of Done

- [ ] Token refresh endpoint implemented
- [ ] Logout endpoint implemented
- [ ] HttpInterceptor attaches tokens automatically
- [ ] 401 handling redirects to login
- [ ] Token refresh mechanism working
- [ ] Rate limiting on login endpoint
- [ ] Unit tests passing
