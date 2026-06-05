# Story 11.4: Voucher Application in Basket

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to apply vouchers to individual basket items and remove them,  
So that discounts apply to specific products and can be reversed.

---

## Acceptance Criteria

### AC1: Apply Voucher to Basket Item
**Given** I have items in my basket  
**When** I enter a voucher code and click "Apply" on a basket item  
**Then** the voucher is applied to that specific item  
**And** an immutable `VoucherApplication` snapshot is created with: voucherCode, voucherType, discountAmount, originalPrice

### AC2: Remove Applied Voucher
**Given** a basket item has a voucher applied  
**When** I click "Remove" on the applied voucher  
**Then** the discount is removed  
**And** the item price returns to original  
**And** the `VoucherApplication` is deleted  
**And** the voucher status is reset to ACTIVE

### AC3: One Voucher Per Item
**Given** a basket item already has a voucher applied  
**When** I try to apply another voucher  
**Then** I see an error "Item already has a voucher applied"

### AC4: Basket Total Recalculation
**Given** a voucher is applied or removed  
**When** the basket refreshes  
**Then** the basket total is recalculated to reflect all discounts

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/baskets/{basketId}/items/{itemId}/vouchers`
  - Request: `{ "voucherCode": "string" }`
  - Response: `ApiResponse<BasketItemResponse>` with applied voucher details
- `DELETE /api/v1/baskets/{basketId}/items/{itemId}/vouchers/{voucherApplicationId}`
  - Response: 204 No Content

**Implementation:**
- `BasketService.applyVoucher()` delegates to `VoucherService` based on voucher type
- `BasketService.removeVoucher()` reverses effects:
  - DISCOUNT: delete VoucherApplication, reset voucher status
  - FREE_PRODUCT: delete VoucherApplication, restore stock, create `ProductStockEvent` (VOUCHER_REVERSAL), reset voucher status
- One voucher per basket item enforced at application level

**Key Files:**
- `BasketController` — voucher apply/remove endpoints
- `BasketService` — `applyVoucher()`, `removeVoucher()`
- `VoucherService` — type-specific apply/reverse logic

### Frontend (Angular)

**Components:**
- Voucher input field + "Apply" button per basket item row
- Applied voucher badge: shows code, type, discount amount
- "Remove" button on applied voucher badge
- Original price shown with strikethrough when voucher applied
- Discounted price shown prominently

---

## Dependencies

### Preceded By
- 11-2-discount-vouchers, 11-3-free-product-vouchers, 4-2-view-basket-contents

### Followed By
- 11-6-voucher-carry-through-to-orders, 11-7-voucher-reversal-on-cancellation

---

## Definition of Done

- [ ] `POST /api/v1/baskets/{id}/items/{id}/vouchers` apply endpoint
- [ ] `DELETE /api/v1/baskets/{id}/items/{id}/vouchers/{id}` remove endpoint
- [ ] VoucherApplication snapshot created on apply
- [ ] Stock restored on FREE_PRODUCT voucher removal
- [ ] One voucher per item enforcement
- [ ] Basket total recalculated
- [ ] Frontend apply/remove UI with price display
- [ ] Unit tests passing
