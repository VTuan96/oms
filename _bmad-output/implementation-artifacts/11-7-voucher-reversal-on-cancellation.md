# Story 11.7: Voucher Reversal on Cancellation

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a system,  
I want to reverse voucher effects when orders are cancelled,  
So that vouchers can be reused and stock is restored.

---

## Acceptance Criteria

### AC1: Reverse on Cancellation
**Given** an order with applied vouchers is cancelled  
**When** the cancellation processes  
**Then** stock is restored for FREE_PRODUCT items  
**And** the VoucherApplication is removed  
**And** the voucher status is reset to ACTIVE

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Restore stock for free products
- Remove VoucherApplication
- Reset voucher status
- Create stock event

**Files:**
- `backend/spring-boot/src/main/java/com/oms/order/OrderService.java`

---

## Definition of Done

- [ ] Voucher reversal logic
- [ ] Stock restoration
- [ ] Unit tests passing
