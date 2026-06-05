# Story 4.1: Add Product to Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to add products to a basket,  
So that I can prepare an order.

---

## Acceptance Criteria

### AC1: Add ACCESSORIES Product
**Given** I select an ACCESSORIES product from the product list  
**When** I click "Add to Basket"  
**Then** the product appears in the basket with quantity 1  
**And** the basket total is updated

### AC2: Add CONTACT_LENS Product with Variant Selection
**Given** I select a CONTACT_LENS product  
**When** I choose a specific power variant from a dropdown and click "Add to Basket"  
**Then** the basket item is linked to that specific variant  
**And** the variant's power value is displayed in the basket

### AC3: Duplicate Item Handling
**Given** I already have product "A" in the basket  
**When** I add product "A" again (same variant for CONTACT_LENS)  
**Then** the quantity of the existing basket item is incremented by 1  
**And** a duplicate row is not created

### AC4: Stock Validation
**Given** a product or variant has 0 quantity  
**When** I try to add it to the basket  
**Then** I see an error "Out of stock"  
**And** the item is not added

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/baskets`
- Request: `{ "productId": "string", "variantId": "string" }` (variantId required for CONTACT_LENS, null for ACCESSORIES)
- Response: `ApiResponse<BasketItemResponse>`

**Entities:**
- `Basket` — id (CHAR(36) UUID), customerId (String), createdAt
- `BasketItem` — id (CHAR(36) UUID), basketId (String FK), productId (String FK), variantId (String FK, nullable), quantity (int), voucherApplicationId (String, nullable)

**Implementation:**
- One basket per customer, created on first item addition
- Duplicate check: same productId + variantId → increment quantity
- Stock validation: check ProductVariant.quantity (CONTACT_LENS) or Product.totalQuantity (ACCESSORIES) before adding
- VoucherApplication relationship added later in Epic 11

**Key Files:**
- `BasketController` — REST endpoints for basket operations
- `BasketService` — add item logic, duplicate handling, stock validation
- `BasketRepository` — extends `JpaRepository<Basket, String>`
- `AddToBasketRequest` DTO — productId, variantId

### Frontend (Angular)

**Components:**
- Product list "Add to Basket" button per product row
- Variant selector dropdown for CONTACT_LENS products before adding
- Basket item count badge in navbar

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- 4-2-view-basket-contents, 4-3-clear-basket, 4-4-remove-item-from-basket, 5-1-create-order-from-basket

---

## Definition of Done

- [ ] `POST /api/v1/baskets` endpoint with stock validation
- [ ] Duplicate item increments quantity
- [ ] CONTACT_LENS variant selection required before adding
- [ ] Basket per customer, auto-created on first item
- [ ] Frontend add-to-basket with variant selector
- [ ] Unit tests passing
