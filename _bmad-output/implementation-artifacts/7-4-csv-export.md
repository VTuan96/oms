# Story 7.4: CSV Export

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to export reports to CSV format,  
So that I can analyze data in external tools like Excel.

---

## Acceptance Criteria

### AC1: Export Orders Report
**Given** I am on the Orders report tab with filters applied  
**When** I click "Export CSV"  
**Then** a CSV file is downloaded with the filtered order data

### AC2: Export Inventory Report
**Given** I am on the Inventory report tab  
**When** I click "Export CSV"  
**Then** a CSV file is downloaded with all product inventory data

### AC3: Export Sales Report
**Given** I am on the Sales report tab with date range applied  
**When** I click "Export CSV"  
**Then** a CSV file is downloaded with the filtered sales data

### AC4: CSV Respects Active Filters
**Given** I have date range, status, or search filters active  
**When** I export to CSV  
**Then** the CSV contains only data matching the active filters

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/reports/orders/export?from={date}&to={date}&statuses={list}` — CSV download
- `GET /api/v1/reports/inventory/export` — CSV download
- `GET /api/v1/reports/sales/export?from={date}&to={date}` — CSV download

**Implementation:**
- Response `Content-Type: text/csv`, `Content-Disposition: attachment; filename="report.csv"`
- Same query logic as the JSON endpoints, output formatted as CSV
- Apache Commons CSV or Spring's CSV support for generation

**Key Files:**
- `ReportController` — export endpoints returning `ResponseEntity<byte[]>` or streaming
- `ReportService` — CSV generation methods

### Frontend (Angular)

**Components:**
- "Export CSV" button on each report tab
- Triggers download via `HttpClient` with `responseType: 'blob'`
- Creates temporary `<a>` element to trigger browser download

---

## Dependencies

### Preceded By
- 7-1-order-reports, 7-2-inventory-reports, 7-3-sales-reports

### Followed By
- None

---

## Definition of Done

- [ ] CSV export for Orders, Inventory, and Sales reports
- [ ] Exports respect active filters
- [ ] Proper CSV headers and formatting
- [ ] Frontend export buttons with blob download
- [ ] Unit tests passing
