# Story 4.4: Remove Item from Basket

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to remove individual items from my basket,  
So that I can adjust my selection without clearing everything.

---

## Acceptance Criteria

### AC1: Remove Single Item
**Given** I have multiple items in my basket  
**When** I click "Remove" on one item  
**Then** that item is removed from the basket  
**And** the basket total is recalculated

### AC2: Remove Item with Applied Voucher
**Given** a basket item has a voucher applied  
**When** I remove that item  
**Then** the VoucherApplication is deleted  
**And** the voucher status is reset to ACTIVE  
**And** for FREE_PRODUCT vouchers, stock is restored

### AC3: Confirmation
**Given** I click "Remove" on a basket item  
**When** the confirmation dialog appears  
**Then** I see "Remove [product name] from basket?"

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/baskets/{basketId}/items/{itemId}`
- Response: 204 No Content

**Implementation:**
- Delete the specific `BasketItem` record
- If item has `voucherApplicationId`, delete the `VoucherApplication` and reset voucher status
- For FREE_PRODUCT vouchers, restore stock and create `ProductStockEvent` with `VOUCHER_REVERSAL` source
- Recalculate basket total (handled by subsequent `GET /api/v1/baskets` call)

**Key Files:**
- `BasketController` — DELETE endpoint for specific item
- `BasketService` — remove item logic with voucher reversal

### Frontend (Angular)

**Components:**
- "Remove" button (trash icon) on each basket item row in `BasketComponent`
- Confirmation dialog before removal
- Item disappears and total updates after removal

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket, 4-2-view-basket-contents

### Followed By
- None

---

## Definition of Done

- [ ] `DELETE /api/v1/baskets/{basketId}/items/{itemId}` endpoint
- [ ] Voucher reversal on item removal
- [ ] Stock restoration for FREE_PRODUCT vouchers
- [ ] Confirmation dialog in frontend
- [ ] Basket total recalculated after removal
- [ ] Unit tests passing
