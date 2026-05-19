# Story 14.3: Reverse Points on Order Return

Status: ready-for-dev

## Story

As a system,
I want points to be reversed when an order is returned,
so that customers don't keep points for returned purchases.

## Acceptance Criteria

1. **Given** an order with `orderPointStatus = EARNED`, **When** the order transitions to RETURNED, **Then** earned points are deducted from `currentPoint`, `lifetimePoint` remains unchanged, a `PointTransaction` (type=REVERSE) is recorded, and the original EARN transaction is marked REVERSED.
2. **Given** points were already reversed for an order, **When** reversal is attempted again, **Then** no duplicate reversal occurs — idempotent via `orderPointStatus` check.
3. Reversal executes within the same `@Transactional` boundary as `CONFIRMED → RETURNED` status change in `OrderService.updateStatus()`.
4. `LoyaltyService.reversePoints()` method encapsulates the reversal logic.
5. `PointTransaction` reversal record: `type=REVERSE`, `pointChange=-originalAmount`, `balanceAfter=customer.currentPoint (after)`, `status=SUCCESS`, `customerId`, `orderId`.
6. Original EARN `PointTransaction` `status` is updated to `REVERSED`.
7. `orderPointStatus` transitions from `EARNED` to `REVERSED`.

## Tasks / Subtasks

- [ ] Task 1: Implement `LoyaltyService.reversePoints()` (AC: #4, #5, #6)
  - [ ] 1.1 Check `order.getOrderPointStatus() != OrderPointStatus.EARNED` → return (idempotency guard)
  - [ ] 1.2 Find original EARN `PointTransaction` by `orderId` and type `EARN` with status `SUCCESS`
  - [ ] 1.3 If no original EARN found → throw `IllegalStateException`
  - [ ] 1.4 Load customer, deduct `originalAmount` from `currentPoint` only (NOT `lifetimePoint`)
  - [ ] 1.5 Save customer
  - [ ] 1.6 Create REVERSE `PointTransaction`: pointChange = `-originalAmount`, balanceAfter = new currentPoint
  - [ ] 1.7 Save REVERSE PointTransaction
  - [ ] 1.8 Mark original EARN transaction status = `REVERSED` and save
  - [ ] 1.9 Set `order.setOrderPointStatus(OrderPointStatus.REVERSED)` and save order
- [ ] Task 2: Wire into OrderService.updateStatus (AC: #3)
  - [ ] 2.1 In `updateStatus()` CONFIRMED→RETURNED branch: call `loyaltyService.reversePoints(order)`
  - [ ] 2.2 Place after `restoreStockOnCancellation(order)` and `voucherService.reverseApplicationsForOrder(order)` but within same transaction
- [ ] Task 3: Verify idempotency (AC: #2, #7)
  - [ ] 3.1 `orderPointStatus` gate prevents re-reversal if status is already REVERSED
  - [ ] 3.2 Status transition validation prevents RETURNED→RETURNED (only CONFIRMED→RETURNED is valid)

## Dev Notes

### Integration Point

The `OrderService.updateStatus()` method already handles `CONFIRMED → RETURNED` transitions. Add the `loyaltyService.reversePoints(order)` call in the RETURNED block, alongside the existing stock reversal and voucher reversal:

```java
if (newStatus == OrderStatus.CONFIRMED) {
    loyaltyService.earnPoints(order);
} else if (newStatus == OrderStatus.CANCELLED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
} else if (newStatus == OrderStatus.RETURNED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
    loyaltyService.reversePoints(order);
}
```

### Key Design Decision — lifetimePoint Persistence

Per FR57: `lifetimePoint` never decreases. Only `currentPoint` is reduced. This means:
- Customer earns 1000 points → `currentPoint=1000`, `lifetimePoint=1000`
- Order returned → `currentPoint=0`, `lifetimePoint=1000` (unchanged)

This preserves the lifetime earning metric while revoking available points.

### Finding Original EARN Transaction

Query by `orderId` + `type=EARN` + `status=SUCCESS`:

```java
Optional<PointTransaction> originalEarn = pointTransactionRepository
    .findByOrderIdAndTypeAndStatus(order.getId(), PointTransactionType.EARN, PointTransactionStatus.SUCCESS);
```

Add this method to `PointTransactionRepository`.

### Architecture Compliance

- `lifetimePoint` is immutable downward — never decremented
- `currentPoint` is the spendable balance — reduced on reversal and deduction
- All point mutations happen within `OrderService.updateStatus()` `@Transactional` boundary
- Status transition validation already exists in `updateStatus()` — no duplicate transition possible
- Two-layer idempotency: status gate + `orderPointStatus` gate

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../order/OrderService.java` | ADD `loyaltyService.reversePoints(order)` in RETURNED transition |
| `backend/.../loyalty/LoyaltyService.java` | ADD `reversePoints()` method |
| `backend/.../loyalty/PointTransactionRepository.java` | ADD `findByOrderIdAndTypeAndStatus()` query method |

### References

- [Source: _bmad-output/planning-artifacts/architecture.md#Loyalty Point System] — state machine: PENDING → EARNED → REVERSED
- [Source: _bmad-output/planning-artifacts/epics.md#FR58]
- [Source: backend/.../order/OrderService.java#updateStatus()] — existing transition handler (line ~330)
- [Source: Story 14.2] — `earnPoints()` implementation that this story reverses

## Dev Agent Record

### Agent Model Used

{{agent_model_name_version}}

### Debug Log References

### Completion Notes List

### File List
