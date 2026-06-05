# Story 8.2: XLSX Export

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to export inventory data to an XLSX file,  
So that I can share or archive inventory snapshots externally.

---

## Acceptance Criteria

### AC1: Export XLSX
**Given** I click "Export XLSX" on the inventory screen  
**When** the export processes  
**Then** an XLSX file is downloaded with the fixed column layout

### AC2: Export Deduction
**Given** the export includes product stock quantities  
**When** the export completes  
**Then** stock quantities are deducted (export deduction) — products with stock are reduced by the exported quantity  
**And** a `ProductStockEvent` (source: INVENTORY_EXPORT) is created per deduction

### AC3: Fixed Column Layout
**Given** the XLSX is generated  
**When** I open it in Excel  
**Then** columns match the import format: B=product_code, D=power, E=quantity, F=type, G=price, J=cost_price, K=total_value (price × 1000)

### AC4: InventoryRecord Created
**Given** the export completes  
**When** the record is saved  
**Then** an `InventoryRecord` with type=EXPORT is created  
**And** each exported row is stored as an `InventoryRow`

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/inventory` — multipart/form-data with metadata `{ "type": "EXPORT" }`
- Response: XLSX file download (Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet)

**Implementation:**
- `InventoryService.processExport()` generates XLSX from current product/variant data
- Column layout matches import format for round-trip compatibility
- Stock deducted per product/variant after export (delta subtraction)
- `ProductStockEvent` (source: INVENTORY_EXPORT) created per deduction
- `InventoryRecord` (type=EXPORT) and `InventoryRow` records created

**Key Files:**
- `InventoryController` — POST endpoint returning XLSX stream
- `InventoryService` — export generation, stock deduction logic
- `XlsxParserService` — XLSX generation with Apache POI

### Frontend (Angular)

**Components:**
- "Export XLSX" button on inventory screen
- Triggers download via `HttpClient` with `responseType: 'blob'`
- Creates temporary `<a>` element for browser download

---

## Dependencies

### Preceded By
- 8-1-xlsx-import

### Followed By
- 8-5-delta-quantity-updates

---

## Definition of Done

- [ ] XLSX export with fixed column layout matching import format
- [ ] Export deduction (stock reduced by exported quantity)
- [ ] ProductStockEvent (INVENTORY_EXPORT) per deduction
- [ ] InventoryRecord and InventoryRow created for export
- [ ] Frontend export button with blob download
- [ ] Unit tests passing
