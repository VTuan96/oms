# Story 11.5: Deferred Gift Selection

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to select the specific gift product at basket time when using a FREE_PRODUCT voucher,  
So that customers can choose their preferred free item.

---

## Acceptance Criteria

### AC1: Deferred Voucher Prompted at Basket
**Given** a FREE_PRODUCT voucher has no pre-set freeProductId (only giftCategory is set)  
**When** I apply the voucher to the basket  
**Then** a product selection modal appears showing products filtered by the voucher's giftCategory

### AC2: Contact Lens Variant Selection
**Given** the voucher's giftCategory is CONTACT_LENS  
**When** the product selector shows available products  
**Then** I can select a product and then select a specific power variant

### AC3: Accessories Direct Selection
**Given** the voucher's giftCategory is ACCESSORIES  
**When** the product selector shows available products  
**Then** I can select a product directly (no variant needed)

### AC4: Selection Stored in VoucherApplication
**Given** I select a product (and variant for CONTACT_LENS)  
**When** the voucher is applied  
**Then** the `VoucherApplication` records freeProductId, freeVariantId, and freeProductQuantity

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/vouchers/{id}/gift-products?category=CONTACT_LENS|ACCESSORIES`
- Returns list of available products (with stock > 0) matching the gift category
- For CONTACT_LENS: includes variant details with stock per power

**Implementation:**
- `VoucherService.getGiftProducts()` queries products by type matching the giftCategory
- Filters to products with available stock
- For CONTACT_LENS: includes variant list with per-power quantities

**Key Files:**
- `VoucherController` — gift products endpoint
- `VoucherService` — `getGiftProducts()` method

### Frontend (Angular)

**Components:**
- `GiftSelectionModalComponent` — triggered when deferred FREE_PRODUCT voucher applied
- Product list filtered by category
- For CONTACT_LENS: variant/power dropdown after product selection
- "Confirm Selection" button adds the selected product as a zero-price basket item

---

## Dependencies

### Preceded By
- 11-3-free-product-vouchers, 11-4-voucher-application-in-basket

### Followed By
- None

---

## Definition of Done

- [ ] Gift product selection endpoint returns filtered products
- [ ] Contact lens variant selection in modal
- [ ] Accessories direct product selection
- [ ] VoucherApplication stores selected product/variant
- [ ] Frontend gift selection modal
- [ ] Unit tests passing
