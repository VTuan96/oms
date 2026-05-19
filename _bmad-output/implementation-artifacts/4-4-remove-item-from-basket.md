# Story 4.4: Remove Item from Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to remove individual items from my basket,  
So that I can adjust my selection.

---

## Acceptance Criteria

### AC1: Remove Item
**Given** I have multiple items  
**When** I remove one item  
**Then** that item is removed and totals update

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/baskets/{id}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketController.java`

---

## Definition of Done

- [ ] Remove item endpoint
- [ ] Frontend remove button
- [ ] Unit tests passing
