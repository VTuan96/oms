# Release Notes — v3.6.0

---

## v3.6.0 — 2026-05-05

**Feature: Reports — Order Status Filter & Customer/Orders View Toggle**

Minor release adding two new capabilities to the Reports module's Orders tab: a multi-select status filter (Confirmed, Cancelled, Returned) and a display mode toggle to switch between a grouped-by-customer summary and a flat individual orders list.

---

### What's New

**Orders Tab: Status Filter Chips**

Users can now filter the order report by one or more order statuses using toggle chips displayed between the date range filter and the Generate Report button.

- Three chips: **Confirmed**, **Cancelled**, **Returned** (DRAFT is excluded from the UI filter as it is an internal state)
- Any combination of zero, one, two, or three statuses can be selected simultaneously
- No selection means all statuses are included (no `statuses` param is sent)
- Selected statuses are preserved when the date range filter changes
- The active status filter is applied to both report generation and CSV export

**Orders Tab: Customer / Orders View Toggle**

A segmented toggle above the date range filter lets users switch between two display modes without re-generating the report:

- **Customers view** (default) — aggregated summary grouped by customer, showing order count and total revenue per customer
- **Orders view** — flat list of individual order rows, showing order ID, customer name, status, date, and total price

Switching modes is instant (client-side re-render, no additional HTTP call). Both views respect the active status filter and date range filter. The toggle state is preserved when filters change.

**CSV Export**

The Export CSV button respects the active status filter in both display modes. In Orders view, the export produces individual order rows matching the on-screen data.

---

### Backend Changes

**Modified Files**
- `OrderSpecification` — added `withFilters(String, LocalDateTime, LocalDateTime, List<OrderStatus>)` overload; adds an `IN` predicate on `order.status` when the list is non-null and non-empty; skips the predicate otherwise
- `ReportService` — `getOrderSummary()` and `exportOrdersCsv()` each gain an optional `List<OrderStatus> statuses` parameter; `getOrderSummary()` now also populates a flat `List<IndividualOrderRow>` in the response
- `ReportController` — both `GET /api/v1/reports/orders` and `GET /api/v1/reports/orders/export` accept an optional repeatable `statuses` query parameter (e.g. `?statuses=CONFIRMED&statuses=CANCELLED`)
- `GlobalExceptionHandler` — added `@ExceptionHandler(MethodArgumentTypeMismatchException.class)` returning HTTP 400 with a descriptive message for invalid status values

**New Files**
- `dto/IndividualOrderRow` — per-order DTO with fields: `orderId`, `customerName`, `status`, `date` (`yyyy-MM-dd HH:mm:ss`), `totalPrice`

**Updated DTOs**
- `OrderReportSummary` — added `List<IndividualOrderRow> orders` field (flat order list for Orders view)

### Frontend Changes

**Modified Files**
- `report.model.ts` — added `OrderStatus` union type, `DisplayMode` union type, `IndividualOrderRow` interface; added `orders: IndividualOrderRow[]` field to `OrderReportSummary`
- `report.service.ts` — `getOrderSummary()` and `exportOrdersCsv()` accept optional `statuses?: OrderStatus[]`; uses `HttpParams.append()` for multi-value params
- `reports.component.ts` — added `selectedStatuses` signal (default `[]`), `displayMode` signal (default `'CUSTOMERS'`), `statusChips`, `orderDetailColumns`, `toggleStatus()`, `setDisplayMode()`, `individualOrderRows` getter; updated `generateOrderReport()` and `exportOrders()` to pass active statuses
- `reports.component.html` — added display mode toggle, status filter chip row, and conditional table rendering (`@if`/`@else` on `displayMode()`)
- `reports.component.scss` — added `.status-filter-chips`, `.status-chip`, `.status-chip.active`, `.display-mode-toggle`, and toggle button styles
- `i18n/en/reports.json` — added `column_order_id`, `column_status`, `column_date`, `display_mode.customers`, `display_mode.orders`, `status.confirmed`, `status.cancelled`, `status.returned`, `status.draft`
- `i18n/vi/reports.json` — same keys in Vietnamese

---

### Testing

- Backend: 200/202 tests passing (2 pre-existing failures in `AdminOrderRepairService` unrelated to this feature)
- Frontend: 458/458 tests passing, Angular build exits 0, no TypeScript errors
- No database schema changes required — `order.status` column already exists
