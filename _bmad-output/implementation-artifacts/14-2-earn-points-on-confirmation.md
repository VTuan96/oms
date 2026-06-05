# Story 14.2: Earn Points on Order Confirmation

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a customer,  
I want to earn loyalty points when my order is confirmed,  
So that I accumulate rewards for future purchases.

---

## Acceptance Criteria

### AC1: Points Earned on Confirmation
**Given** an order transitions from DRAFT to CONFIRMED  
**When** the confirmation is saved  
**Then** points equal to `order.totalPrice` are earned  
**And** `customer.currentPoint` increases by that amount  
**And** `customer.lifetimePoint` increases by that amount  
**And** a `PointTransaction` (type=EARN, pointChange=+totalPrice, status=SUCCESS) is recorded

### AC2: Idempotent — No Double Earning
**Given** an order was already confirmed (orderPointStatus=EARNED)  
**When** confirmation is attempted again  
**Then** no points are earned — `LoyaltyService.earnPoints()` returns early

### AC3: OrderPointStatus Transitions
**Given** an order is created  
**When** the order is saved  
**Then** `orderPointStatus` is set to PENDING  
**And** when confirmed, it transitions to EARNED

### AC4: Same Transaction
**Given** point earning is triggered by order confirmation  
**When** the operation executes  
**Then** point earning and order status update happen within the same `@Transactional` boundary

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `LoyaltyService.earnPoints(Order order)` — `@Transactional` method:
  1. Idempotency guard: if `order.getOrderPointStatus() != PENDING`, return
  2. Load customer via `customerRepository.findByIdForUpdate()` (pessimistic lock)
  3. `customer.currentPoint += order.getTotalPrice()`
  4. `customer.lifetimePoint += order.getTotalPrice()`
  5. Save customer
  6. Create `PointTransaction`: type=EARN, pointChange=+totalPrice, balanceAfter=customer.currentPoint, status=SUCCESS, customerId, orderId
  7. Save PointTransaction
  8. `order.setOrderPointStatus(OrderPointStatus.EARNED)`, save order
- Wired into `OrderService.updateStatus()` — called in CONFIRMED branch after `orderRepository.save(order)`

**Integration in OrderService.updateStatus():**
```java
if (newStatus == OrderStatus.CONFIRMED) {
    loyaltyService.earnPoints(order);
}
```

**Key Files:**
- `LoyaltyService.java` in `com.oms.loyalty` — `earnPoints()` method
- `PointTransactionRepository.java` — `JpaRepository<PointTransaction, String>`
- `OrderService.java` — inject `LoyaltyService`, call in CONFIRMED branch
- `OrderService.createOrder()` — set `orderPointStatus = PENDING` on new orders

---

## Dependencies

### Preceded By
- 14-1-customer-point-fields-db, 6-6-finalize-order

### Followed By
- 14-3-reverse-points-on-return, 14-4-point-transaction-history

---

## Definition of Done

- [ ] `LoyaltyService.earnPoints()` with idempotency check
- [ ] Points added to both currentPoint and lifetimePoint
- [ ] PointTransaction (EARN) created
- [ ] orderPointStatus: PENDING → EARNED
- [ ] Wired into OrderService.updateStatus() CONFIRMED branch
- [ ] Pessimistic locking on customer row
- [ ] Unit tests passing
