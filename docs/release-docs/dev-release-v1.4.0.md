# Release Notes & Command History — v1.4.0

---

## v1.4.0 — 2026-04-08

**Reports Date Range Filters**

Added predefined date range filter buttons to both Orders and Sales tabs in the Reports module, including month-based filters (This Week, This Month, Last Month, Last 3 Months, Custom Date) and year-based filters (This Year, Last Year, Custom Year).

### What's New

**Date Range Filter Buttons — Orders & Sales Tabs**
- Month filters: This Week, This Month, Last Month, Last 3 Months, Custom Date
- Year filters: This Year, Last Year, Custom Year (with year input selector)
- Clicking any predefined filter automatically triggers report generation/load
- Active filter visually highlighted (primary blue background)
- Custom Date shows existing from/to date inputs; Custom Year shows a year number input
- Manually entering custom dates deselects any active filter

**Date Range Calculation Logic**
- `getThisWeek()` — Monday (ISO 8601) to today
- `getThisMonth()` — 1st of current month to today
- `getLastMonth()` — 1st to last day of previous month
- `getLast3Months()` — 1st of 3 months ago to last day of previous month (e.g. Apr → Jan 1–Mar 31)
- `getThisYear()` — Jan 1 to today
- `getLastYear()` — Jan 1 to Dec 31 of previous year
- `getCustomYear(year)` — Jan 1 to Dec 31 of specified year

### Frontend Updates

- New `DateRangeFilterComponent` — reusable standalone component with month/year filter groups, year selector, and custom date inputs
- New `DateRangeCalculatorService` — centralized date range calculation with all 7 methods
- `ReportsComponent` — integrated `DateRangeFilterComponent` into both Orders and Sales tabs
- Added signals: `ordersActiveFilter`, `ordersSelectedYear`, `salesFromDate`, `salesToDate`, `salesActiveFilter`, `salesSelectedYear`
- Added handlers: `onOrdersFilterSelected`, `onOrdersCustomDatesChanged`, `onOrdersYearSelected`, `onSalesFilterSelected`, `onSalesCustomDatesChanged`, `onSalesYearSelected`
- Fixed: filter state now flows through emitted events (not local `@Input` mutation) to prevent Angular change detection conflicts

### Backend Updates

- Sales report endpoints (`GET /reports/sales`, `GET /reports/sales/export`) already supported `from`/`to` query params — verified and confirmed working
- `ReportService.getSalesReport()` filters `Cart` records by `createdAt` within the resolved date range

### Bug Fix

- Fixed sales filter returning same result regardless of selection — root cause was `DateRangeFilterComponent` mutating its own `@Input() activeFilter` directly, conflicting with Angular's one-way data flow; and `onSalesYearSelected` not updating date signals or triggering reload

### Testing

- `DateRangeCalculatorService`: 40 unit tests covering all 7 methods, edge cases (leap years, year/month boundaries), ISO 8601 format compliance
- `DateRangeFilterComponent`: 37 unit tests covering filter emissions, year selector, custom date changes, active state, deselection logic

---

## Command History

### Phase 5 — v1.4.0 Implementation

#### Spec Creation — Reports Date Range Filters Feature

**Feature:** `reports-date-range-filters`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add predefined date range filter buttons to Orders and Sales tabs, plus year-based filters

**Spec Refinements:**
- `getLast3Months()` definition clarified: from 1st of 3 months ago to last day of previous month
- Added Requirement 6 & 7: year-based filters for both Orders and Sales tabs

**Output:**
- `.kiro/specs/reports-date-range-filters/requirements.md` — 7 requirements
- `.kiro/specs/reports-date-range-filters/design.md` — Component architecture, 7 DateRangeCalculatorService methods
- `.kiro/specs/reports-date-range-filters/tasks.md` — 9 phases

#### Spec Execution — All Tasks

- Backend verification: `getSalesReport()` and `exportSalesCsv()` already support `from`/`to` params — no changes needed
- `DateRangeCalculatorService`: all 7 methods implemented, 40 unit tests passing
- `DateRangeFilterComponent`: standalone component with month/year groups, 37 unit tests passing
- `ReportsComponent`: `DateRangeFilterComponent` wired into both Orders and Sales tabs
- Bug fix: state changes now flow through emitted events; year handlers update date signals and trigger reload

---

## Final Sprint Status (v1.4.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Reports Date Range Filters | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & bug-fixed |

**Total specs created:** 3 features (cumulative)
**New services:** `DateRangeCalculatorService`, `DateRangeFilterComponent`
**Unit tests added:** 77 (40 service + 37 component)
