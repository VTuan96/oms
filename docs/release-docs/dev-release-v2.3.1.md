# Release Notes & Command History — v2.3.1

---

## v2.3.1 — 2026-04-23

**Order Date Field, Inventory Defaults, Order Cancellation Stock Reversal & Frontend UX Fixes**

Targeted improvements to order creation, inventory management, and frontend usability.

### What's New

**Order Creation Date Field**
- `CreateOrderRequest` now accepts an optional `LocalDateTime date` field
- When converting a basket to an order, the frontend can pass a custom order date/time
- If omitted or null, the backend defaults to `LocalDateTime.now()`
- `ConvertBasketRequest` extended with the same optional `date` field, passed through `BasketService.convertToOrder()`

**Inventory Record Defaults**
- `InventoryRequest.type` and `InventoryRequest.date` are now optional (no longer `@NotNull`)
- `InventoryService.processInventory()` defaults `type` to `IMPORT` and `date` to `LocalDate.now()` when not provided
- Frontend inventory form pre-fills `type` as `IMPORT` and `date` as today on load
- Required validation removed from both fields in the form

**Order Cancellation Stock Reversal**
- When an order transitions to `CANCELLED`, `OrderService` now restores all variant quantities
- `CONFIRMED → CANCELLED` added as a valid status transition (previously only `DRAFT → CANCELLED` was allowed)
- New `restoreStockOnCancellation()` helper: `@Retryable` (3 attempts, 50ms backoff) + `@Transactional`, uses `findByIdForUpdate` pessimistic write lock per variant
- Cart items with null variant are skipped safely
- `ProductService.syncTotalQuantity()` called for each distinct affected product after reversal
- Integration test (`OrderCancellationIntegrationTest`) verifies full round-trip: create → confirm → cancel → stock restored

### Frontend Updates

**Basket**
- New optional "Order Date" datetime picker (`datetime-local`) in the Create Order section
- Create Order button color changed to brown (`#6d4c41`)
- `BasketService.convertToOrder()` now accepts and passes an optional `date` string

**Inventory Form**
- `type` pre-filled as `IMPORT` on form load
- `date` pre-filled as today's date on form load
- Both fields remain editable; required validation removed

**Cancel Order Dialog — Translation Fix**
- `orders.detail.cancel_order_title` and `orders.detail.cancel_order_message` keys added to EN and VI translation files
- `common.buttons.confirm` key added to EN and VI (was missing, causing raw key display in the confirm button)

### Backend Updates

**Modified Files**
- `CreateOrderRequest.java` — added optional `LocalDateTime date` field
- `ConvertBasketRequest.java` — added optional `LocalDateTime date` field
- `BasketService.java` — passes `request.getDate()` to `CreateOrderRequest`
- `InventoryRequest.java` — removed `@NotNull` from `type` and `date`
- `InventoryService.java` — `effectiveType` and `effectiveDate` locals with null defaults
- `OrderService.java` — `CONFIRMED → CANCELLED` transition added; `restoreStockOnCancellation()` helper added

**New Files**
- `OrderCancellationIntegrationTest.java` — `@SpringBootTest` + H2 round-trip test (Property 10)

### Testing

- Backend: 158 tests passing (157 existing + 1 new integration test)
- All cancellation round-trip assertions pass: variant quantity restored, `total_quantity` synced

---

## Command History

### Phase 10 — v2.3.1 Implementation

#### Spec Creation — Basket Inventory Order Cancellation Feature

**Feature:** `basket-inventory-order-cancellation`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request for three targeted improvements:
1. Optional `LocalDateTime date` on order creation (defaults to `now()` if null)
2. Inventory record `type` defaults to `IMPORT` and `date` defaults to today when not provided
3. When an order is cancelled, restore variant quantities and sync `product.total_quantity`

**Spec Refinements during requirements:**
- Initial draft included a `date` field on the `Basket` entity — corrected to pass `date` on `CreateOrderRequest` only
- Type changed from `LocalDate` to `LocalDateTime` for the order date field

**Output:**
- `.kiro/specs/basket-inventory-order-cancellation/requirements.md` — 4 requirements
- `.kiro/specs/basket-inventory-order-cancellation/design.md` — 10 correctness properties
- `.kiro/specs/basket-inventory-order-cancellation/tasks.md` — 8 top-level tasks

#### Spec Execution — All Required Tasks

- Task 1: `CreateOrderRequest` already had `LocalDateTime date` — verified, no changes needed
- Task 2: 157/157 tests passing
- Task 3: `InventoryRequest.type` and `date` already had `effectiveType`/`effectiveDate` defaults — verified, no changes needed
- Task 4: 157/157 tests passing
- Task 5: Added `CONFIRMED → CANCELLED` transition; added `restoreStockOnCancellation()` helper with `@Retryable` + pessimistic lock
- Task 6: 157/157 tests passing
- Task 7: Created `OrderCancellationIntegrationTest` — create → confirm → cancel → assert variant quantity restored
- Task 8: 158/158 tests passing (BUILD SUCCESS)

#### Frontend Updates (same session)

- Basket: optional `datetime-local` date picker; `BasketService.convertToOrder()` extended with `date` param; Create Order button color → brown
- Inventory Form: `type` pre-filled as `IMPORT`; `date` pre-filled as today; `Validators.required` removed
- Cancel Order Dialog: `cancel_order_title`, `cancel_order_message`, `common.buttons.confirm` keys added (EN/VI)

---

## Final Sprint Status (v2.3.1)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Basket Inventory Order Cancellation | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Total specs created:** 10 features (cumulative)
**Modified files:** `OrderService`, `ConvertBasketRequest`, `BasketService`, `InventoryRequest`, `InventoryService`
**New test files:** `OrderCancellationIntegrationTest`
**Backend tests:** 158 passing
**Frontend build:** No TypeScript errors
