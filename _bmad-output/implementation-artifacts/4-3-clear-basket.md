# Story 4.3: Clear Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to clear my entire basket,  
So that I can start over with an empty selection.

---

## Acceptance Criteria

### AC1: Clear All Items
**Given** I have items in my basket  
**When** I click "Clear Basket"  
**Then** all basket items are removed  
**And** the basket total resets to 0

### AC2: Clear Applied Vouchers
**Given** I have vouchers applied to basket items  
**When** I clear the basket  
**Then** all VoucherApplication records are removed  
**And** all affected vouchers are reset to ACTIVE status

### AC3: Confirmation
**Given** I have items in my basket  
**When** I click "Clear Basket"  
**Then** a confirmation dialog appears "Are you sure you want to clear the basket?"

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/baskets` — clears all items for the current user's basket
- Response: 204 No Content

**Implementation:**
- Delete all `BasketItem` records for the user's basket
- Delete all associated `VoucherApplication` records
- Reset voucher statuses to ACTIVE for any DISCOUNT vouchers (FREE_PRODUCT vouchers return stock)
- Basket entity retained (not deleted), items list becomes empty

**Key Files:**
- `BasketController` — DELETE endpoint
- `BasketService` — clear logic with voucher reversal

### Frontend (Angular)

**Components:**
- "Clear Basket" button in `BasketComponent` toolbar
- Confirmation dialog before calling API
- Basket view updates to empty state after clear

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket, 4-2-view-basket-contents

### Followed By
- None

---

## Definition of Done

- [ ] `DELETE /api/v1/baskets` endpoint
- [ ] Voucher reversal on clear (stock restoration for FREE_PRODUCT)
- [ ] Confirmation dialog in frontend
- [ ] Basket shows empty state after clear
- [ ] Unit tests passing
