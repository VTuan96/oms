# Story 8.1: XLSX Import

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to import inventory data from XLSX files,  
So that I can update product stock levels and metadata in bulk.

---

## Acceptance Criteria

### AC1: Upload and Process XLSX
**Given** I upload an XLSX file with inventory data  
**When** the import processes  
**Then** an `InventoryRecord` is created with type=IMPORT  
**And** each row becomes an `InventoryRow` with status tracking

### AC2: Product Creation or Update
**Given** a row references an existing product code  
**When** the import processes  
**Then** the product's price and metadata are updated from the row data

### AC3: New Product from Import
**Given** a row references a product code that doesn't exist  
**When** the import processes  
**Then** a new product is created with data from the row

### AC4: Variant Handling for Contact Lens
**Given** a CONTACT_LENS product row has a power value  
**When** the import processes  
**Then** the corresponding variant is created or its quantity is updated

### AC5: Delta-Based Quantity Update
**Given** a product has existing stock of 50  
**When** I import a row with quantity 30 for that product  
**Then** the stock becomes 80 (additive, not replacement)

### AC6: Row-Level Status Tracking
**Given** the import completes  
**When** I view the inventory record  
**Then** each row shows its status: SUCCESS, PARTIAL, or FAILED  
**And** failed rows include an error message

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/inventory` — multipart/form-data
  - Part 1: metadata JSON (`{ "type": "IMPORT", "date": "2026-01-01T00:00:00" }`)
  - Part 2: XLSX file binary

**Column Mapping (fixed positions):**
| Column | Field |
|--------|-------|
| 2 (B) | product_code |
| 3 (C) | product_name |
| 6 (F) | type (CONTACT_LENS / ACCESSORIES) |
| 7 (G) | price |
| 10 (J) | cost_price |
| 5 (E) | power (for CONTACT_LENS, e.g. "2.00") |
| 4 (D) | quantity |

**Entities:**
- `InventoryRecord` — id (CHAR(36) UUID), type (enum `InventoryType`: IMPORT, EXPORT), date (TIMESTAMP), createdAt
- `InventoryRow` — id (CHAR(36) UUID), recordId (String FK), productCode, productName, quantity, price, costPrice, type, power, status (enum `RowStatus`: SUCCESS, PARTIAL, FAILED), errorMessage

**Implementation:**
- `XlsxParserService` parses XLSX using Apache POI
- `InventoryService.processImport()` iterates rows, creates/updates products and variants
- Delta quantity: `product.totalQuantity += row.quantity` (ACCESSORIES) or `variant.quantity += row.quantity` (CONTACT_LENS)
- Each row wrapped in try/catch — row-level error handling doesn't abort entire import
- `ProductStockEvent` (source: INVENTORY_IMPORT) created per stock change

**Key Files:**
- `InventoryController` — POST endpoint for multipart upload
- `InventoryService` — import orchestration, product/variant creation, delta updates
- `XlsxParserService` — XLSX parsing with Apache POI, column mapping
- `InventoryRecord` / `InventoryRow` entities
- `InventoryType` enum — IMPORT, EXPORT
- `RowStatus` enum — SUCCESS, PARTIAL, FAILED

### Frontend (Angular)

**Components:**
- `InventoryComponent` — upload area with drag-and-drop or file picker
- Upload button triggers `POST /api/v1/inventory` with FormData
- After upload: navigate to inventory record detail showing row-level results
- Loading indicator during upload and processing

---

## Dependencies

### Preceded By
- 3-1-add-new-product, 10-1-product-type-field

### Followed By
- 8-2-xlsx-export, 8-3-inventory-record-list, 8-5-delta-quantity-updates

---

## Definition of Done

- [ ] `POST /api/v1/inventory` accepts XLSX upload
- [ ] Fixed column mapping for product code, name, type, price, cost, power, quantity
- [ ] Delta-based quantity update (additive)
- [ ] Product and variant creation/update from import rows
- [ ] Row-level status tracking (SUCCESS/PARTIAL/FAILED)
- [ ] ProductStockEvent created per stock change
- [ ] Frontend upload UI with file picker
- [ ] Unit tests passing
