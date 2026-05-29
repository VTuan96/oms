# Story 7.5: Date Range Filters

**Epic:** 7 - Reporting & Export  
**Status:** done  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-29

---

## Story Statement

As a user,  
I want predefined date range buttons and custom date selection,  
So that I can quickly filter reports by common periods and pick custom dates.

---

## Acceptance Criteria

### AC1: Predefined Date Ranges
**Given** I am on a report tab  
**When** I click a predefined button (This Week, This Month, etc.)  
**Then** the report auto-triggers with that date range

### AC2: Custom Date Selection
**Given** I click "Custom Date" on the reports filter  
**When** the date inputs appear  
**Then** I can use the browser date picker or type the date directly  
**And** the inputs stay visible until I select another filter

---

## Technical Requirements

### Frontend (Angular)

**Components:**
- Date range filter component with buttons
- This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date

**Files:**
- `frontend/angular/src/app/features/reports/date-range-filter.component.ts`
- `frontend/angular/src/app/features/reports/date-range-filter.component.html`
- `frontend/angular/src/app/features/reports/reports.component.ts`
- `frontend/angular/src/app/features/reports/reports.component.html`

---

## Definition of Done

- [x] Date range filter component
- [x] Predefined buttons
- [x] Custom date picker visible and functional
- [x] Unit tests passing

---

## Change History

| Date | Change | Details |
|---|---|---|
| 2026-05-29 | Bug fix — custom date picker disappearing | Changed `activeFilter` from `@Input()` (parent-controlled) to local `signal()` in `DateRangeFilterComponent`. Parent's change detection was overwriting `'custom'` state back to `null`, causing date inputs to vanish. Removed `ordersActiveFilter`/`salesActiveFilter` signals from parent, simplified event handlers. |
