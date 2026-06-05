# Story 11.1: Voucher CRUD

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to create and manage vouchers,  
So that I can offer promotions to customers.

---

## Acceptance Criteria

### AC1: Create Voucher
**Given** I am on the voucher management screen  
**When** I create a voucher with a unique code, type (DISCOUNT or FREE_PRODUCT), and validity date range  
**Then** the voucher is saved with status ACTIVE  
**And** I see a success message

### AC2: Prevent Duplicate Codes
**Given** a voucher with code "PROMO-001" exists  
**When** I try to create another voucher with the same code  
**Then** I see an error "Voucher code already exists"

### AC3: View Voucher List
**Given** I am on the voucher management screen  
**When** the list loads  
**Then** I see all vouchers with: code, type, status, discount details, validity dates

### AC4: Edit Voucher
**Given** I select a voucher to edit  
**When** I modify its details and save  
**Then** the voucher is updated (only if status is ACTIVE)

### AC5: DISCOUNT Voucher Fields
**Given** I create a DISCOUNT voucher  
**When** I fill in the form  
**Then** I provide: discountType (FIXED or PERCENTAGE), discountValue (int)

### AC6: FREE_PRODUCT Voucher Fields
**Given** I create a FREE_PRODUCT voucher  
**When** I fill in the form  
**Then** I provide: giftCategory (CONTACT_LENS or ACCESSORIES), freeProductId (optional — leave blank for deferred selection), freeVariantId (optional), freeProductQuantity

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/vouchers` — create voucher
- `GET /api/v1/vouchers` — list all vouchers (paginated)
- `GET /api/v1/vouchers/{id}` — get voucher detail
- `PUT /api/v1/vouchers/{id}` — update voucher
- `DELETE /api/v1/vouchers/{id}` — delete voucher (only if ACTIVE and not applied)

**Entities:**
- `Voucher` — id (CHAR(36) UUID), code (unique), type (enum `VoucherType`: DISCOUNT, FREE_PRODUCT), status (enum `VoucherStatus`: ACTIVE, USED, EXPIRED), discountType (enum `DiscountType`: FIXED, PERCENTAGE), discountValue (int), giftCategory (enum `GiftCategory`: CONTACT_LENS, ACCESSORIES), freeProductId (String, nullable), freeVariantId (String, nullable), freeProductQuantity (int), validFrom (LocalDate), validUntil (LocalDate), createdAt

**Enums:**
```java
public enum VoucherType { DISCOUNT, FREE_PRODUCT }
public enum VoucherStatus { ACTIVE, USED, EXPIRED }
public enum DiscountType { FIXED, PERCENTAGE }
public enum GiftCategory { CONTACT_LENS, ACCESSORIES }
```

**Implementation:**
- Code uniqueness validated via `VoucherRepository.findByCode()`
- Status validation: only ACTIVE vouchers can be edited or deleted
- VoucherApplication entity created in story 11.4 — stores immutable snapshot at application time

**Key Files:**
- `VoucherController` — REST endpoints
- `VoucherService` — CRUD logic, code uniqueness check
- `VoucherRepository` — extends `JpaRepository<Voucher, String>`, `findByCode()`
- `VoucherRequest` / `VoucherResponse` DTOs

### Frontend (Angular)

**Components:**
- `VoucherListComponent` — table view with code, type badge, status, dates
- `VoucherFormComponent` — create/edit form with conditional fields based on type
- DISCOUNT type: discountType dropdown + discountValue input
- FREE_PRODUCT type: giftCategory dropdown + optional product selector

---

## Dependencies

### Preceded By
- 1-1-user-login

### Followed By
- 11-2-discount-vouchers, 11-3-free-product-vouchers

---

## Definition of Done

- [ ] Voucher CRUD endpoints with validation
- [ ] Code uniqueness check
- [ ] All 4 enums: VoucherType, VoucherStatus, DiscountType, GiftCategory
- [ ] Frontend voucher list and form
- [ ] Unit tests passing
