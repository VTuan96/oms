# Story 10.3: Attributes JSON Map

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to store custom attributes on products,  
So that I can track additional product data.

---

## Acceptance Criteria

### AC1: Store Attributes
**Given** I am editing a product  
**When** I add attributes  
**Then** they are stored in a JSON map

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- Product.attributes (JSON column)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/Product.java`

---

## Definition of Done

- [ ] Attributes JSON field
- [ ] CRUD operations
- [ ] Unit tests passing
