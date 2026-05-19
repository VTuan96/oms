# Story 9.1: Customer Order History API

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a system,  
I want to track customer orders,  
So that users can view order history.

---

## Acceptance Criteria

### AC1: Order History API
**Given** a customer has placed orders  
**When** GET /api/v1/customers/{id}/orders is called  
**Then** all orders for that customer are returned

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers/{customerId}/orders`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`

---

## Definition of Done

- [ ] Order history endpoint
- [ ] Unit tests passing
