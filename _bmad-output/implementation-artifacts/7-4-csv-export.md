# Story 7.4: CSV Export

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to export reports to CSV format,  
So that I can analyze data in external tools.

---

## Acceptance Criteria

### AC1: Export to CSV
**Given** I have generated a report  
**When** I click export  
**Then** a CSV file is downloaded with the report data

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/reports/orders/export`
- `GET /api/v1/reports/inventory/export`
- `GET /api/v1/reports/sales/export`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/report/ReportController.java`

---

## Definition of Done

- [ ] CSV export endpoints
- [ ] Frontend export buttons
- [ ] Unit tests passing
