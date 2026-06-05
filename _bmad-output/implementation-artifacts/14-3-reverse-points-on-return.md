# Story 14.3: Reverse Points on Order Return

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want to reverse earned points when a confirmed order is returned,  
So that customers don't keep points for returned purchases.

---

## Acceptance Criteria

### AC1: Points Reversed on Return
**Given** an order with orderPointStatus=EARNED transitions to RETURNED  
**When** the return is processed  
**Then** the original earned points are deducted from `customer.currentPoint` only  
**And** `customer.lifetimePoint` remains unchanged (per FR57: lifetimePoint never decreases)  
**And** a `PointTransaction` (type=REVERSE, pointChange=-originalAmount, status=SUCCESS) is recorded  
**And** the original EARN `PointTransaction` status is updated to REVERSED

### AC2: Idempotent — No Double Reversal
**Given** points were already reversed for an order (orderPointStatus=REVERSED)  
**When** reversal is attempted again  
**Then** no duplicate reversal occurs — `LoyaltyService.reversePoints()` returns early

### AC3: Same Transaction
**Given** reversal is triggered by order status change  
**When** the operation executes  
**Then** point reversal, stock restoration, and voucher reversal happen within the same `@Transactional` boundary

### AC4: Lifetime Point Persistence
**Given** a customer earned 1000 points and the order is returned  
**When** reversal completes  
**Then** `currentPoint` decreases by 1000  
**And** `lifetimePoint` stays at 1000 (never decreases)

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `LoyaltyService.reversePoints(Order order)` — `@Transactional` method:
  1. Idempotency guard: if `order.getOrderPointStatus() != EARNED`, return
  2. Find original EARN `PointTransaction` by orderId + type=EARN + status=SUCCESS
  3. If not found → throw `IllegalStateException`
  4. Load customer via `customerRepository.findByIdForUpdate()`
  5. `customer.currentPoint -= originalAmount` (NOT lifetimePoint)
  6. Save customer
  7. Create REVERSE PointTransaction: pointChange=-originalAmount, balanceAfter=currentPoint
  8. Mark original EARN transaction status = REVERSED, save
  9. `order.setOrderPointStatus(OrderPointStatus.REVERSED)`, save order
- Wired into `OrderService.updateStatus()` — called in RETURNED branch

**Integration in OrderService.updateStatus():**
```java
} else if (newStatus == OrderStatus.RETURNED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
    loyaltyService.reversePoints(order);
}
```

**Key Files:**
- `LoyaltyService.java` — `reversePoints()` method
- `PointTransactionRepository.java` — add `findByOrderIdAndTypeAndStatus()` query
- `OrderService.java` — inject and call in RETURNED branch

---

## Dependencies

### Preceded By
- 14-2-earn-points-on-confirmation, 6-6-finalize-order

### Followed By
- None

---

## Definition of Done

- [ ] `LoyaltyService.reversePoints()` with idempotency check
- [ ] Only currentPoint decreased, lifetimePoint unchanged
- [ ] Original EARN transaction marked REVERSED
- [ ] REVERSE PointTransaction created
- [ ] orderPointStatus: EARNED → REVERSED
- [ ] Wired into OrderService RETURNED branch
- [ ] Unit tests passing
