# Story 3.1: Add New Product

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to add a new product,  
So that I can offer it for sale.

---

## Acceptance Criteria

### AC1: Create Product
**Given** I am on the product management screen  
**When** I enter valid product details (name, code, price, stock, type) and save  
**Then** the product is created with a UUID id  
**And** I see a success message

### AC2: Prevent Duplicate Code
**Given** a product with code "ABC-001" already exists  
**When** I try to create another product with the same code  
**Then** I see an error "Product code already exists"  
**And** the product is not saved

### AC3: Product Type Selection
**Given** I am creating a new product  
**When** I select the type (CONTACT_LENS or ACCESSORIES)  
**Then** the form adapts to show relevant fields  
**And** CONTACT_LENS products show variant/power configuration  
**And** ACCESSORIES products show a direct quantity field

### AC4: Contact Lens Variants
**Given** I create a CONTACT_LENS product  
**When** I save the product  
**Then** variants are automatically created for power values 0.0 to 8.0 in 0.5 increments  
**And** each variant starts with quantity 0

### AC5: Accessories Direct Quantity
**Given** I create an ACCESSORIES product  
**When** I enter a stock quantity and save  
**Then** the `totalQuantity` field is set on the product directly

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/products`
- Request: `ProductRequest` — name, code, price (int), type (CONTACT_LENS|ACCESSORIES), totalQuantity (for ACCESSORIES), variants (for CONTACT_LENS), attributes (JSON map), metadata (JSON map), dia, gdia, gdiaType
- Response: `ApiResponse<ProductResponse>`

**Entities:**
- `Product` — id (CHAR(36) UUID), name, code (unique), price (int), type (enum `ProductType`: CONTACT_LENS, ACCESSORIES), totalQuantity (int, for ACCESSORIES), attributes (JSON column), metadata (JSON column), dia (BigDecimal), gdia (BigDecimal), gdiaType (enum `GDiaType`), createdAt
- `ProductVariant` — id (CHAR(36) UUID), productId (String FK), power (BigDecimal, 0.0–8.0 in 0.5 steps), quantity (int)

**Implementation:**
- Product code uniqueness validated via `ProductRepository.findByCode()`
- CONTACT_LENS products: auto-generate 17 variants (0.0, 0.5, 1.0, ... 8.0) on creation
- ACCESSORIES products: use `totalQuantity` field directly
- Bean Validation on required fields

**Key Files:**
- `ProductController` — REST endpoints
- `ProductService` — business logic, variant generation
- `ProductRepository` — extends `JpaRepository<Product, String>`, `findByCode()`
- `ProductVariantRepository` — extends `JpaRepository<ProductVariant, String>`
- `ProductType` enum — `CONTACT_LENS`, `ACCESSORIES`
- `GDiaType` enum — contact lens diameter type values

### Frontend (Angular)

**Components:**
- `ProductFormComponent` — reactive form with dynamic fields based on product type
- Type selector toggles form sections: CONTACT_LENS shows power variant config, ACCESSORIES shows quantity input
- Code input with uniqueness validation on blur

---

## Dependencies

### Preceded By
- 1-1-user-login

### Followed By
- 3-2-update-product, 3-3-delete-product, 4-1-add-product-to-basket

---

## Definition of Done

- [ ] `POST /api/v1/products` endpoint with validation
- [ ] Product code uniqueness check
- [ ] Auto-variant generation for CONTACT_LENS (0.0–8.0 in 0.5 steps)
- [ ] Direct quantity for ACCESSORIES
- [ ] Frontend dynamic form based on product type
- [ ] Unit tests passing
