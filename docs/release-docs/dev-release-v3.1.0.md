# Release Notes & Command History — v3.1.0

---

## v3.1.0 — 2026-04-26

**History Tracking — Customer Order History, Order Status History, Product Inventory History**

Feature release adding full audit-trail history views across the application. Three new paginated history modals are accessible from the customer list, customer detail, order detail, and product detail screens. Two new backend entities record every status transition and every stock change atomically within existing transactions.

### What's New

**Customer Order History**
- New `GET /api/v1/customers/{customerId}/orders` endpoint — paginated list of all orders for a customer, sorted by `created_at` descending
- "View Order History" icon button added to each row in the customer list
- "View Order History" button added to the customer detail card actions
- Displays: Order ID, Status (with color badge), Total Price, Qty, Date, Note

**Order Status History**
- New `OrderStatusEvent` entity — records every status transition (`DRAFT → CONFIRMED → CANCELLED / RETURNED`) with `fromStatus`, `toStatus`, `reason`, and `occurredAt`
- Events recorded atomically in `OrderService.createOrder()` (initial DRAFT) and `OrderService.updateStatus()` (every subsequent transition)
- Events also recorded in `BasketService.convertToOrder()` — the primary basket-to-order conversion path
- New `GET /api/v1/orders/{orderId}/history` endpoint — paginated status event log
- "View Order History" button added to the order detail card actions
- Displays: From Status, To Status, Reason, Date — all status values rendered as color-coded badges matching the order list screen

**Product Inventory History**
- New `ProductStockEvent` entity — records every stock change with `delta`, `source` (`StockEventSource` enum), `sourceReferenceId`, `productId`, `variantId`, and `createdAt`
- `StockEventSource` enum: `INVENTORY_IMPORT`, `INVENTORY_EXPORT`, `ORDER_DEDUCTION`, `ORDER_CANCELLATION`, `VOUCHER_DEDUCTION`, `VOUCHER_REVERSAL`
- Events recorded in `InventoryService`, `OrderService`, `VoucherService`, and `BasketService`
- New `GET /api/v1/products/{productId}/history` endpoint — paginated stock event log with optional `?variantId=` filter
- Response includes computed `quantityBefore` and `quantityAfter` fields (derived from current stock and full event history)
- For `CONTACT_LENS` products: "View Inventory History" button per variant row
- For `ACCESSORIES` products: "View Inventory History" button at the product level
- Displays: Change (color-coded ±delta badge), Prior Qty, New Qty, Source, Reference, Date

**Shared History Modal**
- New `HistoryModalComponent` — standalone Angular Material dialog, reused across all three history types
- Parameterized via `HistoryModalConfig`: title, columns, empty message, `statusKeys` (columns rendered as status badges), and `fetchFn`
- Loading spinner, empty state with inbox icon, error state, alternating row tint, hover highlight
- Pagination with chevron icon buttons, page indicator, and total record count
- Status badge rendering matches the order list screen exactly (DRAFT, CONFIRMED, CANCELLED, RETURNED)

**Translations**
- New `history.json` translation file in both `en/` and `vi/` locales
- Covers all three history types: column labels, titles, empty messages, loading/error/close strings
- Vietnamese terms: "Tồn trước" (Prior Qty), "Tồn sau" (New Qty), "Lịch sử đơn hàng", "Lịch sử trạng thái", "Lịch sử tồn kho"
- `TranslationService` updated to load the `history` module on startup

### What's Fixed

**Regular order items missing from product inventory history**
- Root cause: `BasketService.convertToOrder()` is the primary order creation path used by the frontend. It called `orderService.decrementVariantQuantity()` for stock deduction but never saved `ProductStockEvent` records. Only free gift items (deducted by `VoucherService.applyToBasketItem()`) had history.
- Fix: `BasketService.convertToOrder()` now saves `ProductStockEvent(ORDER_DEDUCTION)` for each paid basket item and `OrderStatusEvent(DRAFT)` for the new order, within the same `@Transactional` boundary.

**RETURNED status badge not styled in history modal**
- Root cause: `statusClass()` method fell through to an empty string for `RETURNED`; `.status-returned` CSS was not included in the modal's stylesheet.
- Fix: `statusClass()` returns `status-badge status-returned` for `RETURNED`; `.status-returned { background: #f3e8ff; color: #7c3aed; }` added to `history-modal.component.scss`.

### Backend Updates

**New Files**
- `db/migration/V22__create_order_status_event_table.sql`
- `db/migration/V23__create_product_stock_event_table.sql`
- `com.oms.order.OrderStatusEvent` — JPA entity
- `com.oms.order.OrderStatusEventRepository`
- `com.oms.order.dto.OrderStatusEventResponse`
- `com.oms.order.dto.OrderSummaryResponse`
- `com.oms.product.ProductStockEvent` — JPA entity
- `com.oms.product.ProductStockEventRepository`
- `com.oms.product.StockEventSource` — enum
- `com.oms.product.dto.ProductStockEventResponse`

**Modified Files**
- `OrderService` — `createOrder()` records `OrderStatusEvent` + `ProductStockEvent`; `updateStatus()` records `OrderStatusEvent`; new `getStatusHistory()` method
- `OrderController` — new `GET /{orderId}/history` endpoint
- `CustomerService` — new `getOrderHistory()` method; `OrderRepository` injected
- `CustomerController` — new `GET /{customerId}/orders` endpoint
- `OrderRepository` — new `findByCustomerIdOrderByCreatedAtDesc()` method
- `InventoryService` — `processInventory()` records `ProductStockEvent` per row
- `VoucherService` — `applyToBasketItem()` records `VOUCHER_DEDUCTION`; `reverseApplicationsForOrder()` records `VOUCHER_REVERSAL`
- `BasketService` — `convertToOrder()` records `OrderStatusEvent(DRAFT)` + `ProductStockEvent(ORDER_DEDUCTION)` per paid item
- `ProductService` — new `getInventoryHistory()` method with `quantityBefore`/`quantityAfter` computation
- `ProductController` — new `GET /{productId}/history` endpoint

### Frontend Updates

**New Files**
- `features/history/history.model.ts` — `OrderSummary`, `OrderStatusEvent`, `ProductStockEvent` interfaces
- `features/history/history.service.ts` — `getCustomerOrders()`, `getOrderStatusHistory()`, `getProductInventoryHistory()`
- `shared/components/history-modal/history-modal.component.ts`
- `shared/components/history-modal/history-modal.component.html`
- `shared/components/history-modal/history-modal.component.scss`
- `assets/i18n/en/history.json`
- `assets/i18n/vi/history.json`

**Modified Files**
- `core/services/translation.service.ts` — `history` module registered
- `features/customers/customer-list/customer-list.component.ts` — "View Order History" button + `viewOrderHistory()` method
- `features/customers/customer-list/customer-list.component.html` — `actions` column with history icon button
- `features/customers/customer-detail/customer-detail.component.ts` — `viewOrderHistory()` method
- `features/customers/customer-detail/customer-detail.component.html` — "View Order History" button in card actions
- `features/orders/order-detail/order-detail.component.ts` — `viewOrderHistory()` method
- `features/orders/order-detail/order-detail.component.html` — "View Order History" button in card actions
- `features/products/product-detail/product-detail.component.ts` — `viewVariantHistory()` + `viewProductHistory()` methods
- `features/products/product-detail/product-detail.component.html` — history icon per variant row; product-level button for accessories

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V22 | `V22__create_order_status_event_table.sql` | Creates `order_status_event` table with indexes on `order_id` and `occurred_at` |
| V23 | `V23__create_product_stock_event_table.sql` | Creates `product_stock_event` table with indexes on `product_id`, `variant_id`, and `created_at` |

### Testing

- Backend: 170 tests passing
- Frontend: TypeScript compilation succeeds with no errors; Angular build succeeds

---

## Command History

### Phase 13 — v3.1.0 Implementation

#### Spec Creation — History Tracking Feature

**Feature:** `history-tracking`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add customer order history, order status history, and product inventory history with pagination, sorted by created time descending.

**Spec Refinements during requirements:**
- `OrderStatusEvent` entity introduced to record every status transition atomically
- `ProductStockEvent` entity introduced with `StockEventSource` enum covering all 6 stock-change origins
- `CONTACT_LENS` vs `ACCESSORIES` distinction captured: per-variant history vs product-level history
- Data integrity requirement added: events must be persisted within the same transaction as the triggering operation

**Spec Refinements during design:**
- Shared `HistoryModalComponent` with `fetchFn` strategy pattern chosen to avoid duplicating three near-identical modals
- `quantityBefore` / `quantityAfter` computed server-side from full event history + current stock
- `statusKeys` config field added to `HistoryModalConfig` to drive status badge rendering per column
- `BasketService.convertToOrder()` identified as the primary order creation path (not `OrderService.createOrder()`) — event recording added to both paths

**Output:**
- `.kiro/specs/history-tracking/requirements.md` — 12 requirements
- `.kiro/specs/history-tracking/design.md` — architecture, entities, endpoints, 9 correctness properties, testing strategy
- `.kiro/specs/history-tracking/tasks.md` — 19 tasks

**Spec Execution:**
- Task 1: Flyway V22 + V23 migrations created
- Tasks 2–3: `OrderStatusEvent`, `ProductStockEvent`, `StockEventSource`, repositories, and DTOs created
- Tasks 4–5: `CustomerService`/`CustomerController` + `OrderService`/`OrderController` history endpoints
- Task 6: Checkpoint — 170 tests passing (5 test files updated to add `OrderStatusEventRepository` mock)
- Tasks 7–9: `ProductStockEvent` recording in `InventoryService`, `OrderService`, `VoucherService`
- Task 10: `ProductService`/`ProductController` inventory history endpoint
- Task 12: Checkpoint — 170 tests passing (2 test files updated to add `ProductStockEventRepository` mock)
- Tasks 13–14: `HistoryService`, `history.model.ts`, `HistoryModalComponent`
- Tasks 15–18: History buttons wired into `CustomerListComponent`, `CustomerDetailComponent`, `OrderDetailComponent`, `ProductDetailComponent`
- Task 19: Final checkpoint — 170 backend tests passing; Angular build succeeds

**Post-implementation fixes:**
- Bug: Regular order items had no inventory history — `BasketService.convertToOrder()` was not recording events; fixed by injecting `ProductStockEventRepository` + `OrderStatusEventRepository` into `BasketService`
- Bug: RETURNED status badge unstyled in history modal — `statusClass()` fallthrough fixed; `.status-returned` CSS added to modal stylesheet
- Enhancement: `quantityBefore` / `quantityAfter` added to `ProductStockEventResponse` and computed in `ProductService.getInventoryHistory()`
- Enhancement: Full i18n support added — `history.json` in `en/` and `vi/`; all column labels and titles use `TranslationService`

---

## Final Sprint Status (v3.1.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| History Tracking | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Flyway migrations added:** V22, V23
**New backend entities:** `OrderStatusEvent`, `ProductStockEvent`
**New REST endpoints:** 3 (`/customers/{id}/orders`, `/orders/{id}/history`, `/products/{id}/history`)
**New frontend components:** `HistoryModalComponent`, `HistoryService`
**Translation files added:** `en/history.json`, `vi/history.json`
**Backend tests:** 170 passing
**Frontend build:** No TypeScript errors
