# Story 3.3: Delete Product

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to delete a product,  
So that I can remove discontinued items.

---

## Acceptance Criteria

### AC1: Delete Without Orders
**Given** I select a product with no associated orders  
**When** I delete  
**Then** the product is removed

### AC2: Prevent Deletion With Orders
**Given** I try to delete a product with orders  
**When** I attempt deletion  
**Then** I see an error

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/products/{id}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`

---

## Definition of Done

- [ ] Delete product endpoint
- [ ] Order check
- [ ] Unit tests passing
