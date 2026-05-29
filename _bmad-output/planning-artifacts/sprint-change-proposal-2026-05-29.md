# Sprint Change Proposal — Bug Fixes (2026-05-29)

**Author:** OB Team
**Project:** OMS-Web-v2
**Scope:** Minor — two bug fixes to completed epics

---

## 1. Issue Summary

Two bugs were identified during post-implementation usage:

1. **Order search by customer name is broken** — The order list page has a "Search by Customer" input, but it silently returns unfiltered results. The backend `OrderSpecification` ignores the `customerName` parameter entirely.

2. **Report custom date picker disappears** — Clicking "Custom Date" on the Reports page briefly shows date inputs, but they immediately vanish because the parent component overwrites the child's `activeFilter` state via Angular change detection.

---

## 2. Impact Analysis

| Aspect | Bug 1 | Bug 2 |
|---|---|---|
| **Epic** | 6 (Order Management) | 7 (Reporting & Export) |
| **Story** | 6.2 (Search Orders) | 7.5 (Date Range Filters) |
| **PRD** | FR-4.2 already requires customer name search | FR-13.2 already requires custom date selection |
| **Type** | Backend bug — incomplete implementation | Frontend bug — state management |

No changes needed to PRD, architecture, or UX specs. Both bugs are non-compliance with existing acceptance criteria.

---

## 3. Recommended Approach: Direct Adjustment

**Bug 1 — Backend fix only:**
- Added a JPA Criteria subquery to `OrderSpecification.withFilters()` that joins to the `customer` table by name when `customerName` is provided
- Removed the stale comment acknowledging the broken filter

**Bug 2 — Frontend fix only (4 files):**
- Changed `activeFilter` from an `@Input()` (controlled by parent) to a local `signal()` in `DateRangeFilterComponent` so the child owns its visual state
- Updated template bindings from `activeFilter` to `activeFilter()`
- Removed `[activeFilter]` bindings from both `<app-date-range-filter>` instances in `reports.component.html`
- Removed unused `ordersActiveFilter` and `salesActiveFilter` signals from `reports.component.ts` and simplified respective event handlers

---

## 4. Files Changed

| File | Change |
|---|---|
| `backend/.../order/OrderSpecification.java` | Added `Customer` subquery for `customerName` filter |
| `frontend/.../reports/date-range-filter.component.ts` | Changed `@Input() activeFilter` to local `signal()` |
| `frontend/.../reports/date-range-filter.component.html` | Updated to use `activeFilter()` signal syntax |
| `frontend/.../reports/reports.component.html` | Removed `[activeFilter]` bindings (2 instances) |
| `frontend/.../reports/reports.component.ts` | Removed `ordersActiveFilter`/`salesActiveFilter` signals, simplified event handlers |

---

## 5. Implementation Handoff

**Scope:** Minor — direct implementation complete.

Both fixes have been implemented in-place. Backend compiles clean. Frontend `npm install` and `ng build` should be run to validate the Angular changes in the target environment.

**Verification:**
- Backend: `mvn compile` passes
- Frontend: run `npm install && ng build` to verify
- Manual test: Search orders by customer name → returns matching orders
- Manual test: Click "Custom Date" on Orders/Sales report → date input fields appear and stay visible
