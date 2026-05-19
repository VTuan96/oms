# Story 3.1: Add New Product

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to add a new product,  
So that I can offer it for sale.

---

## Acceptance Criteria

### AC1: Create Product
**Given** I am on the product management screen  
**When** I enter valid product details (name, code, price, stock) and save  
**Then** the product is added to the database  
**And** I see a success message

### AC2: Prevent Duplicate Code
**Given** I enter a duplicate product code  
**When** I save  
**Then** I see an error and product is not saved

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/products`
- Request: `ProductRequest`
- Response: `ProductResponse`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`
- `backend/spring-boot/src/main/java/com/oms/product/ProductService.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/products/product-form/product-form.component.ts`

---

## Definition of Done

- [ ] Create product endpoint
- [ ] Frontend form
- [ ] Code uniqueness validation
- [ ] Unit tests passing
