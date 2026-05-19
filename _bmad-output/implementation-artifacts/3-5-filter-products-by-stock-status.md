# Story 3.5: Filter Products by Stock Status

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to filter products by stock availability,  
So that I can identify low stock or out of stock items.

---

## Acceptance Criteria

### AC1: Filter by Stock
**Given** I select a stock filter  
**When** I apply the filter  
**Then** only matching products are displayed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products?inStock=true|false`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`

---

## Definition of Done

- [ ] Stock filter endpoint
- [ ] Frontend filter UI
- [ ] Unit tests passing
