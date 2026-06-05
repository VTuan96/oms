# Story 8.3: Inventory Record List

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view a list of inventory records,  
So that I can see the history of all imports and exports.

---

## Acceptance Criteria

### AC1: View Record List
**Given** I am on the inventory screen  
**When** the list loads  
**Then** I see all inventory records with columns: type (IMPORT/EXPORT), date, row count, created by  
**And** results are sorted by date descending

### AC2: Drill Down to Record Detail
**Given** I click on an inventory record  
**When** the detail view loads  
**Then** I see all rows in that record with: product code, product name, quantity, price, cost price, power, status, error message

### AC3: Row Status Indicators
**Given** I am viewing an inventory record detail  
**When** I look at the row statuses  
**Then** SUCCESS rows are green, FAILED rows are red, PARTIAL rows are yellow

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/inventory` — list all records
- Response: `PagedResponse<InventoryRecordResponse>` with record summary and row count
- `GET /api/v1/inventory/{id}` — record detail with all rows
- Response: `ApiResponse<InventoryRecordDetailResponse>` with `rows[]`

**DTOs:**
- `InventoryRecordResponse` — id, type, date, rowCount, createdAt
- `InventoryRecordDetailResponse` — id, type, date, createdAt, `rows[]` (each with productCode, productName, quantity, price, costPrice, type, power, status, errorMessage)

**Key Files:**
- `InventoryController` — GET list and GET detail endpoints
- `InventoryService` — record listing and detail loading
- `InventoryRecordRepository` — paginated list query
- `InventoryRowRepository` — `findByRecordId()` query

### Frontend (Angular)

**Components:**
- `InventoryListComponent` — table of records with type badge, date, row count
- Click row navigates to record detail
- `InventoryRecordDetailComponent` — row-level table with status color coding

---

## Dependencies

### Preceded By
- 8-1-xlsx-import

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/inventory` paginated record list
- [ ] `GET /api/v1/inventory/{id}` record detail with rows
- [ ] Row status color coding (SUCCESS/FAILED/PARTIAL)
- [ ] Frontend list and detail views
- [ ] Unit tests passing
