# Story 2.6: View Customer Order History

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view a customer's order history,  
So that I can see their past purchases.

---

## Acceptance Criteria

### AC1: View Order History
**Given** I select a customer  
**When** I view their details  
**Then** I see a list of their orders with dates and totals

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers/{customerId}/orders`
- Response: `PagedResponse<OrderSummaryResponse>`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerService.java`

### Frontend (Angular)

**Components:**
- Order history modal
- List of orders with date, total, status

**Files:**
- `frontend/angular/src/app/features/customers/customer-detail/customer-detail.component.ts`

---

## Dependencies

- Preceded By: 2-1-add-new-customer, 5-1-create-order-from-basket
- Followed By: None

---

## Definition of Done

- [ ] Order history endpoint
- [ ] Frontend modal
- [ ] Unit tests passing
