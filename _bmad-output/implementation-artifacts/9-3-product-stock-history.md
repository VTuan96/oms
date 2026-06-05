# Story 9.3: Product Stock History

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view a product's stock change history,  
So that I can understand why and when inventory levels changed.

---

## Acceptance Criteria

### AC1: View Stock History
**Given** a product has had stock changes (imports, exports, order deductions, cancellations, voucher operations)  
**When** I click "View Stock History" on the product  
**Then** I see a chronological log of all `ProductStockEvent` records with: timestamp, source type, quantity change (+/-), variant power (if CONTACT_LENS)

### AC2: Stock Event on Every Change
**Given** any operation changes product or variant stock  
**When** the stock is updated  
**Then** a `ProductStockEvent` is created with the correct source and delta quantity

### AC3: Variant-Level History
**Given** a CONTACT_LENS product has multiple variants  
**When** I view stock history  
**Then** events are filterable by variant (or show all variants)

### AC4: Paginated Results
**Given** a product has many stock events  
**When** I view the history  
**Then** results are paginated (default 20 per page)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products/{productId}/history?variantId={id}&page={n}&size={n}`
- Response: `PagedResponse<ProductStockEventResponse>`

**Entities:**
- `ProductStockEvent` — id (CHAR(36) UUID), productId (String), variantId (String, nullable), quantity (int), source (enum `StockEventSource`: INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL), createdAt (TIMESTAMP)

**Implementation:**
- Events created at every stock-changing operation across the codebase:
  - `InventoryService` — INVENTORY_IMPORT, INVENTORY_EXPORT
  - `OrderService` — ORDER_DEDUCTION (on order creation), ORDER_CANCELLATION (on stock restoration)
  - `BasketService` / `VoucherService` — VOUCHER_DEDUCTION, VOUCHER_REVERSAL
- Query by productId with optional variantId filter, sorted by createdAt descending
- `StockEventSource` enum displayed as human-readable labels in the API response

**Key Files:**
- `ProductController` — `GET /{id}/history` endpoint
- `ProductService` — `getStockHistory()` method
- `ProductStockEvent` entity, `ProductStockEventRepository` — `findByProductIdOrderByCreatedAtDesc()`

### Frontend (Angular)

**Components:**
- `ProductStockHistoryComponent` — modal/dialog triggered from product detail or list
- Table with columns: timestamp, source label, quantity change (colored +/-), variant power (if applicable)
- Optional variant filter dropdown for CONTACT_LENS products
- Pagination within modal

---

## Dependencies

### Preceded By
- 3-6-track-product-stock, 9-4-stock-event-source-enum

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/products/{id}/history` with optional variantId filter
- [ ] ProductStockEvent created at every stock-changing operation
- [ ] Source labels displayed as human-readable text
- [ ] Frontend stock history modal with variant filter
- [ ] Unit tests passing
