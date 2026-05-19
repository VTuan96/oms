# Story 6.1: View Orders

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view all orders,  
So that I can see order history.

---

## Acceptance Criteria

### AC1: View Orders
**Given** I am on the orders screen  
**When** I view orders  
**Then** I see orders with customer name, date, total, status  
**And** results are paginated

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/orders/order-list/order-list.component.ts`

---

## Definition of Done

- [ ] List orders endpoint
- [ ] Frontend order list
- [ ] Unit tests passing
