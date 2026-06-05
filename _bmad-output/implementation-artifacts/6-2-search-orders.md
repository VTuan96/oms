# Story 6.2: Search Orders

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to search orders by order ID or customer name,  
So that I can find specific orders quickly.

---

## Acceptance Criteria

### AC1: Search by Customer Name
**Given** I enter a customer name in the search field  
**When** I search  
**Then** orders for matching customers are displayed

### AC2: Search by Order ID
**Given** I enter a partial order ID  
**When** I search  
**Then** orders with matching IDs are displayed

### AC3: Combined Search
**Given** I have a search term and date filters active  
**When** I search  
**Then** results match all active filters

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/orders?customerName={term}&orderId={term}` — combined with pagination and date params
- Response: `PagedResponse<OrderResponse>`

**Implementation:**
- `OrderSpecification` adds customerName (joined from Customer entity) and orderId (LIKE query) predicates
- Customer name search is case-insensitive partial match
- Order ID search is partial UUID match

**Key Files:**
- `OrderController` — GET list with search params
- `OrderSpecification` — customerName and orderId predicates

### Frontend (Angular)

**Components:**
- Search input in `OrderListComponent` toolbar
- Debounced search (300ms) triggering API call
- Clear search button

---

## Dependencies

### Preceded By
- 6-1-view-orders

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/orders?customerName=&orderId=` search params
- [ ] Partial match on customer name and order ID
- [ ] Combined with date/status filters
- [ ] Frontend debounced search input
- [ ] Unit tests passing
