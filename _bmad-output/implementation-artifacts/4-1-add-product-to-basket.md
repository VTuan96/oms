# Story 4.1: Add Product to Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to add products to a basket,  
So that I can prepare an order.

---

## Acceptance Criteria

### AC1: Add to Basket
**Given** I select a product  
**When** I add it to the basket  
**Then** the product appears in my basket  
**And** quantity is tracked

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/baskets`
- Request: `{ "productId": "string", "variantId": "string" }`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/basket/basket.component.ts`

---

## Definition of Done

- [ ] Add to basket endpoint
- [ ] Frontend add functionality
- [ ] Unit tests passing
