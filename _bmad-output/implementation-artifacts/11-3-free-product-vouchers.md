# Story 11.3: Free Product Vouchers

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to apply FREE_PRODUCT vouchers,  
So that customers receive free items as part of a promotion.

---

## Acceptance Criteria

### AC1: Pre-Selected Free Product
**Given** a FREE_PRODUCT voucher has freeProductId and freeVariantId set  
**When** I apply it to the basket  
**Then** a zero-price basket item is added for the specified product/variant  
**And** stock is decremented for that product  
**And** a `ProductStockEvent` (source: VOUCHER_DEDUCTION) is created

### AC2: Deferred Gift Selection
**Given** a FREE_PRODUCT voucher has no freeProductId set (giftCategory only)  
**When** I apply it to the basket  
**Then** I am prompted to select a product from the specified gift category (CONTACT_LENS or ACCESSORIES)  
**And** for CONTACT_LENS, I must select a specific power variant

### AC3: Stock Validation
**Given** the selected free product has 0 stock  
**When** I try to apply the voucher  
**Then** I see an error "Free product out of stock"

### AC4: VoucherApplication Snapshot
**Given** a FREE_PRODUCT voucher is applied  
**When** the application is saved  
**Then** the `VoucherApplication` records: freeProductId, freeVariantId, freeProductQuantity, originalPrice=0, discountAmount=0

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `VoucherService.applyFreeProductVoucher()`:
  1. Validate voucher is ACTIVE, not expired
  2. If freeProductId is set: use it directly
  3. If freeProductId is null: return gift category info for frontend product selection
  4. Validate product/variant stock > 0
  5. Create basket item with price=0 and link to VoucherApplication
  6. Decrement product/variant stock
  7. Create `ProductStockEvent` (source: VOUCHER_DEDUCTION)
  8. Set voucher status to USED

**Key Files:**
- `VoucherService` — `applyFreeProductVoucher()`, stock decrement, event creation
- `VoucherApplication` — stores free product snapshot fields

### Frontend (Angular)

**Components:**
- For deferred vouchers: product selector modal filtered by giftCategory
- For CONTACT_LENS category: variant/power selector within modal
- Selected product added as zero-price basket item

---

## Dependencies

### Preceded By
- 11-1-voucher-crud

### Followed By
- 11-5-deferred-gift-selection

---

## Definition of Done

- [ ] FREE_PRODUCT voucher adds zero-price basket item
- [ ] Stock decremented with ProductStockEvent (VOUCHER_DEDUCTION)
- [ ] Deferred gift selection flow
- [ ] VoucherApplication snapshot with free product fields
- [ ] Stock validation before applying
- [ ] Frontend gift selection modal
- [ ] Unit tests passing
