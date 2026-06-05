# Story 4.2: View Basket Contents

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view my basket,  
So that I can see selected products, quantities, and totals before placing an order.

---

## Acceptance Criteria

### AC1: View Basket Items
**Given** I have items in my basket  
**When** I navigate to the basket screen  
**Then** I see all basket items with product name, code, quantity, unit price, and line total

### AC2: Basket Totals
**Given** I have multiple items in the basket  
**When** I view the basket  
**Then** I see the total amount (sum of all line totals)

### AC3: Contact Lens Variant Display
**Given** a basket item is a CONTACT_LENS product  
**When** I view the basket  
**Then** I see the power variant value displayed alongside the product name

### AC4: Empty Basket
**Given** my basket is empty  
**When** I navigate to the basket screen  
**Then** I see an empty state message "Your basket is empty"

### AC5: Customer Selection
**Given** I am on the basket screen  
**When** I view the basket  
**Then** I can see or select a customer for the order (phone autocomplete search)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/baskets`
- Response: `ApiResponse<BasketResponse>` containing:
  - `items[]` — each with id, productId, productName, productCode, variantId (nullable), variantPower (nullable), quantity, unitPrice (int), lineTotal (int), appliedVoucher (nullable)
  - `totalAmount` (int)
  - `customerId` (nullable)

**Key Files:**
- `BasketController` — GET endpoint
- `BasketService` — loads basket with items, calculates totals
- `BasketItemResponse` DTO — full item details including product and variant info

### Frontend (Angular)

**Components:**
- `BasketComponent` — main basket view
- Table with columns: product name, code, variant (if CONTACT_LENS), quantity, unit price, line total, actions (remove, apply voucher)
- Total amount display at bottom
- Customer search/selection area at top

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket

### Followed By
- 4-3-clear-basket, 4-4-remove-item-from-basket, 5-1-create-order-from-basket

---

## Definition of Done

- [ ] `GET /api/v1/baskets` returns all items with product/variant details
- [ ] Total amount calculation
- [ ] Empty basket state handling
- [ ] Frontend basket view with item table and totals
- [ ] Unit tests passing
