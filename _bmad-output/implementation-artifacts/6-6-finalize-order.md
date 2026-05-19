# Story 6.6: Finalize Order

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to finalize an order,  
So that it cannot be modified further.

---

## Acceptance Criteria

### AC1: Finalize Order
**Given** I have a draft order  
**When** I finalize it  
**Then** the order status changes to confirmed  
**And** further modifications are prevented

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PATCH /api/v1/orders/{id}/status`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

---

## Definition of Done

- [ ] Status update endpoint
- [ ] Finalize UI
- [ ] Unit tests passing
