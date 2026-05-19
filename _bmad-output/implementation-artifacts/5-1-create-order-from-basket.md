# Story 5.1: Create Order from Basket

**Epic:** 5 - Order Creation  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to create an order from my basket,  
So that I can finalize a customer's purchase.

---

## Acceptance Criteria

### AC1: Create Order
**Given** I have items in basket and select a customer  
**When** I create the order  
**Then** an order is created with basket items  
**And** stock levels are updated

### AC2: Stock Validation
**Given** I try to order out-of-stock items  
**When** I create the order  
**Then** I see an error and order is not created

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/baskets/convert`
- Request: `{ "customerId": "string", "note": "string" }`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketController.java`
- `backend/spring-boot/src/main/java/com/oms/basket/BasketService.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/basket/basket.component.ts`

---

## Definition of Done

- [ ] Convert basket to order
- [ ] Stock validation
- [ ] Unit tests passing
