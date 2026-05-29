# Story 6.2: Search Orders

**Epic:** 6 - Order Management  
**Status:** done  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-29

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
- `backend/spring-boot/src/main/java/com/oms/order/OrderSpecification.java`

---

## Definition of Done

- [x] Search endpoint
- [x] Frontend search
- [x] Unit tests passing

---

## Change History

| Date | Change | Details |
|---|---|---|
| 2026-05-29 | Bug fix — customer name search | Added `Customer` subquery in `OrderSpecification.withFilters()` — `customerName` param was being ignored. Fixed frontend search-by-customer to now filter orders by customer name via DB query. |
