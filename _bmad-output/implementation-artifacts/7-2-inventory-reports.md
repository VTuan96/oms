# Story 7.2: Inventory Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to generate inventory reports,  
So that I can see current stock levels and product data at a glance.

---

## Acceptance Criteria

### AC1: Inventory Tab with Data
**Given** I am on the reports screen and select the Inventory tab  
**When** the report loads  
**Then** I see product data with columns: product name, code, type, price, cost price, current stock, total value

### AC2: Stock Calculation
**Given** the report is generated  
**Then** for CONTACT_LENS products, stock is the sum of all variant quantities  
**And** for ACCESSORIES products, stock is the `totalQuantity` field

### AC3: Total Value Calculation
**Given** the report is generated  
**Then** total value per product = price × stock quantity  
**And** a grand total is displayed at the bottom

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/inventory`
- Response: `ApiResponse<List<InventoryReportItem>>`

**DTOs:**
- `InventoryReportItem` — productName, code, type, price, costPrice (from metadata), stockQuantity, totalValue (price × stock)

**Implementation:**
- `ReportService` queries all products, calculates stock from variants (CONTACT_LENS) or totalQuantity (ACCESSORIES)
- Cost price pulled from product metadata or attributes if available

**Key Files:**
- `ReportController` — GET inventory report endpoint
- `ReportService` — inventory aggregation logic

### Frontend (Angular)

**Components:**
- Inventory tab in `ReportsComponent`
- Table with product data and stock values
- Grand total row at bottom

---

## Dependencies

### Preceded By
- 3-1-add-new-product, 10-1-product-type-field

### Followed By
- 7-4-csv-export

---

## Definition of Done

- [ ] `GET /api/v1/reports/inventory` returns all products with stock data
- [ ] Stock calculated correctly per product type
- [ ] Total value calculation
- [ ] Frontend inventory report table
- [ ] Unit tests passing
