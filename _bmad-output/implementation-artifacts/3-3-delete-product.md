# Story 3.3: Delete Product

**Epic:** 3 - Product Management  
**Status:** done  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-06

---

## Story Statement

As a user,  
I want to delete a product,  
So that I can remove discontinued items.

---

## Acceptance Criteria

### AC1: Delete Without Orders
**Given** I select a product with no associated orders or basket items  
**When** I delete the product  
**Then** the product and its variants are removed from the database  
**And** I see a success message

### AC2: Prevent Deletion With Orders
**Given** I try to delete a product that has been ordered  
**When** I attempt deletion  
**Then** I see an error "Cannot delete product with existing orders"  
**And** the product is not deleted

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/products/{id}` — returns 204 No Content

**Implementation:**
- Check for associated orders via order line item count before deletion
- Return 409 Conflict if orders exist
- Cascade delete associated `ProductVariant` records

**Key Files:**
- `ProductController` — DELETE endpoint
- `ProductService` — deletion logic with order existence check

### Frontend (Angular)

**Implementation:**
- Delete confirmation dialog
- Error handling for products with orders

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- None

---

## Definition of Done

- [x] `DELETE /api/v1/products/{id}` endpoint
- [x] Order existence check prevents deletion
- [x] Cascade delete of ProductVariant records
- [x] Confirmation dialog in frontend
- [x] Unit tests passing
