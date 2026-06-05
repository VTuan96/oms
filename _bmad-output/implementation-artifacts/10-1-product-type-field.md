# Story 10.1: Product Type Field

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to classify products by type,  
So that the system can handle different product categories with appropriate fields and behavior.

---

## Acceptance Criteria

### AC1: Product Type Selection
**Given** I am creating or editing a product  
**When** I select the type (CONTACT_LENS or ACCESSORIES)  
**Then** the type is saved on the product  
**And** the UI form adapts to show relevant fields

### AC2: Contact Lens Form Adaptation
**Given** I select CONTACT_LENS type  
**When** the form updates  
**Then** I see variant/power configuration section and optical fields (dia, gdia, gdiaType)  
**And** the direct quantity field is hidden

### AC3: Accessories Form Adaptation
**Given** I select ACCESSORIES type  
**When** the form updates  
**Then** I see a direct `totalQuantity` field  
**And** the variant/power section and optical fields are hidden

### AC4: Type Stored as String
**Given** a product is saved with type CONTACT_LENS  
**When** the product is queried via API  
**Then** the type is returned as the string "CONTACT_LENS" (not ordinal)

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

**Entity:**
- `Product.type` — `@Enumerated(EnumType.STRING)` column, not nullable

**Implementation:**
- Type field required on product creation
- Type determines which fields are relevant: CONTACT_LENS uses variants + dia/gdia/gdiaType, ACCESSORIES uses totalQuantity
- Serialized as string in JSON responses and database

**Key Files:**
- `ProductType` enum in `com.oms.product` package
- `Product.java` — `type` field with `@Enumerated(EnumType.STRING)`

### Frontend (Angular)

**Components:**
- Product form type selector (dropdown or radio buttons)
- Conditional form sections based on type selection
- Angular `@if` / `@switch` directives to show/hide type-specific fields

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- 10-2-product-variants-for-contact-lens, 10-3-attributes-json-map, 10-4-metadata-json-map, 10-5-dia-gdia-gdia-type-fields

---

## Definition of Done

- [ ] `ProductType` enum with CONTACT_LENS and ACCESSORIES
- [ ] Type field on Product entity with `@Enumerated(EnumType.STRING)`
- [ ] Form adapts based on type selection
- [ ] Unit tests passing
