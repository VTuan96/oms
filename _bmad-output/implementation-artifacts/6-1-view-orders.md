# Story 6.1: View Orders

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view all orders,  
So that I can monitor order history and status.

---

## Acceptance Criteria

### AC1: View Order List
**Given** I am on the orders screen  
**When** I view the order list  
**Then** I see orders with customer name, date, total price, total quantity, and status  
**And** results are sorted by date descending (most recent first)

### AC2: Pagination
**Given** there are more than 20 orders  
**When** I view results  
**Then** results are paginated (default 20 per page)

### AC3: Click to Detail
**Given** I am viewing the order list  
**When** I click on an order row  
**Then** I am navigated to the order detail view for that order

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders?page={n}&size={n}`
- Response: `PagedResponse<OrderResponse>` — each with id, customerName, date, totalPrice, totalQuantity, status, note

**Implementation:**
- `OrderSpecification` for dynamic query building
- Default sort: date descending
- Status enum values: DRAFT, CONFIRMED, CANCELLED, RETURNED (serialized as strings)

**Key Files:**
- `OrderController` — GET list endpoint
- `OrderService` — list with pagination
- `OrderSpecification` — JPA Specification for filtering
- `OrderRepository` — extends `JpaRepository<Order, String>` + `JpaSpecificationExecutor<Order>`

### Frontend (Angular)

**Components:**
- `OrderListComponent` — table view with columns: customer name, date, total, status, actions
- Status displayed as colored badge/chip
- Pagination controls at bottom
- Click row navigates to `/orders/{id}`

---

## Dependencies

### Preceded By
- 5-1-create-order-from-basket

### Followed By
- 6-2-search-orders, 6-3-filter-orders-by-date, 6-4-view-order-details

---

## Definition of Done

- [ ] `GET /api/v1/orders` endpoint with pagination
- [ ] Sorted by date descending
- [ ] Frontend order list table with status badges
- [ ] Navigation to order detail on row click
- [ ] Unit tests passing
