# Story 7.1: Order Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to generate order summary reports,  
So that I can analyze sales performance by date range and customer.

---

## Acceptance Criteria

### AC1: Orders Tab with Data
**Given** I am on the reports screen and select the Orders tab  
**When** the report loads  
**Then** I see order data with columns: customer name, order count, total revenue, average order value

### AC2: Customer View vs Orders View
**Given** I am on the Orders report tab  
**When** I toggle the display mode  
**Then** I can switch between "Customers" view (grouped by customer with totals) and "Orders" view (flat individual order rows)

### AC3: Status Filter
**Given** I am on the Orders report tab  
**When** I select status filter chips (Confirmed, Cancelled, Returned)  
**Then** only orders matching those statuses are included in the report

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/orders?from={date}&to={date}&statuses={status1},{status2}`
- Response: `ApiResponse<List<OrderReportSummary>>` for customer view, or list of individual orders for flat view
- Query param `view=customers|orders` toggles response shape

**DTOs:**
- `OrderReportSummary` — customerName, orderCount, totalRevenue, averageOrderValue
- Individual order view returns: orderId, customerName, date, totalPrice, status

**Implementation:**
- `ReportService` queries orders with optional date range and status filters
- Status filter uses repeatable `statuses` query parameter
- Results aggregated by customer for grouped view

**Key Files:**
- `ReportController` — GET orders report endpoint
- `ReportService` — query and aggregation logic

### Frontend (Angular)

**Components:**
- `ReportsComponent` — tabbed interface (Orders, Inventory, Sales)
- Orders tab: display mode toggle (Customers/Orders), status filter chips, results table
- Date range filter buttons (shared across tabs)

---

## Dependencies

### Preceded By
- 6-1-view-orders

### Followed By
- 7-4-csv-export, 7-5-date-range-filters, 7-6-order-status-filters

---

## Definition of Done

- [ ] `GET /api/v1/reports/orders` with date range and status filters
- [ ] Customer view (grouped) and Orders view (flat) toggle
- [ ] Status filter chips (Confirmed, Cancelled, Returned)
- [ ] Frontend reports tab with Orders view
- [ ] Unit tests passing
