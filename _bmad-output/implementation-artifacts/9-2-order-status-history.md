# Story 9.2: Order Status History

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view an order's status change history,  
So that I can track its progression through the fulfillment lifecycle.

---

## Acceptance Criteria

### AC1: View Status History
**Given** an order has undergone status changes (e.g., DRAFT → CONFIRMED → CANCELLED)  
**When** I click "View Status History" on the order detail screen  
**Then** I see a chronological log of all status events with: new status, reason (if provided), timestamp

### AC2: Status Event on Every Transition
**Given** an order status changes via `PATCH /api/v1/orders/{id}/status`  
**When** the status update is saved  
**Then** an `OrderStatusEvent` record is created with: orderId, status (the new status), reason, createdAt

### AC3: Navigate to Order from History
**Given** I am viewing order status history  
**When** I click on a history entry  
**Then** I can navigate back to the order detail view

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders/{orderId}/history`
- Response: `ApiResponse<List<OrderStatusEventResponse>>`

**Entities:**
- `OrderStatusEvent` — id (CHAR(36) UUID), orderId (String FK), status (enum `OrderStatus`), reason (String, nullable), createdAt (TIMESTAMP)

**Implementation:**
- `OrderStatusEvent` created inside `OrderService.updateStatus()` on every successful status transition
- Query by orderId, sorted by createdAt descending (most recent first)
- Status enum: DRAFT, CONFIRMED, CANCELLED, RETURNED

**Key Files:**
- `OrderController` — `GET /{id}/history` endpoint
- `OrderService` — `getStatusHistory()` method; `updateStatus()` creates events
- `OrderStatusEvent` entity in `com.oms.order` package
- `OrderStatusEventRepository` — `findByOrderIdOrderByCreatedAtDesc()` query

### Frontend (Angular)

**Components:**
- `OrderStatusHistoryComponent` — modal/dialog showing status event timeline
- Table with columns: status (badge), reason, timestamp
- Triggered from "View Status History" button on `OrderDetailComponent`

---

## Dependencies

### Preceded By
- 6-4-view-order-details, 6-6-finalize-order

### Followed By
- None

---

## Definition of Done

- [ ] `OrderStatusEvent` created on every status transition
- [ ] `GET /api/v1/orders/{id}/history` returns event list
- [ ] Sorted by timestamp descending
- [ ] Frontend status history modal
- [ ] Unit tests passing
