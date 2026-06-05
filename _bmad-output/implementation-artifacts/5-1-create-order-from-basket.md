# Story 5.1: Create Order from Basket

**Epic:** 5 - Order Creation  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to create an order from my basket,  
So that I can finalize a customer's purchase.

---

## Acceptance Criteria

### AC1: Create Order from Basket
**Given** I have items in my basket, a customer selected, and the basket is not empty  
**When** I click "Create Order"  
**Then** an Order is created with status DRAFT  
**And** all basket items become OrderLineItem records on the order  
**And** `orderPointStatus` is set to PENDING on the order  
**And** `totalPrice` and `totalQuantity` are calculated and stored on the order

### AC2: Stock Validation Before Order
**Given** a product or variant in the basket has insufficient stock  
**When** I try to create the order  
**Then** I see an error "Insufficient stock for [product name]"  
**And** the order is not created

### AC3: Stock Deduction on Order
**Given** the order is successfully created  
**When** the order is saved  
**Then** stock quantities are decremented for each item  
**And** for ACCESSORIES: `Product.totalQuantity` is reduced  
**And** for CONTACT_LENS: `ProductVariant.quantity` is reduced for the specific variant  
**And** a `ProductStockEvent` (source: ORDER_DEDUCTION) is created per item

### AC4: Basket Cleared After Order
**Given** the order is successfully created  
**When** the response is returned  
**Then** all basket items are cleared  
**And** the basket becomes empty

### AC5: Voucher Carry-Through
**Given** a basket item has a voucher applied  
**When** the order is created  
**Then** the `VoucherApplication` record is linked to the corresponding order line item  
**And** the voucher status remains as used

### AC6: Order Date and Note
**Given** the order is created  
**When** the order is saved  
**Then** the order date is set to the current timestamp  
**And** the optional note field is stored if provided

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/baskets/convert`
- Request: `{ "customerId": "string", "note": "string" }`
- Response: `ApiResponse<OrderResponse>` with order details

**Entities:**
- `Order` — id (CHAR(36) UUID), customerId (String), totalPrice (int), totalQuantity (int), status (enum `OrderStatus`: DRAFT, CONFIRMED, CANCELLED, RETURNED), orderPointStatus (enum `OrderPointStatus`: PENDING, EARNED, REVERSED), note (String), date (TIMESTAMP), createdAt
- `Cart` — id (CHAR(36) UUID), orderId (String FK), represents the order's line items collection

**Implementation:**
- Atomic transaction: create Order, create Cart/line items, decrement stock, create stock events, clear basket
- `OrderPointStatus` set to `PENDING` on creation (point earning deferred to confirmation — Epic 14)
- Stock decrement uses pessimistic locking (`findByIdForUpdate`) on `ProductVariant` for CONTACT_LENS
- Basket conversion in `BasketService.convertToOrder()` delegates to `OrderService.createOrder()`

**Key Files:**
- `BasketController` — `POST /convert` endpoint
- `BasketService` — orchestration: validate, create order, clear basket
- `OrderService` — `createOrder()` handles order + line items + stock decrement
- `CreateOrderRequest` DTO — customerId, note

### Frontend (Angular)

**Components:**
- "Create Order" button in `BasketComponent`
- Customer must be selected before order creation (phone autocomplete search)
- Loading spinner during order creation
- On success: navigate to order detail or show confirmation, clear basket view

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket, 4-2-view-basket-contents, 4-5-basket-persistence

### Followed By
- 5-2-order-confirmation, 6-1-view-orders, 6-4-view-order-details

---

## Definition of Done

- [ ] `POST /api/v1/baskets/convert` creates order with line items
- [ ] Stock validation before order creation
- [ ] Stock decrement with ProductStockEvent (ORDER_DEDUCTION)
- [ ] `orderPointStatus` set to PENDING on new orders
- [ ] Voucher applications carried through to order line items
- [ ] Basket cleared after successful order
- [ ] Frontend customer selection and order creation flow
- [ ] Unit tests passing
