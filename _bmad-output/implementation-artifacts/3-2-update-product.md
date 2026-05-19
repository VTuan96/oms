# Story 3.2: Update Product

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to update product information,  
So that I can change prices or stock levels.

---

## Acceptance Criteria

### AC1: Update Product
**Given** I select a product to edit  
**When** I modify details and save  
**Then** the product information is updated

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PUT /api/v1/products/{id}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/products/product-form/product-form.component.ts`

---

## Definition of Done

- [ ] Update product endpoint
- [ ] Edit form
- [ ] Unit tests passing
