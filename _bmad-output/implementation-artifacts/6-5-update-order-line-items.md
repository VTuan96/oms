# Story 6.5: Update Order Line Items

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to update order quantities,  
So that I can correct mistakes.

---

## Acceptance Criteria

### AC1: Update Quantity
**Given** I view an order's line items  
**When** I update a quantity and save  
**Then** the order totals are recalculated  
**And** stock levels are adjusted

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PATCH /api/v1/orders/{orderId}/items/{itemId}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

---

## Definition of Done

- [ ] Update item endpoint
- [ ] Frontend quantity edit
- [ ] Unit tests passing
