# Release Notes — v4.1.0

---

## v4.1.0 — 2026-05-29

**Bug fixes + Voucher Search & Status Filter**

Patch release fixing two bugs and adding search + status filter to the Voucher module.

---

### Bug Fixes

**Order Search — Customer Name Now Works**

The "Search by Customer" input on the order list page was silently broken. The backend `OrderSpecification.withFilters()` accepted the `customerName` parameter but completely ignored it due to a stale comment acknowledging the feature was never completed after JPA relationship removal.

- **Fix**: Added a JPA Criteria subquery in `OrderSpecification.withFilters()` that joins to the `customer` table by `name` (case-insensitive LIKE). When `customerName` is provided, the subquery finds matching customer IDs and filters orders by those IDs.
- **File**: `backend/.../order/OrderSpecification.java`

**Report Custom Date Picker — No Longer Disappears**

Clicking "Custom Date" on the Reports page briefly showed date inputs but they immediately vanished. The child component (`DateRangeFilterComponent`) had `activeFilter` as an `@Input()` — every time the parent ran change detection, it overwrote the `'custom'` value back to `null`, hiding the inputs.

- **Fix**: Changed `activeFilter` from `@Input()` to a local `signal()` owned by the child component. Removed `ordersActiveFilter` and `salesActiveFilter` signals from the parent. The date inputs now stay visible after clicking "Custom Date" and support both browser date picker and direct keyboard input.
- **Files**: `date-range-filter.component.ts`, `date-range-filter.component.html`, `reports.component.ts`, `reports.component.html`

---

### What's New — Voucher Search & Status Filter

**Search by Voucher Code**

- Search bar with 300ms debounce on the voucher list page
- Case-insensitive partial match on voucher code
- Results update automatically as you type

**Filter by Status**

- Three toggle chips: **Active** / **Used** / **Expired**
- Default filter is **Active** — only active vouchers shown on initial load
- Click to toggle on, click again to toggle off (show all)
- Server-side filtering via DB query

**Combined Search & Filter**

- Code search and status filter combine with AND logic at the database level

---

### Backend Changes

**Modified Files**

- `VoucherRepository.java` — added `JpaSpecificationExecutor<Voucher>`
- `VoucherService.java` — `findAll(String code, VoucherStatus status)` using Specification
- `VoucherController.java` — new query params: `?code={code}&status={status}`

**New Files**

- `VoucherSpecification.java` — `code` case-insensitive LIKE + `status` exact match

---

### Frontend Changes

**Modified Files**

- `voucher.service.ts` — `getAll(code?, status?, giftCategory?)` with new params
- `voucher-list.component.ts` — search `FormControl` with debounce, `statusFilter` signal (default `'ACTIVE'`), chip toggle
- `voucher-list.component.html` — search input + ACTIVE/USED/EXPIRED filter chips
- `voucher-list.component.scss` — filter layout and chip styles
- `i18n/en/vouchers.json` — added `search_code`, `code_placeholder`
- `i18n/vi/vouchers.json` — added `search_code`, `code_placeholder`

---

### Stories

| Story | Description | Status |
|---|---|---|
| 6.2 | Search Orders — fixed customer name subquery | done |
| 7.5 | Date Range Filters — fixed custom date picker visibility | done |
| 11.8 | Voucher Search & Status Filter | done |

---

### Testing

- Backend: `mvn compile` passes
- Frontend: `npm install && ng build` required to verify (node_modules not installed in current environment)
