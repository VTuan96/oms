# Story 9.1: Customer Order History API

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view a customer's full order history from the customer detail screen,  
So that I can see all their past purchases in one place.

---

## Acceptance Criteria

### AC1: Fetch Customer Orders
**Given** I select a customer and click "View Orders"  
**When** the API call completes  
**Then** I see all orders for that customer with: order ID, date, total price, total quantity, status

### AC2: Paginated Results
**Given** a customer has more than 20 orders  
**When** I view the order history  
**Then** results are paginated (default 20 per page)

### AC3: Modal Display
**Given** I am on the customer detail screen  
**When** I click "View Orders"  
**Then** an order history modal opens displaying the order list

### AC4: Navigate to Order Detail
**Given** I am viewing the customer order history modal  
**When** I click on an order row  
**Then** the modal closes and I am navigated to the order detail view

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers/{customerId}/orders?page={n}&size={n}`
- Response: `PagedResponse<OrderResponse>` — each with id, date, totalPrice, totalQuantity, status

**Implementation:**
- Query orders by `customerId` foreign key
- Sorted by date descending (most recent first)
- Pagination with configurable page size

**Key Files:**
- `CustomerController` — nested `/customers/{id}/orders` endpoint
- `CustomerService` — `getCustomerOrders()` method
- `OrderRepository` — `findByCustomerId()` with pagination

### Frontend (Angular)

**Components:**
- `CustomerOrderHistoryComponent` — modal/dialog triggered from customer detail
- Table with columns: order ID (short), date, total, quantity, status badge
- Click row navigates to `/orders/{id}`
- Pagination controls within modal

---

## Dependencies

### Preceded By
- 2-1-add-new-customer, 6-1-view-orders

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/customers/{id}/orders` with pagination
- [ ] Sorted by date descending
- [ ] Frontend modal with order table
- [ ] Navigation to order detail from modal
- [ ] Unit tests passing
