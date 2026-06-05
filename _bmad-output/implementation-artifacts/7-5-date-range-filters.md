# Story 7.5: Date Range Filters

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want predefined date range buttons,  
So that I can quickly filter reports by common time periods without manually picking dates.

---

## Acceptance Criteria

### AC1: Predefined Buttons
**Given** I am on any report tab (Orders, Sales)  
**When** I see the date range filter  
**Then** I see buttons: This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date

### AC2: Auto-Trigger on Selection
**Given** I click a predefined date range button  
**When** the button is selected  
**Then** the report auto-refreshes with the corresponding date range

### AC3: Active Filter Highlight
**Given** I have selected a date range  
**When** I look at the buttons  
**Then** the active filter button is visually highlighted

### AC4: Custom Date Picker
**Given** I click "Custom Date"  
**When** the date pickers appear  
**Then** I can select a start date and end date  
**And** the report refreshes with my custom range

---

## Technical Requirements

### Frontend (Angular)

**Components:**
- `DateRangeFilterComponent` — reusable across report tabs
- Button group for predefined ranges
- Custom date mode: two date picker inputs (start, end)
- Emits date range (from, to) to parent component
- Active button highlighted with CSS class

**Date Calculations:**
- This Week: Monday to today
- This Month: 1st of current month to today
- Last Month: 1st to last day of previous month
- Last 3 Months: 3 months ago to today
- This Year: January 1 to today
- Last Year: January 1 to December 31 of previous year

**Key Files:**
- `DateRangeFilterComponent` — reusable filter component
- Used in `ReportsComponent` Orders and Sales tabs

---

## Dependencies

### Preceded By
- 7-1-order-reports, 7-3-sales-reports

### Followed By
- None

---

## Definition of Done

- [ ] Predefined date range buttons (This Week through Last Year)
- [ ] Custom date picker mode
- [ ] Auto-trigger report refresh on selection
- [ ] Active filter highlighting
- [ ] Reusable component across report tabs
- [ ] Unit tests passing
