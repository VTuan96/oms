# Story 6.3: Filter Orders by Date

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to filter orders by date range,  
So that I can see orders from specific time periods.

---

## Acceptance Criteria

### AC1: Filter by Date Range
**Given** I select a start date and end date  
**When** I apply the filter  
**Then** only orders with dates within that range are displayed

### AC2: Predefined Date Buttons
**Given** I am on the orders screen  
**When** I click a predefined button (This Week, This Month, Last Month, Last 3 Months, This Year, Last Year)  
**Then** the date range is auto-set and the order list refreshes

### AC3: Custom Date
**Given** I click "Custom Date"  
**When** I pick start and end dates from date pickers  
**Then** the filter applies with my selected range

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders?from={date}&to={date}` — combined with search/status params
- Response: `PagedResponse<OrderResponse>`

**Implementation:**
- `OrderSpecification` adds date range predicate (inclusive start, inclusive end)
- Date format: ISO 8601 (yyyy-MM-dd or yyyy-MM-dd'T'HH:mm:ss)

### Frontend (Angular)

**Components:**
- Date range filter buttons in `OrderListComponent` toolbar
- Predefined ranges: This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date
- Custom date: two date picker inputs (start, end)
- Active filter button highlighted
- Auto-triggers report refresh on selection

---

## Dependencies

### Preceded By
- 6-1-view-orders

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/orders?from=&to=` date range filter
- [ ] Predefined date range buttons
- [ ] Custom date picker
- [ ] Frontend filter UI with active highlight
- [ ] Unit tests passing
