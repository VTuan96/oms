# Story 3.5: Filter Products by Stock Status

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to filter products by stock availability,  
So that I can identify low stock or out of stock items.

---

## Acceptance Criteria

### AC1: Filter by Stock Status
**Given** I select a stock filter (in stock, low stock, out of stock)  
**When** I apply the filter  
**Then** only products matching that criteria are displayed

### AC2: Stock Status Logic
**Given** stock status is calculated as follows:  
**Then** in stock = totalQuantity > 0 (ACCESSORIES) or any variant quantity > 0 (CONTACT_LENS)  
**And** out of stock = totalQuantity = 0 (ACCESSORIES) or all variant quantities = 0 (CONTACT_LENS)

### AC3: Combined with Search
**Given** I have a search term and a stock filter active  
**When** I view results  
**Then** results match both the search term and the stock status filter

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products?inStock=true|false` — combined with search params
- Response: `PagedResponse<ProductResponse>`

**Implementation:**
- `ProductSpecification` adds stock status predicate
- For CONTACT_LENS: joins with `ProductVariant` to sum variant quantities
- For ACCESSORIES: checks `totalQuantity` directly
- `inStock=true` returns products with any stock > 0
- `inStock=false` returns products with all stock = 0

**Key Files:**
- `ProductController` — GET list with `inStock` param
- `ProductSpecification` — stock status predicate logic

### Frontend (Angular)

**Components:**
- Stock filter dropdown in `ProductListComponent` (All / In Stock / Out of Stock)
- Combined with search and type filters

---

## Dependencies

### Preceded By
- 3-1-add-new-product
- 10-1-product-type-field

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/products?inStock=` filter parameter
- [ ] Stock logic handles both CONTACT_LENS (variant sum) and ACCESSORIES (totalQuantity)
- [ ] Frontend stock filter dropdown
- [ ] Unit tests passing
