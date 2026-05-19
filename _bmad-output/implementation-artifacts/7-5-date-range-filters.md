# Story 7.5: Date Range Filters

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want predefined date range buttons,  
So that I can quickly filter reports by common periods.

---

## Acceptance Criteria

### AC1: Predefined Date Ranges
**Given** I am on a report tab  
**When** I click a predefined button (This Week, This Month, etc.)  
**Then** the report auto-triggers with that date range

---

## Technical Requirements

### Frontend (Angular)

**Components:**
- Date range filter component with buttons
- This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date

**Files:**
- `frontend/angular/src/app/features/reports/date-range-filter.component.ts`

---

## Definition of Done

- [ ] Date range filter component
- [ ] Predefined buttons
- [ ] Unit tests passing
