# Story 5.2: Order Confirmation

**Epic:** 5 - Order Creation  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to see order confirmation after creating an order,  
So that I know the order was placed successfully and can review the details.

---

## Acceptance Criteria

### AC1: Confirmation Display
**Given** I have just created an order from the basket  
**When** the order is saved successfully  
**Then** I see a confirmation with the order ID, customer name, item count, and total amount

### AC2: Navigate to Order Details
**Given** I see the order confirmation  
**When** I click "View Order"  
**Then** I am navigated to the order detail screen for that order

### AC3: Basket Cleared
**Given** the order is confirmed  
**When** I return to the basket screen  
**Then** the basket is empty

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `POST /api/v1/baskets/convert` returns the full `OrderResponse` in the response body
- Response includes: orderId, customerName, totalPrice, totalQuantity, status (DRAFT), items summary

**Key Files:**
- `OrderResponse` DTO — orderId, customerName, totalPrice, totalQuantity, status, note, date
- `OrderService` — `toResponse()` mapping from Order entity

### Frontend (Angular)

**Components:**
- After successful order creation: show success toast/snackbar with order summary
- Navigate to order detail view (`/orders/{orderId}`)
- Basket view resets to empty state

**Key Files:**
- `BasketComponent` — handles success response, navigation
- `OrderDetailComponent` — displays order details (receives order ID via route param)

---

## Dependencies

### Preceded By
- 5-1-create-order-from-basket

### Followed By
- 6-4-view-order-details

---

## Definition of Done

- [ ] Order creation response includes order summary
- [ ] Frontend success notification after order creation
- [ ] Navigation to order detail screen
- [ ] Basket cleared after order
- [ ] Unit tests passing
