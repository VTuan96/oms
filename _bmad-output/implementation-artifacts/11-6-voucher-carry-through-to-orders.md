# Story 11.6: Voucher Carry-Through to Orders

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a system,  
I want voucher applications to persist in orders,  
So that discount history is maintained.

---

## Acceptance Criteria

### AC1: Carry to Order
**Given** a basket has applied vouchers  
**When** an order is created from the basket  
**Then** VoucherApplication data is visible in order details

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Copy VoucherApplication to CartItem on order creation
- Include in OrderDetailResponse

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketService.java`

---

## Definition of Done

- [ ] Voucher carry-through
- [ ] Order detail includes vouchers
- [ ] Unit tests passing
