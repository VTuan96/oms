# Story 10.5: DIA, GDIA, GDIA_TYPE Fields

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to set CONTACT_LENS-specific fields,  
So that I can track optical parameters.

---

## Acceptance Criteria

### AC1: Set Optical Fields
**Given** I am editing a CONTACT_LENS product  
**When** I set dia, gdia, and gdia_type values  
**Then** they are validated and stored

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- Product.dia (BigDecimal)
- Product.gdia (BigDecimal)
- Product.gdiaType (GDiaType enum)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/Product.java`
- `backend/spring-boot/src/main/java/com/oms/product/GDiaType.java`

---

## Definition of Done

- [ ] DIA, GDIA fields
- [ ] GDiaType enum
- [ ] Validation
- [ ] Unit tests passing
