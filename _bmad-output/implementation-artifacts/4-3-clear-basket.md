# Story 4.3: Clear Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to clear my basket,  
So that I can start over.

---

## Acceptance Criteria

### AC1: Clear Basket
**Given** I have items in my basket  
**When** I clear the basket  
**Then** all items are removed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/baskets`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketController.java`

---

## Definition of Done

- [ ] Clear basket endpoint
- [ ] Frontend clear button
- [ ] Unit tests passing
