# Story 4.5: Basket Persistence

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want my basket to persist during my session,  
So that I don't lose my selections.

---

## Acceptance Criteria

### AC1: Session Persistence
**Given** I add items to my basket  
**When** I navigate away and return  
**Then** my basket contents are preserved

### AC2: Clear on Logout
**Given** I log out  
**When** I log back in  
**Then** my basket is cleared

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Basket stored per user in database
- Retrieved on login

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketService.java`

### Frontend (Angular)

**Implementation:**
- Basket loaded on app startup
- Cleared on logout

---

## Definition of Done

- [ ] Database persistence
- [ ] Session management
- [ ] Unit tests passing
