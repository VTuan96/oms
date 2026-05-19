# Story 6.3: Filter Orders by Date

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to filter orders by date range,  
So that I can see orders from specific periods.

---

## Acceptance Criteria

### AC1: Date Filter
**Given** I select a date range  
**When** I apply the filter  
**Then** only orders in that range are displayed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders?from={date}&to={date}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`

---

## Definition of Done

- [ ] Date filter endpoint
- [ ] Frontend date picker
- [ ] Unit tests passing
