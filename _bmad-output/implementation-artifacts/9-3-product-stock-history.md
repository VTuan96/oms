# Story 9.3: Product Stock History

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view a product's stock history,  
So that I can track inventory changes.

---

## Acceptance Criteria

### AC1: Stock History
**Given** a product has stock changes  
**When** I view the product inventory history  
**Then** I see a log of all stock events with source and quantity

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/products/{productId}/history`

**Entity:**
- ProductStockEvent (id, productId, variantId, quantity, source, createdAt)
- StockEventSource enum: INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/ProductController.java`
- `backend/spring-boot/src/main/java/com/oms/product/ProductStockEvent.java`

---

## Definition of Done

- [ ] Stock history endpoint
- [ ] ProductStockEvent entity
- [ ] StockEventSource enum
- [ ] Unit tests passing
