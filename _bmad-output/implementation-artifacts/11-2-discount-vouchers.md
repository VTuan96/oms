# Story 11.2: Discount Vouchers

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to apply discount vouchers to basket items,  
So that customers get price reductions.

---

## Acceptance Criteria

### AC1: Apply Discount
**Given** I have a DISCOUNT voucher  
**When** I apply it to a basket item  
**Then** the item price is reduced

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- VoucherType: DISCOUNT
- DiscountType: FIXED, PERCENTAGE

**Files:**
- `backend/spring-boot/src/main/java/com/oms/voucher/Voucher.java`

---

## Definition of Done

- [ ] DISCOUNT voucher type
- [ ] Discount calculation
- [ ] Unit tests passing
