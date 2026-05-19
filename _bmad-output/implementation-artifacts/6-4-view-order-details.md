# Story 6.4: View Order Details

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view order details,  
So that I can see line items and customer info.

---

## Acceptance Criteria

### AC1: View Details
**Given** I select an order  
**When** I view details  
**Then** I see all line items with product names and prices  
**And** I see order totals and customer information

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders/{id}`
- `GET /api/v1/orders/{orderId}/items`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/orders/order-detail/order-detail.component.ts`

---

## Definition of Done

- [ ] Order detail endpoint
- [ ] Frontend detail view
- [ ] Unit tests passing
