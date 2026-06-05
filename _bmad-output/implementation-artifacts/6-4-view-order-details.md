# Story 6.4: View Order Details

**Epic:** 6 - Order Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view order details,  
So that I can see all line items, customer info, applied vouchers, and totals.

---

## Acceptance Criteria

### AC1: View Order Detail
**Given** I select an order from the list  
**When** the detail view loads  
**Then** I see: customer name, order date, status, note, total price, total quantity

### AC2: View Line Items
**Given** I am on the order detail view  
**When** I look at the line items section  
**Then** I see each item with: product name, product code, variant power (if CONTACT_LENS), quantity, unit price, line total

### AC3: View Applied Vouchers
**Given** an order line item has a voucher applied  
**When** I view the order detail  
**Then** I see the voucher code, voucher type, discount amount, and original price for that item

### AC4: Order Status History Link
**Given** I am on the order detail view  
**When** I click "View Status History"  
**Then** a modal opens showing the order status event log

### AC5: Order Actions
**Given** I am on the order detail view  
**When** the order status is DRAFT  
**Then** I see action buttons: "Confirm Order" and "Cancel Order"  
**And** when status is CONFIRMED, I see "Return Order"

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/orders/{id}` — full order detail
- Response: `ApiResponse<OrderDetailResponse>` containing:
  - orderId, customerName, customerId, date, status, note, totalPrice, totalQuantity, orderPointStatus
  - `items[]` — each with: id, productName, productCode, variantId (nullable), variantPower (nullable), quantity, unitPrice, lineTotal
  - `items[].appliedVoucher` — nullable, with: voucherCode, voucherType, discountType, discountAmount, originalPrice

**Key Files:**
- `OrderController` — GET detail endpoint
- `OrderService` — `getOrderDetail()` builds `OrderDetailResponse` with line items and voucher data
- `OrderDetailResponse` DTO — nested item and voucher response objects

### Frontend (Angular)

**Components:**
- `OrderDetailComponent` — order header (customer, date, status, note, totals) + line items table
- Voucher info displayed inline per item (discount badge with amount)
- "View Status History" button opens `OrderStatusHistoryComponent` modal
- Action buttons conditional on order status

---

## Dependencies

### Preceded By
- 6-1-view-orders, 5-1-create-order-from-basket

### Followed By
- 6-5-update-order-line-items, 6-6-finalize-order, 9-2-order-status-history

---

## Definition of Done

- [ ] `GET /api/v1/orders/{id}` returns full detail with line items
- [ ] Applied voucher info per line item
- [ ] Status badge and action buttons (Confirm, Cancel, Return)
- [ ] Frontend order detail view with line items table
- [ ] Status history modal link
- [ ] Unit tests passing
