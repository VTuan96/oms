# Story 3.4: Search Products

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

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
**Then** products matching by name or code are displayed  
**And** results are sorted by name ascending

### AC2: Pagination
**Given** there are more than 20 matching products  
**When** I view results  
**Then** results are paginated (default 20 per page)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products?name={term}&code={term}&page={n}&size={n}`
- Response: `PagedResponse<ProductResponse>`

**Implementation:**
- `ProductSpecification` builds JPA criteria queries for name and code fuzzy search
- Pagination with default page size 20
- Sort by name ascending
- For CONTACT_LENS products, response includes variant count and total variant quantity
- For ACCESSORIES products, response includes `totalQuantity` directly

**Key Files:**
- `ProductController` — GET list endpoint with query params
- `ProductSpecification` — JPA Specification for dynamic filtering
- `ProductRepository` — extends `JpaRepository` + `JpaSpecificationExecutor`

### Frontend (Angular)

**Components:**
- `ProductListComponent` — search input, results table with pagination
- Results display product name, code, price, type, stock (variants count or totalQuantity)

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/products` with name/code search params
- [ ] Pagination (default 20/page)
- [ ] Frontend search input with debouncing
- [ ] Unit tests passing
