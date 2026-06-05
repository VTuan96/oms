# Story 6.5: Update Order Line Items

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to update order line item quantities,  
So that I can correct mistakes before the order is finalized.

---

## Acceptance Criteria

### AC1: Update Quantity
**Given** I view a DRAFT order's line items  
**When** I change a quantity and save  
**Then** the line total is recalculated  
**And** the order's `totalPrice` and `totalQuantity` are recalculated

### AC2: Stock Validation on Quantity Change
**Given** I try to increase a quantity beyond available stock  
**When** I save  
**Then** I see an error "Insufficient stock for [product name]"  
**And** the quantity is not changed

### AC3: Prevent Modification of Non-Draft Orders
**Given** an order has status CONFIRMED, CANCELLED, or RETURNED  
**When** I try to edit line items  
**Then** the edit controls are disabled/hidden  
**And** no modification is possible

### AC4: Remove Line Item
**Given** I view a DRAFT order with multiple line items  
**When** I remove a line item  
**Then** the item is deleted  
**And** order totals are recalculated  
**And** stock is restored for the removed item

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `PUT /api/v1/orders/{orderId}/items/{itemId}` — update quantity
  - Request: `{ "quantity": int }`
  - Response: `ApiResponse<OrderDetailResponse>` (full order detail)
- `DELETE /api/v1/orders/{orderId}/items/{itemId}` — remove line item
  - Response: `ApiResponse<OrderDetailResponse>` (full order detail)

**Implementation:**
- Only allowed when `order.status == DRAFT`
- Stock validation: check ProductVariant (CONTACT_LENS) or Product.totalQuantity (ACCESSORIES)
- On quantity decrease: restore excess stock, create `ProductStockEvent` (ORDER_CANCELLATION source for restored qty)
- On quantity increase: decrement additional stock, create `ProductStockEvent` (ORDER_DEDUCTION)
- On item removal: restore full quantity, create `ProductStockEvent` (ORDER_CANCELLATION)
- Recalculate `order.totalPrice` and `order.totalQuantity` after any change

**Key Files:**
- `OrderController` — PUT and DELETE item endpoints
- `OrderService` — `updateLineItemQuantity()`, `removeLineItem()`, `recalculateOrderTotals()`

### Frontend (Angular)

**Components:**
- Editable quantity field on each line item row (only for DRAFT orders)
- "Remove" button per line item (only for DRAFT orders)
- Save/Cancel buttons for quantity changes
- Loading spinner during save

---

## Dependencies

### Preceded By
- 6-4-view-order-details

### Followed By
- 6-6-finalize-order

---

## Definition of Done

- [ ] `PUT /api/v1/orders/{orderId}/items/{itemId}` update quantity
- [ ] `DELETE /api/v1/orders/{orderId}/items/{itemId}` remove line item
- [ ] Stock validation and restoration on changes
- [ ] Order totals recalculated after changes
- [ ] Only DRAFT orders editable
- [ ] Frontend edit controls conditional on status
- [ ] Unit tests passing
