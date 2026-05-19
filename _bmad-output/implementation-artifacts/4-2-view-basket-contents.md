# Story 4.2: View Basket Contents

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view my basket,  
So that I can see selected products and totals.

---

## Acceptance Criteria

### AC1: View Basket
**Given** I have items in my basket  
**When** I view the basket  
**Then** I see all products with quantities and prices  
**And** I see the total amount

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/baskets`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/basket/basket.component.ts`

---

## Definition of Done

- [ ] Get basket endpoint
- [ ] Frontend basket view
- [ ] Unit tests passing
