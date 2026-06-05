# Story 6.6: Finalize Order

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to finalize (confirm, cancel, or return) an order,  
So that the order status progresses through its lifecycle.

---

## Acceptance Criteria

### AC1: Confirm Order
**Given** I view a DRAFT order  
**When** I click "Confirm Order"  
**Then** the order status changes to CONFIRMED  
**And** the order can no longer be edited  
**And** loyalty points are earned (points = `order.totalPrice`, both currentPoint and lifetimePoint increase)  
**And** `orderPointStatus` transitions from PENDING to EARNED  
**And** an `OrderStatusEvent` is recorded

### AC2: Cancel Order
**Given** I view a DRAFT or CONFIRMED order  
**When** I click "Cancel Order"  
**Then** the order status changes to CANCELLED  
**And** stock is restored for all line items  
**And** applied vouchers are reversed (VoucherApplication removed, voucher status reset to ACTIVE, FREE_PRODUCT stock restored)  
**And** earned points are reversed if the order was CONFIRMED (currentPoint reduced, lifetimePoint unchanged)  
**And** an `OrderStatusEvent` is recorded

### AC3: Return Order
**Given** I view a CONFIRMED order  
**When** I click "Return Order"  
**Then** the order status changes to RETURNED  
**And** stock is restored for all line items  
**And** applied vouchers are reversed  
**And** earned points are reversed (currentPoint reduced, lifetimePoint unchanged)  
**And** `orderPointStatus` transitions from EARNED to REVERSED  
**And** an `OrderStatusEvent` is recorded

### AC4: Invalid Status Transition
**Given** an order is in status CANCELLED or RETURNED  
**When** I try to change its status  
**Then** I see an error "Invalid status transition"  
**And** the status is not changed

### AC5: Confirmation Dialog
**Given** I click Confirm, Cancel, or Return  
**When** the confirmation dialog appears  
**Then** I see the action description and must confirm before the status changes

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PATCH /api/v1/orders/{id}/status`
- Request: `{ "status": "CONFIRMED|CANCELLED|RETURNED" }`
- Response: `ApiResponse<OrderResponse>`

**Implementation:**
- `OrderService.updateStatus()` handles all transitions with validation:
  - DRAFT → CONFIRMED (valid), DRAFT → CANCELLED (valid)
  - CONFIRMED → CANCELLED (valid), CONFIRMED → RETURNED (valid)
  - All other transitions → error
- CONFIRMED transition triggers: `LoyaltyService.earnPoints(order)` (Epic 14)
- CANCELLED/RETURNED triggers: `restoreStockOnCancellation(order)`, `VoucherService.reverseApplicationsForOrder(order)`, `LoyaltyService.reversePoints(order)` (if CONFIRMED)
- `OrderStatusEvent` recorded on every transition with: orderId, status, reason, createdAt
- All side effects (stock, vouchers, points) execute within the same `@Transactional` boundary

**Key Files:**
- `OrderController` — PATCH status endpoint
- `OrderService` — `updateStatus()` with transition validation and side effect orchestration
- `OrderStatusEvent` — entity for status audit trail

### Frontend (Angular)

**Components:**
- Action buttons on `OrderDetailComponent` conditional on status:
  - DRAFT: "Confirm Order" (green), "Cancel Order" (red)
  - CONFIRMED: "Return Order" (orange), "Cancel Order" (red)
  - CANCELLED/RETURNED: no actions
- Confirmation dialog before each action
- Loading spinner during status change
- Status badge updates after change

---

## Dependencies

### Preceded By
- 6-4-view-order-details, 6-5-update-order-line-items

### Followed By
- 9-2-order-status-history, 14-2-earn-points-on-confirmation, 14-3-reverse-points-on-return, 11-7-voucher-reversal-on-cancellation

---

## Definition of Done

- [ ] `PATCH /api/v1/orders/{id}/status` with transition validation
- [ ] DRAFT → CONFIRMED: points earned, OrderStatusEvent recorded
- [ ] CANCELLED/RETURNED: stock restored, vouchers reversed, points reversed
- [ ] Invalid transitions rejected with error
- [ ] Confirmation dialogs in frontend
- [ ] Action buttons conditional on order status
- [ ] Unit tests passing
