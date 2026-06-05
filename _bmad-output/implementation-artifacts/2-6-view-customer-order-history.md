# Story 2.6: View Customer Order History

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view a customer's order history,  
So that I can see their past purchases.

---

## Acceptance Criteria

### AC1: View Order History
**Given** I select a customer and click "View Orders"  
**When** the order history loads  
**Then** I see a list of all orders for that customer with dates, totals, and status  
**And** results are paginated

### AC2: Navigate to Order Details
**Given** I am viewing a customer's order history  
**When** I click on an order  
**Then** I am navigated to the order detail view

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers/{customerId}/orders?page={n}&size={n}`
- Response: `PagedResponse<OrderResponse>` with order summary fields (id, date, totalPrice, totalQuantity, status)

**Key Files:**
- `CustomerController` — nested endpoint under customers
- `CustomerService` — queries orders by customer ID

### Frontend (Angular)

**Components:**
- Order history modal/dialog on customer detail page
- Table with order date, total, status columns
- Click row navigates to order detail

---

## Dependencies

### Preceded By
- 2-1-add-new-customer
- 5-1-create-order-from-basket

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/customers/{id}/orders` endpoint with pagination
- [ ] Frontend order history modal
- [ ] Navigation to order detail
- [ ] Unit tests passing
