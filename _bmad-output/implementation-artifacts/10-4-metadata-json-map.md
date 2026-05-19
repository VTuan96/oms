# Story 10.4: Metadata JSON Map

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to store metadata like packaging color,  
So that I can track visual product characteristics.

---

## Acceptance Criteria

### AC1: Store Metadata
**Given** I am editing a product  
**When** I set packaging_color metadata  
**Then** it is stored as a hex color value

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- Product.metadata (JSON column)

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/Product.java`

### Frontend (Angular)

**Components:**
- Color picker for packaging_color

---

## Definition of Done

- [ ] Metadata JSON field
- [ ] Color picker UI
- [ ] Unit tests passing
