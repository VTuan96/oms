# Story 11.7: Voucher Reversal on Cancellation

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want to reverse all voucher effects when an order is cancelled or returned,  
So that vouchers can be reused and stock is restored.

---

## Acceptance Criteria

### AC1: Reverse on Cancellation
**Given** an order with applied vouchers is cancelled (DRAFT→CANCELLED or CONFIRMED→CANCELLED)  
**When** the cancellation processes  
**Then** for each FREE_PRODUCT voucher application:
  - Stock is restored for the free product/variant
  - A `ProductStockEvent` (source: VOUCHER_REVERSAL) is created
  - The `VoucherApplication` is deleted
  - The voucher status is reset to ACTIVE

### AC2: Reverse on Return
**Given** an order with applied vouchers is returned (CONFIRMED→RETURNED)  
**When** the return processes  
**Then** the same reversal logic as cancellation applies (stock restored, voucher reset)

### AC3: DISCOUNT Voucher Reset
**Given** an order has DISCOUNT vouchers applied  
**When** the order is cancelled or returned  
**Then** the `VoucherApplication` is deleted  
**And** the voucher status is reset to ACTIVE  
**And** no stock changes occur (discounts don't affect stock)

### AC4: All Side Effects in Same Transaction
**Given** voucher reversal is triggered  
**When** the reversal executes  
**Then** all stock restoration, VoucherApplication deletion, and voucher status reset happen within the same `@Transactional` boundary as the status change

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `VoucherService.reverseApplicationsForOrder(Order order)`:
  1. Query all `VoucherApplication` records linked to the order's line items
  2. For each application:
     - If FREE_PRODUCT: restore stock via `ProductVariant.quantity += freeProductQuantity` (CONTACT_LENS) or `Product.totalQuantity += freeProductQuantity` (ACCESSORIES), create `ProductStockEvent` (VOUCHER_REVERSAL)
     - Delete the `VoucherApplication` record
     - Reset the voucher status to ACTIVE
  3. Called from `OrderService.updateStatus()` in both CANCELLED and RETURNED branches

**Integration in OrderService.updateStatus():**
```java
if (newStatus == OrderStatus.CANCELLED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
    loyaltyService.reversePoints(order); // if CONFIRMED
} else if (newStatus == OrderStatus.RETURNED) {
    restoreStockOnCancellation(order);
    voucherService.reverseApplicationsForOrder(order);
    loyaltyService.reversePoints(order);
}
```

**Key Files:**
- `VoucherService` — `reverseApplicationsForOrder()` method
- `OrderService` — `updateStatus()` calls voucher reversal in CANCELLED/RETURNED branches

---

## Dependencies

### Preceded By
- 11-6-voucher-carry-through-to-orders, 6-6-finalize-order

### Followed By
- None

---

## Definition of Done

- [ ] `VoucherService.reverseApplicationsForOrder()` restores stock for FREE_PRODUCT vouchers
- [ ] VoucherApplication deleted on reversal
- [ ] Voucher status reset to ACTIVE
- [ ] ProductStockEvent (VOUCHER_REVERSAL) created per stock restoration
- [ ] Works for both CANCELLED and RETURNED status transitions
- [ ] All side effects in same transaction
- [ ] Unit tests passing
