# Story 10.3: Attributes JSON Map

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to store custom key-value attributes on products,  
So that I can track additional product data beyond the standard fields.

---

## Acceptance Criteria

### AC1: Store Attributes
**Given** I am creating or editing a product  
**When** I add key-value attribute pairs  
**Then** they are saved as a JSON map in the product's `attributes` column

### AC2: Retrieve Attributes
**Given** a product has attributes stored  
**When** the product is queried via API  
**Then** the attributes JSON map is returned in the response

### AC3: Update Attributes
**Given** a product has existing attributes  
**When** I modify the attributes and save  
**Then** the entire JSON map is replaced with the new values

### AC4: Attributes Editor in UI
**Given** I am on the product form  
**When** I interact with the attributes section  
**Then** I can add, edit, and remove key-value pairs dynamically

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- `Product.attributes` — JSON column (stored as TEXT/JSON in database, mapped via Jackson)

**Implementation:**
- Jackson `ObjectMapper` serializes/deserializes `Map<String, Object>` to JSON string
- Stored as `TEXT` column in MySQL, parsed on read
- Included in `ProductRequest` and `ProductResponse` DTOs
- No schema validation — any key-value pairs accepted

**Key Files:**
- `Product.java` — `attributes` field with Jackson annotations for JSON mapping
- `ProductRequest` / `ProductResponse` — include `Map<String, Object> attributes`

### Frontend (Angular)

**Components:**
- Dynamic key-value editor in `ProductFormComponent`
- "Add Attribute" button to add new row
- Each row: key input + value input + remove button
- Handles nested objects and arrays in values

---

## Dependencies

### Preceded By
- 10-1-product-type-field

### Followed By
- None

---

## Definition of Done

- [ ] `Product.attributes` JSON column
- [ ] CRUD operations for attributes
- [ ] Jackson serialization/deserialization
- [ ] Frontend dynamic key-value editor
- [ ] Unit tests passing
