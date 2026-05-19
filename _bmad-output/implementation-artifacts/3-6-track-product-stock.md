# Story 3.6: Track Product Stock

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to see current stock levels,  
So that I can manage inventory.

---

## Acceptance Criteria

### AC1: View Stock Levels
**Given** I view the product list  
**When** I look at stock columns  
**Then** I see accurate current stock quantities

### AC2: Adjust Stock
**Given** I need to adjust stock  
**When** I use the stock adjustment feature  
**Then** the stock is updated

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/products` - includes stock in response
- `PATCH /api/v1/products/{id}/stock` - adjust stock

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/products/product-list/product-list.component.ts`

---

## Definition of Done

- [ ] Stock display in product list
- [ ] Stock adjustment endpoint
- [ ] Unit tests passing
