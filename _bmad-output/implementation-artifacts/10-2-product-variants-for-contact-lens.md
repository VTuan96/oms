# Story 10.2: Product Variants for Contact Lens

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to define variants for CONTACT_LENS products,  
So that each power has its own stock quantity.

---

## Acceptance Criteria

### AC1: Create Variants
**Given** I create a CONTACT_LENS product  
**When** I define variants  
**Then** variants are created for power values 0-8 in 0.5 increments

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- ProductVariant (id, productId, power, quantity)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductVariant.java`
- `backend/spring-boot/src/main/java/com/oms/product/ProductVariantRepository.java`

---

## Definition of Done

- [ ] ProductVariant entity
- [ ] Variant creation on product save
- [ ] Unit tests passing
