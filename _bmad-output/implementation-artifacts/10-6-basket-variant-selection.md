# Story 10.6: Basket Variant Selection

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to select a specific power when adding to basket,  
So that I order the correct variant.

---

## Acceptance Criteria

### AC1: Select Variant
**Given** I add a CONTACT_LENS product to basket  
**When** I select a power variant  
**Then** the variant is associated with the basket item

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- BasketItem.variantId

**Files:**
- `backend/spring-boot/src/main/java/com/oms/basket/BasketItem.java`

### Frontend (Angular)

**Components:**
- Variant selector in product list

---

## Definition of Done

- [ ] Variant selection in basket
- [ ] Stock tracking per variant
- [ ] Unit tests passing
