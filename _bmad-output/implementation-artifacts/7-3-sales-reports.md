# Story 7.3: Sales Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to generate sales reports,  
So that I can identify top-selling products.

---

## Acceptance Criteria

### AC1: Sales Tab with Data
**Given** I am on the reports screen and select the Sales tab  
**When** the report loads  
**Then** I see product sales data with columns: product name, product code, total sold (quantity across all orders)

### AC2: Date Range Filter
**Given** I select a date range  
**When** the sales report refreshes  
**Then** only sales within that range are included

### AC3: Sort by Total Sold
**Given** the sales report is displayed  
**Then** products are sorted by total sold descending (best sellers first)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/sales?from={date}&to={date}`
- Response: `ApiResponse<List<SalesReportItem>>`

**DTOs:**
- `SalesReportItem` — productName, code, totalSold (int, sum of quantity across all order line items)

**Implementation:**
- `ReportService` joins OrderLineItem with Product and Order
- Filters by order date range if provided
- Aggregates quantity per product
- Sorts by totalSold descending

**Key Files:**
- `ReportController` — GET sales report endpoint
- `ReportService` — sales aggregation query

### Frontend (Angular)

**Components:**
- Sales tab in `ReportsComponent`
- Table with product name, code, total sold
- Sorted by best sellers

---

## Dependencies

### Preceded By
- 6-1-view-orders

### Followed By
- 7-4-csv-export

---

## Definition of Done

- [ ] `GET /api/v1/reports/sales` with date range filter
- [ ] Aggregated by product with total sold quantity
- [ ] Sorted by total sold descending
- [ ] Frontend sales report table
- [ ] Unit tests passing
