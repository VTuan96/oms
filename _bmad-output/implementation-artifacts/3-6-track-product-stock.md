# Story 3.6: Track Product Stock

**Epic:** 3 - Product Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to see current stock levels and track changes,  
So that I can manage inventory effectively.

---

## Acceptance Criteria

### AC1: View Stock Levels in Product List
**Given** I view the product list  
**When** I look at the stock columns  
**Then** I see accurate current stock quantities  
**And** CONTACT_LENS products show variant count and total quantity across variants  
**And** ACCESSORIES products show `totalQuantity` directly

### AC2: Stock History per Product
**Given** a product has had stock changes (imports, orders, voucher deductions)  
**When** I view the product's inventory history  
**Then** I see a log of all stock events with timestamp, source type, quantity change, and running balance

### AC3: Stock History per Variant
**Given** a CONTACT_LENS product has variants with stock changes  
**When** I view variant-level stock history  
**Then** I see events filtered to the specific variant

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `GET /api/v1/products/{id}/history?page={n}&size={n}` — stock event history for a product
- Response: `PagedResponse<ProductStockEventResponse>` with fields: id, productId, variantId (nullable), quantity, source (enum), createdAt

**Entities:**
- `ProductStockEvent` — id (CHAR(36) UUID), productId (String), variantId (String, nullable), quantity (int), source (enum `StockEventSource`: INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL), createdAt (TIMESTAMP)
- `StockEventSource` enum — 6 values representing the reason for the stock change

**Implementation:**
- Stock events created whenever stock changes: order creation (ORDER_DEDUCTION), order cancellation (ORDER_CANCELLATION), XLSX import (INVENTORY_IMPORT), XLSX export (INVENTORY_EXPORT), voucher application (VOUCHER_DEDUCTION), voucher reversal (VOUCHER_REVERSAL)
- Events for CONTACT_LENS products include `variantId` to track per-variant changes
- Events for ACCESSORIES products have `variantId = null`

**Key Files:**
- `ProductStockEvent` entity in `com.oms.product` package
- `ProductStockEventRepository` — `JpaRepository` with `findByProductIdOrderByCreatedAtDesc()` query
- `StockEventSource` enum in `com.oms.product` package
- `ProductController` — history endpoint
- `ProductService` — `getStockHistory()` method

### Frontend (Angular)

**Components:**
- Stock history modal/dialog accessible from product detail or product list row action
- Table showing timestamp, source label, quantity change (+/-), variant (if applicable)
- Pagination for large histories

---

## Dependencies

### Preceded By
- 3-1-add-new-product
- 9-4-stock-event-source-enum

### Followed By
- 9-3-product-stock-history

---

## Definition of Done

- [ ] `GET /api/v1/products/{id}/history` endpoint with pagination
- [ ] `ProductStockEvent` entity with all 6 source types
- [ ] Stock events created on all stock-changing operations
- [ ] Frontend stock history modal
- [ ] Unit tests passing
