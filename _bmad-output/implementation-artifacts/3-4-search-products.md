# Story 3.4: Search Products

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to search products by name or code,  
So that I can quickly find specific products.

---

## Acceptance Criteria

### AC1: Search Products
**Given** I enter a search term  
**When** I search  
**Then** matching products are displayed  
**And** results are sorted by name

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products?name={term}&code={term}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/products/product-list/product-list.component.ts`

---

## Definition of Done

- [ ] Search endpoint
- [ ] Frontend search
- [ ] Unit tests passing
