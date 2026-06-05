# Story 8.5: Delta Quantity Updates

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want imports to add to existing stock rather than replace it,  
So that I can process multiple import files over time and build up inventory incrementally.

---

## Acceptance Criteria

### AC1: Additive Stock on Import
**Given** an ACCESSORIES product has existing stock of 100  
**When** I import a row for that product with quantity 50  
**Then** the product stock becomes 150 (100 + 50)

### AC2: Additive Variant Stock on Import
**Given** a CONTACT_LENS variant has existing stock of 20  
**When** I import a row for that variant with quantity 10  
**Then** the variant stock becomes 30 (20 + 10)

### AC3: Stock Event Logged
**Given** a delta quantity update occurs during import  
**When** the stock is updated  
**Then** a `ProductStockEvent` is created with source=INVENTORY_IMPORT  
**And** the event records the delta quantity (not the total)

### AC4: Export Uses Subtraction
**Given** I export inventory data  
**When** the export completes  
**Then** stock quantities are reduced by the exported amount (subtractive delta)

### AC5: InventoryRow Snapshot
**Given** a row is processed during import or export  
**When** the `InventoryRow` is saved  
**Then** it snapshots the price, cost_price, and type at the time of the operation

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Import delta: `product.totalQuantity += row.quantity` (ACCESSORIES) or `variant.quantity += row.quantity` (CONTACT_LENS)
- Export delta: `product.totalQuantity -= row.quantity` (ACCESSORIES) or `variant.quantity -= row.quantity` (CONTACT_LENS)
- Export validates sufficient stock before deduction — fails row if insufficient
- Each delta creates a `ProductStockEvent` with the change amount and source
- `InventoryRow` stores the price/cost/type snapshot at import/export time

**Key Files:**
- `InventoryService` — `processImport()` and `processExport()` methods with delta logic
- `ProductStockEvent` — event creation per stock change

---

## Dependencies

### Preceded By
- 8-1-xlsx-import, 8-2-xlsx-export

### Followed By
- None

---

## Definition of Done

- [ ] Import uses additive delta for stock
- [ ] Export uses subtractive delta for stock
- [ ] ProductStockEvent created per delta with correct source
- [ ] InventoryRow snapshots price, cost_price, type
- [ ] Export validates sufficient stock
- [ ] Unit tests passing
