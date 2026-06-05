# Story 9.4: Stock Event Source Enum

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want every stock change event tagged with a source category,  
So that users can understand why inventory levels changed.

---

## Acceptance Criteria

### AC1: Six Source Categories
**Given** a stock change occurs  
**When** the `ProductStockEvent` is created  
**Then** it is tagged with one of these sources:
- `INVENTORY_IMPORT` — stock added via XLSX import
- `INVENTORY_EXPORT` — stock deducted via XLSX export
- `ORDER_DEDUCTION` — stock deducted when order is created
- `ORDER_CANCELLATION` — stock restored when order is cancelled or returned
- `VOUCHER_DEDUCTION` — stock deducted when a FREE_PRODUCT voucher is applied
- `VOUCHER_REVERSAL` — stock restored when a FREE_PRODUCT voucher is removed or order cancelled

### AC2: Source Visible in History UI
**Given** I am viewing the product stock history  
**When** I look at each event  
**Then** the source is displayed as a human-readable label (e.g., "Inventory Import", "Order Deduction")

---

## Technical Requirements

### Backend (Spring Boot)

**Enum:**
```java
public enum StockEventSource {
    INVENTORY_IMPORT,
    INVENTORY_EXPORT,
    ORDER_DEDUCTION,
    ORDER_CANCELLATION,
    VOUCHER_DEDUCTION,
    VOUCHER_REVERSAL
}
```

**Implementation:**
- Serialized as string in database (`@Enumerated(EnumType.STRING)`)
- Used in `ProductStockEvent.source` field
- Each source corresponds to a specific code path that changes stock:
  - `InventoryService.processImport()` → INVENTORY_IMPORT
  - `InventoryService.processExport()` → INVENTORY_EXPORT
  - `OrderService.createOrder()` → ORDER_DEDUCTION
  - `OrderService.restoreStockOnCancellation()` → ORDER_CANCELLATION
  - `VoucherService.applyVoucher()` → VOUCHER_DEDUCTION
  - `VoucherService.removeVoucher()` / `reverseApplicationsForOrder()` → VOUCHER_REVERSAL

**Key Files:**
- `StockEventSource` enum in `com.oms.product` package

---

## Dependencies

### Preceded By
- 3-1-add-new-product

### Followed By
- 3-6-track-product-stock, 9-3-product-stock-history, 8-1-xlsx-import, 8-2-xlsx-export, 6-6-finalize-order, 11-4-voucher-application-in-basket

---

## Definition of Done

- [ ] `StockEventSource` enum with 6 values
- [ ] Serialized as string in database
- [ ] Used consistently across all stock-changing operations
- [ ] Human-readable labels in API responses
- [ ] Unit tests passing
