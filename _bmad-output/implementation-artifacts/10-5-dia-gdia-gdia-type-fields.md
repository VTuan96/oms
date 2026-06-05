# Story 10.5: DIA, GDIA, GDIA_TYPE Fields

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to set CONTACT_LENS-specific optical parameter fields,  
So that I can track diameter and geometric diameter specifications.

---

## Acceptance Criteria

### AC1: Set Optical Fields
**Given** I am editing a CONTACT_LENS product  
**When** I enter dia, gdia, and gdiaType values  
**Then** they are validated and saved on the product

### AC2: Fields Hidden for Accessories
**Given** I am editing an ACCESSORIES product  
**When** the form loads  
**Then** dia, gdia, and gdiaType fields are not displayed

### AC3: Fields Included in XLSX Import/Export
**Given** I import or export inventory data for CONTACT_LENS products  
**When** the operation processes  
**Then** dia, gdia, and gdiaType values are included in the product data

### AC4: Fields Used in Filters
**Given** I am on the product list screen  
**When** I search or filter products  
**Then** dia and gdia values can be used as filter criteria

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- `Product.dia` — `BigDecimal`, nullable (only for CONTACT_LENS)
- `Product.gdia` — `BigDecimal`, nullable (only for CONTACT_LENS)
- `Product.gdiaType` — enum `GDiaType`, nullable, `@Enumerated(EnumType.STRING)` (only for CONTACT_LENS)

**Enum:**
```java
public enum GDiaType {
    // values per business requirements for geometric diameter type classification
}
```

**Implementation:**
- Fields stored on `Product` entity, set only for CONTACT_LENS type
- Included in `ProductRequest` and `ProductResponse` DTOs
- Used in `ProductSpecification` for filtering
- Included in XLSX import column mapping and export output

**Key Files:**
- `Product.java` — dia, gdia, gdiaType fields
- `GDiaType` enum in `com.oms.product` package
- `ProductSpecification` — filter predicates for dia/gdia
- `XlsxParserService` — read/write dia/gdia/gdiaType in XLSX columns

### Frontend (Angular)

**Components:**
- Dia, gdia inputs (number fields) and gdiaType dropdown in `ProductFormComponent`
- Only visible when type=CONTACT_LENS
- Used in product list filter options

---

## Dependencies

### Preceded By
- 10-1-product-type-field

### Followed By
- 8-1-xlsx-import, 8-2-xlsx-export, 3-4-search-products

---

## Definition of Done

- [ ] dia, gdia fields on Product entity (BigDecimal)
- [ ] GDiaType enum
- [ ] Fields visible only for CONTACT_LENS products
- [ ] Included in XLSX import/export
- [ ] Used in product search/filter
- [ ] Unit tests passing
