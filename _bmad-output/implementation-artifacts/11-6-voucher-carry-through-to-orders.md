# Story 11.6: Voucher Carry-Through to Orders

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want voucher application data to persist when a basket is converted to an order,  
So that discount history is maintained and visible in order details.

---

## Acceptance Criteria

### AC1: Voucher Data on Order Line Items
**Given** basket items have vouchers applied  
**When** the basket is converted to an order  
**Then** the `VoucherApplication` data is linked to the corresponding order line items

### AC2: Voucher Info in Order Detail API
**Given** an order has line items with applied vouchers  
**When** I query `GET /api/v1/orders/{id}`  
**Then** each line item response includes: voucherCode, voucherType, discountType, discountAmount, originalPrice

### AC3: Voucher Info Displayed in UI
**Given** I view an order detail that has vouchers applied  
**When** I look at the line items  
**Then** I see the applied voucher code, type, and discount amount per item

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- During `BasketService.convertToOrder()`:
  1. For each basket item with a `voucherApplicationId`, copy the `VoucherApplication` record
  2. Link the copied application to the new order line item (via `cartItem.voucherApplicationId`)
  3. Original basket `VoucherApplication` records retained for audit
- `OrderDetailResponse` includes nested `appliedVoucher` object per line item

**Key Files:**
- `BasketService` — `convertToOrder()` copies VoucherApplication to order line items
- `OrderDetailResponse` — includes `AppliedVoucherResponse` per item
- `AppliedVoucherResponse` DTO — voucherCode, voucherType, discountType, discountAmount, originalPrice

### Frontend (Angular)

**Components:**
- `OrderDetailComponent` — displays voucher badge per line item with discount info
- Shows original price with strikethrough and discounted price when voucher applied

---

## Dependencies

### Preceded By
- 11-4-voucher-application-in-basket, 5-1-create-order-from-basket

### Followed By
- 11-7-voucher-reversal-on-cancellation

---

## Definition of Done

- [ ] VoucherApplication copied to order line items during basket conversion
- [ ] `GET /api/v1/orders/{id}` includes voucher info per line item
- [ ] Frontend order detail displays voucher badges
- [ ] Unit tests passing
