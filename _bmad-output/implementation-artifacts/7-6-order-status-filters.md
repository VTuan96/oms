# Story 7.6: Order Status Filters

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to filter the orders report by order status,  
So that I can view only specific order states like Confirmed, Cancelled, or Returned.

---

## Acceptance Criteria

### AC1: Status Filter Chips
**Given** I am on the Orders report tab  
**When** I see the status filter  
**Then** I see toggleable chips for: Confirmed, Cancelled, Returned

### AC2: Multi-Select
**Given** I select multiple status chips  
**When** the report refreshes  
**Then** orders matching any of the selected statuses are included

### AC3: No Filter = All Statuses
**Given** no status chips are selected  
**When** the report loads  
**Then** all statuses are included in the results

### AC4: CSV Export Respects Status Filter
**Given** I have status filters active  
**When** I click "Export CSV"  
**Then** the CSV contains only orders matching the selected statuses

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/orders?statuses={status1},{status2}` — repeatable query param
- Accepts comma-separated list: `?statuses=CONFIRMED,CANCELLED`
- Applied as IN clause on order status column

### Frontend (Angular)

**Components:**
- Status filter chips in `OrderReportComponent` toolbar
- Toggle chips: click to select/deselect, multiple allowed
- Selected state shown with filled/highlighted chip style
- Triggers report refresh on change

---

## Dependencies

### Preceded By
- 7-1-order-reports

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/reports/orders?statuses=` multi-value filter
- [ ] Status filter chips in frontend (Confirmed, Cancelled, Returned)
- [ ] Multi-select toggle behavior
- [ ] CSV export respects status filter
- [ ] Unit tests passing
