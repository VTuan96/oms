# Story 10.6: Basket Variant Selection

**Epic:** 10 - Product Type Classification & Variants  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to select a specific power variant when adding a CONTACT_LENS product to the basket,  
So that I order the correct optical power.

---

## Acceptance Criteria

### AC1: Variant Selector for Contact Lens
**Given** I am adding a CONTACT_LENS product to the basket  
**When** I click "Add to Basket"  
**Then** a variant/power selector dropdown appears before the item is added

### AC2: Power Options Displayed
**Given** the variant selector is shown  
**When** I see the dropdown options  
**Then** I see all available power values (0.0 to 8.0 in 0.5 increments) with their current stock quantity

### AC3: Stock Check per Variant
**Given** I select a power variant with 0 stock  
**When** I try to add it to the basket  
**Then** I see an error "Out of stock for power X.X"  
**And** the item is not added

### AC4: Variant Stored on Basket Item
**Given** I select a variant and add to basket  
**When** the basket item is saved  
**Then** `basketItem.variantId` is set to the selected variant's ID  
**And** the variant power is displayed in the basket item row

### AC5: ACCESSORIES Skip Variant Selector
**Given** I am adding an ACCESSORIES product to the basket  
**When** I click "Add to Basket"  
**Then** no variant selector appears — the item is added directly

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/baskets` — `variantId` field is required for CONTACT_LENS products
- Validation: returns 400 if variantId is missing for CONTACT_LENS type

**Key Files:**
- `BasketService` — `addItem()` validates variantId presence for CONTACT_LENS
- `BasketItemResponse` — includes variantId and variantPower for display

### Frontend (Angular)

**Components:**
- Variant selector dropdown in product list or basket add flow
- Dropdown shows: power value + stock quantity (e.g., "2.0 — 45 units")
- Disabled options for out-of-stock variants
- `BasketComponent` displays variant power on CONTACT_LENS items

---

## Dependencies

### Preceded By
- 10-2-product-variants-for-contact-lens, 4-1-add-product-to-basket

### Followed By
- None

---

## Definition of Done

- [ ] Variant selector for CONTACT_LENS products before basket add
- [ ] Power options with stock quantities displayed
- [ ] Stock validation per variant
- [ ] variantId stored on BasketItem
- [ ] ACCESSORIES products skip variant selector
- [ ] Frontend variant dropdown with stock display
- [ ] Unit tests passing
