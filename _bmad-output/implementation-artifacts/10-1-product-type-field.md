# Story 10.1: Product Type Field

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to classify products by type,  
So that the system can handle different product categories.

---

## Acceptance Criteria

### AC1: Product Type
**Given** I am creating a product  
**When** I select the type (CONTACT_LENS or ACCESSORIES)  
**Then** the UI adapts to show relevant fields

---

## Technical Requirements

### Backend (Spring Boot)

**Enum:**
```java
public enum ProductType {
    CONTACT_LENS,
    ACCESSORIES
}
```

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductType.java`
- `backend/spring-boot/src/main/java/com/oms/product/Product.java`

---

## Definition of Done

- [ ] ProductType enum
- [ ] Type field in Product entity
- [ ] Unit tests passing
