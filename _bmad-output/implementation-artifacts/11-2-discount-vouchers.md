# Story 11.2: Discount Vouchers

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to apply discount vouchers to basket items,  
So that customers receive price reductions on specific products.

---

## Acceptance Criteria

### AC1: Fixed Amount Discount
**Given** I have a DISCOUNT voucher with discountType=FIXED and discountValue=5000  
**When** I apply it to a basket item priced at 20000  
**Then** the item price is reduced by 5000 (new price: 15000)  
**And** a `VoucherApplication` snapshot is created

### AC2: Percentage Discount
**Given** I have a DISCOUNT voucher with discountType=PERCENTAGE and discountValue=10  
**When** I apply it to a basket item priced at 20000  
**Then** the item price is reduced by 10% = 2000 (new price: 18000)  
**And** a `VoucherApplication` snapshot is created

### AC3: Discount Cannot Exceed Item Price
**Given** I have a DISCOUNT voucher with discountValue=50000  
**When** I apply it to a basket item priced at 20000  
**Then** the discount is capped at 20000 (item price becomes 0)  
**And** the `VoucherApplication.discountAmount` records the actual discount (20000, not 50000)

### AC4: Voucher Validation
**Given** a voucher is expired, already USED, or not ACTIVE  
**When** I try to apply it  
**Then** I see an appropriate error message and the voucher is not applied

---

## Technical Requirements

### Backend (Spring Boot)

**Entities:**
- `VoucherApplication` — id (CHAR(36) UUID), voucherCode, voucherType, discountType, discountAmount (int), originalPrice (int), freeProductId (nullable), freeVariantId (nullable), freeProductQuantity (nullable), basketItemId (String FK), voucherId (String FK), appliedAt (TIMESTAMP)

**Implementation:**
- `VoucherService.applyDiscountVoucher()`:
  1. Validate voucher exists, is ACTIVE, not expired
  2. Calculate discount: FIXED → `min(discountValue, itemPrice)`, PERCENTAGE → `min(itemPrice * discountValue / 100, itemPrice)`
  3. Create immutable `VoucherApplication` snapshot
  4. Update basket item's effective price
  5. Set voucher status to USED

**Key Files:**
- `VoucherService` — `applyDiscountVoucher()`, discount calculation logic
- `VoucherApplication` entity — immutable snapshot fields
- `VoucherApplicationRepository` — extends `JpaRepository`

### Frontend (Angular)

**Components:**
- Voucher input field per basket item row
- "Apply" button, shows discount preview before confirming
- Applied voucher badge with discount amount displayed

---

## Dependencies

### Preceded By
- 11-1-voucher-crud, 4-1-add-product-to-basket

### Followed By
- 11-4-voucher-application-in-basket

---

## Definition of Done

- [ ] FIXED and PERCENTAGE discount calculation
- [ ] Discount capped at item price
- [ ] VoucherApplication snapshot created
- [ ] Voucher validation (active, not expired, not used)
- [ ] Frontend voucher apply flow
- [ ] Unit tests passing
