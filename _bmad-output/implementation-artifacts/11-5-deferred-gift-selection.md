# Story 11.5: Deferred Gift Selection

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to select the gift product at basket time,  
So that customers can choose their free product.

---

## Acceptance Criteria

### AC1: Select Gift
**Given** a FREE_PRODUCT voucher has no pre-set product  
**When** I apply it to the basket  
**Then** I can select a product from the gift category

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Gift category: CONTACT_LENS or ACCESSORIES
- Variant selection for CONTACT_LENS

**Files:**
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherService.java`

---

## Definition of Done

- [ ] Gift selection at basket time
- [ ] Variant selection
- [ ] Unit tests passing
