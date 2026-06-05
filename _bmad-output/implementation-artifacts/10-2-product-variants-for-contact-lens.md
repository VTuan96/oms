# Story 10.2: Product Variants for Contact Lens

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to define power variants for CONTACT_LENS products,  
So that each optical power has its own independent stock quantity.

---

## Acceptance Criteria

### AC1: Auto-Generate Variants on Creation
**Given** I create a CONTACT_LENS product  
**When** the product is saved  
**Then** 17 variants are automatically created for power values: 0.0, 0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 3.5, 4.0, 4.5, 5.0, 5.5, 6.0, 6.5, 7.0, 7.5, 8.0

### AC2: Per-Variant Stock
**Given** a CONTACT_LENS product has variants  
**When** I view the product or import inventory  
**Then** each variant has its own `quantity` field (default 0)

### AC3: Total Stock Calculated
**Given** a CONTACT_LENS product has variants with quantities  
**When** the product is queried via API  
**Then** the total stock is the sum of all variant quantities

### AC4: Variant Power Display
**Given** a CONTACT_LENS product has variants  
**When** the product is displayed in lists or forms  
**Then** the power values are shown (e.g., "17 variants, total: 250 units")

---

## Technical Requirements

### Backend (Spring Boot)

**Entity:**
- `ProductVariant` — id (CHAR(36) UUID, @PrePersist), productId (String FK, no JPA annotation — loose reference), power (BigDecimal), quantity (int, default 0)

**Implementation:**
- `ProductService.createProduct()` auto-generates 17 variants when type=CONTACT_LENS
- Power values hardcoded: 0.0 to 8.0 in 0.5 increments
- Variants stored in `product_variant` table
- Total quantity calculated as `SUM(quantity)` across variants for a product
- `ProductVariantRepository.findByIdForUpdate()` for pessimistic locking during stock operations

**Key Files:**
- `ProductVariant` entity in `com.oms.product` package
- `ProductVariantRepository` — extends `JpaRepository<ProductVariant, String>`, `findByProductId()`, `findByIdForUpdate()`
- `ProductService` — variant generation in `createProduct()`

### Frontend (Angular)

**Components:**
- Product list shows variant count and total quantity for CONTACT_LENS products
- Product detail/edit shows variant table with power and quantity columns

---

## Dependencies

### Preceded By
- 10-1-product-type-field

### Followed By
- 10-6-basket-variant-selection, 3-5-filter-products-by-stock-status

---

## Definition of Done

- [ ] `ProductVariant` entity with power and quantity fields
- [ ] Auto-generation of 17 power variants on CONTACT_LENS product creation
- [ ] Total stock calculated from variant quantities
- [ ] Pessimistic locking on `ProductVariantRepository.findByIdForUpdate()`
- [ ] Frontend variant display
- [ ] Unit tests passing
