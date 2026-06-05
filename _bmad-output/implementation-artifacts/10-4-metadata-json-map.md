# Story 10.4: Metadata JSON Map

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to store product metadata like packaging color,  
So that I can track visual and supplementary product characteristics.

---

## Acceptance Criteria

### AC1: Store Metadata
**Given** I am creating or editing a product  
**When** I set metadata key-value pairs  
**Then** they are saved as a JSON map in the product's `metadata` column

### AC2: Packaging Color with Color Picker
**Given** I am editing a product's metadata  
**When** I set the `packaging_color` key  
**Then** I can use a color picker to select a hex color value  
**And** the value is stored as a hex string (e.g., "#FF5733")

### AC3: Retrieve Metadata
**Given** a product has metadata stored  
**When** the product is queried via API  
**Then** the metadata JSON map is returned in the response

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- `Product.metadata` — JSON column (stored as TEXT/JSON, mapped via Jackson)
- Same pattern as `attributes` column

**Implementation:**
- Jackson `ObjectMapper` serializes/deserializes `Map<String, Object>` to JSON string
- `packaging_color` is a standard metadata key with hex color value
- No validation on metadata keys — free-form JSON

**Key Files:**
- `Product.java` — `metadata` field with Jackson annotations
- `ProductRequest` / `ProductResponse` — include `Map<String, Object> metadata`

### Frontend (Angular)

**Components:**
- Dynamic key-value editor (same pattern as attributes)
- Special handling for `packaging_color` key: shows HTML5 color picker input
- Color preview swatch next to the picker

---

## Dependencies

### Preceded By
- 10-3-attributes-json-map

### Followed By
- None

---

## Definition of Done

- [ ] `Product.metadata` JSON column
- [ ] Color picker for `packaging_color` key
- [ ] Hex color value storage
- [ ] Frontend key-value editor with color picker
- [ ] Unit tests passing
