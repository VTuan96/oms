# Story 3.2: Update Product

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to update product information,  
So that I can change prices, names, attributes, or optical parameters.

---

## Acceptance Criteria

### AC1: Update Product Details
**Given** I select a product to edit  
**When** I modify name, price, attributes, or metadata and save  
**Then** the product information is updated  
**And** I see a success message

### AC2: Update Contact Lens Optical Fields
**Given** I am editing a CONTACT_LENS product  
**When** I modify dia, gdia, or gdiaType values  
**Then** the fields are validated and saved

### AC3: Update Attributes and Metadata
**Given** I am editing a product  
**When** I modify the attributes JSON map or metadata JSON map  
**Then** the changes are persisted  
**And** packaging_color in metadata is stored as a hex color value

### AC4: Product Code Uniqueness on Update
**Given** product "A" has code "ABC-001" and product "B" has code "XYZ-002"  
**When** I try to update product B's code to "ABC-001"  
**Then** I see an error and the update is rejected

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PUT /api/v1/products/{id}`
- Request: `ProductRequest` (same fields as create)
- Response: `ApiResponse<ProductResponse>`

**Implementation:**
- Code uniqueness checked against other products (excluding current product)
- Attributes and metadata stored as JSON columns via Jackson
- dia/gdia/gdiaType only relevant for CONTACT_LENS type

**Key Files:**
- `ProductController` — PUT endpoint
- `ProductService` — update logic, code uniqueness check

### Frontend (Angular)

**Components:**
- `ProductFormComponent` — reused for edit mode, pre-populates form with existing product data
- Attributes editor: key-value JSON editor
- Metadata editor: key-value with color picker for `packaging_color`

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- None

---

## Definition of Done

- [ ] `PUT /api/v1/products/{id}` endpoint with validation
- [ ] Code uniqueness check on update
- [ ] Attributes and metadata JSON map update
- [ ] dia/gdia/gdiaType fields for CONTACT_LENS
- [ ] Frontend edit form with attribute/metadata editors
- [ ] Unit tests passing
