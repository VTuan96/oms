# Story 11.3: Free Product Vouchers

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to apply FREE_PRODUCT vouchers,  
So that customers receive free items.

---

## Acceptance Criteria

### AC1: Apply Free Product
**Given** I have a FREE_PRODUCT voucher  
**When** I apply it to the basket  
**Then** a zero-price basket item is added

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- VoucherType: FREE_PRODUCT
- GiftCategory: CONTACT_LENS, ACCESSORIES

**Files:**
- `backend/spring-boot/src/main/java/com/oms/voucher/Voucher.java`

---

## Definition of Done

- [ ] FREE_PRODUCT voucher type
- [ ] Free product handling
- [ ] Unit tests passing
