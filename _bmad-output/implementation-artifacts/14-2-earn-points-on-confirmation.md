# Story 14.2: Earn Points on Order Confirmation

Status: ready-for-dev

## Story

As a customer,
I want to earn points when my order is confirmed,
so that I accumulate loyalty rewards.

## Acceptance Criteria

1. **Given** an order in DRAFT status, **When** the order transitions to CONFIRMED, **Then** points equal to `order.totalPrice` are earned, `currentPoint` is increased, `lifetimePoint` is increased, and a `PointTransaction` (type=EARN) is recorded.
2. **Given** an order was already confirmed (CONFIRMED), **When** confirmation is attempted again, **Then** points are NOT earned again — idempotent via `orderPointStatus` check.
3. The `orderPointStatus` transitions from `PENDING` (set on order creation) to `EARNED` when points are successfully granted.
4. Point earning executes within the same `@Transactional` boundary as the `DRAFT → CONFIRMED` status change.
5. `LoyaltyService.earnPoints()` method encapsulates the point-earning logic.
6. `PointTransaction` records: `type=EARN`, `pointChange=+order.totalPrice`, `balanceAfter=customer.currentPoint (after)`, `status=SUCCESS`, `customerId`, `orderId`.
7. `OrderPointStatus` is set to `PENDING` when an order is initially created in `OrderService.createOrder()`.

## Tasks / Subtasks

- [ ] Task 1: Create `LoyaltyService` (AC: #5)
  - [ ] 1.1 Create `com.oms.loyalty.LoyaltyService` class with `@Service` and constructor injection
  - [ ] 1.2 Inject `CustomerRepository`, `OrderRepository`, `PointTransactionRepository`
  - [ ] 1.3 Implement `earnPoints(Order order)` method with `@Transactional`
- [ ] Task 2: Implement point-earning logic (AC: #1, #2, #6)
  - [ ] 2.1 Check `order.getOrderPointStatus() != PENDING` → return (idempotency guard)
  - [ ] 2.2 Load customer, increment `currentPoint` and `lifetimePoint` by `order.getTotalPrice()`
  - [ ] 2.3 Save customer
  - [ ] 2.4 Create `PointTransaction`: type=EARN, pointChange=+totalPrice, balanceAfter=currentPoint, status=SUCCESS
  - [ ] 2.5 Save PointTransaction
  - [ ] 2.6 Set `order.setOrderPointStatus(OrderPointStatus.EARNED)` and save order
- [ ] Task 3: Wire into OrderService.updateStatus (AC: #4)
  - [ ] 3.1 Inject `LoyaltyService` into `OrderService`
  - [ ] 3.2 In `updateStatus()` DRAFT→CONFIRMED branch: call `loyaltyService.earnPoints(order)` after status update
  - [ ] 3.3 Ensure all point operations happen within the existing `@Transactional` on `updateStatus()`
- [ ] Task 4: Set PENDING on order creation (AC: #7)
  - [ ] 4.1 In `OrderService.createOrder()`, set `order.setOrderPointStatus(OrderPointStatus.PENDING)` on the new order before save
- [ ] Task 5: Create `PointTransactionRepository` (AC: #6)
  - [ ] 5.1 Create interface extending `JpaRepository<PointTransaction, String>`
  - [ ] 5.2 Add `Page<PointTransaction> findByCustomerIdOrderByCreatedAtDesc(String customerId, Pageable pageable)` (used later in story 14.4)
- [ ] Task 6: Verify idempotency (AC: #2, #3)
  - [ ] 6.1 Confirm that re-invoking DRAFT→CONFIRMED (already CONFIRMED order) triggers `IllegalArgumentException: Invalid status transition` from existing validation
  - [ ] 6.2 Confirm `orderPointStatus` gate prevents double-earning if status transition is somehow replayed

## Dev Notes

### Integration Point — Critical

The `OrderService.updateStatus()` method at line ~330 already handles `DRAFT → CONFIRMED` transitions. The key change is adding `loyaltyService.earnPoints(order)` in the CONFIRMED block, AFTER `orderRepository.save(order)` but within the same transaction:

```java
if (newStatus == OrderStatus.CONFIRMED) {
    loyaltyService.earnPoints(order);
} else if (newStatus == OrderStatus.CANCELLED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
}
```

### Architecture Compliance

- All entities follow UUID String PK + `@PrePersist` pattern
- Loose FK references — `PointTransaction.customerId` and `PointTransaction.orderId` are plain `String` columns
- `@Enumerated(EnumType.STRING)` for all enums
- Integer arithmetic only — `currentPoint`, `lifetimePoint`, `pointChange` are `int`
- `@Service` + constructor injection (no `@Autowired` on fields)
- Standard API response patterns: `ApiResponse<T>` / `PagedResponse<T>`

### State Machine

```
Order Creation:         orderPointStatus = PENDING
DRAFT → CONFIRMED:      orderPointStatus = EARNED  (points granted)
CONFIRMED → RETURNED:   orderPointStatus = REVERSED (points revoked — story 14.3)
```

### Idempotency Design

Two layers of protection:
1. **Status transition gate**: `OrderService.updateStatus()` enforces valid transitions. DRAFT→CONFIRMED can only happen once.
2. **Point status gate**: `LoyaltyService.earnPoints()` checks `orderPointStatus != PENDING` and returns early. Even if somehow called twice, no double-earning.

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../order/OrderService.java` | ADD `LoyaltyService` injection; call `earnPoints()` in CONFIRMED transition; set `PENDING` in `createOrder()` |
| `backend/.../customer/Customer.java` | Already modified in 14.1 |

### Files Being Created

| File | Package |
|------|---------|
| `LoyaltyService.java` | `com.oms.loyalty` |
| `PointTransactionRepository.java` | `com.oms.loyalty` |

### References

- [Source: _bmad-output/planning-artifacts/architecture.md#Loyalty Point System] — full design spec
- [Source: _bmad-output/planning-artifacts/epics.md#FR56]
- [Source: backend/.../order/OrderService.java#updateStatus()] — existing status transition handler
- [Source: backend/.../voucher/VoucherService.java#reverseApplicationsForOrder()] — example of cross-domain service integration in `updateStatus()`

## Dev Agent Record

### Agent Model Used

{{agent_model_name_version}}

### Debug Log References

### Completion Notes List

### File List
