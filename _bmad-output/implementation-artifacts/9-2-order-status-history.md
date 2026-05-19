# Story 9.2: Order Status History

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view an order's status history,  
So that I can track its progression.

---

## Acceptance Criteria

### AC1: Status History
**Given** an order has status changes  
**When** I view the order status history  
**Then** I see a log of all status events with timestamps

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders/{orderId}/history`

**Entity:**
- OrderStatusEvent (id, orderId, status, reason, createdAt)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderController.java`
- `backend/spring-boot/src/main/java/com/oms/order/OrderStatusEvent.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/history/`

---

## Definition of Done

- [ ] Status history endpoint
- [ ] OrderStatusEvent entity
- [ ] Frontend modal
- [ ] Unit tests passing
