# Story 6.2: Search Orders

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to search orders by ID or customer name,  
So that I can find specific orders.

---

## Acceptance Criteria

### AC1: Search Orders
**Given** I enter a search term  
**When** I search  
**Then** matching orders are displayed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders?customerName={term}&orderId={term}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

---

## Definition of Done

- [ ] Search endpoint
- [ ] Frontend search
- [ ] Unit tests passing
