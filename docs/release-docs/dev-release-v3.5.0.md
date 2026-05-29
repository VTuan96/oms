# Release Notes — v3.5.0

---

## v3.5.0 — 2026-05-03

**Bugfix: 100% DISCOUNT Voucher — Stock Deduction Skip + Admin Repair Tool**

Patch release fixing a bug where a `DISCOUNT` voucher that reduced a cart item's price to exactly 0 caused stock deduction to be skipped on order conversion. Includes an admin scan-and-repair tool to retroactively fix affected orders already in the database.

---

### What's Fixed

**Bug: 100% DISCOUNT voucher skips stock deduction on order conversion**

When a `DISCOUNT` voucher reduced a basket item's price to 0, the stock deduction block in `BasketService.convertToOrder` was gated on `basket.getPrice() > 0`. A 0-price item caused by a full discount was incorrectly treated as a complimentary free-gift item, so:

- `ProductVariant.quantity` was not decremented (for `CONTACT_LENS` items)
- `Product.total_quantity` was not decremented (for `CONTACT_LENS` and `ACCESSORIES` items)
- No `ProductStockEvent` with source `ORDER_DEDUCTION` was created

**Root cause:** `price == 0` was used as a proxy to identify free-gift items (`FREE_PRODUCT` voucher), but `DISCOUNT` vouchers can also legitimately reduce price to 0. The fix introduces an `isFreeGift(Basket)` helper in `BasketService` that checks `VoucherApplication.voucherType` instead of relying on price alone.

**Also fixed:** `BasketService.toResponse` had the same price-as-type proxy — a 0-price `DISCOUNT`-voucher item was displayed with the original product price instead of 0.

---

### What's New

**Admin: Broken Order Scan & Repair**

A new admin tool allows scanning for orders affected by the stock deduction bug and selectively repairing them.

**Backend — `GET /api/v1/admin/orders/broken-stock`**
- Scans all orders for cart items where: `price == 0` AND `voucherType == DISCOUNT` AND either:
  - no `ProductStockEvent(ORDER_DEDUCTION)` exists for that order + product + variant, **or**
  - the stock event exists but `product.total_quantity` does not match the sum of all variant quantities (out-of-sync `total_quantity`)
- Returns a list of broken orders with affected items, including a specific reason per item:
  - `"Voucher "X" reduced price to 0 but stock deduction was skipped"` — missing stock event only
  - `"Voucher "X" reduced price to 0 but stock deduction was skipped; product total_quantity is also out of sync with variant quantities"` — both missing
  - `"Voucher "X" stock event exists but product total_quantity is out of sync with variant quantities"` — partial repair (event exists but sync was missed)

**Backend — `POST /api/v1/admin/orders/repair-stock`**
- Accepts `{ "orderIds": ["id1", "id2"] }`
- For each broken cart item:
  - If stock event is missing: deducts variant quantity (for `CONTACT_LENS`) or `total_quantity` (for `ACCESSORIES`) and creates the missing `ProductStockEvent` with source `ORDER_DEDUCTION`
  - After all variant deductions for an order, calls `syncTotalQuantity()` to recompute `product.total_quantity = sum(variant quantities)` for all affected `CONTACT_LENS` products
  - If stock event already exists but `total_quantity` is still out of sync: still runs `syncTotalQuantity()` to correct it without double-deducting
- Fully idempotent — skipped items are reported in `skippedCount`; `total_quantity` sync is always safe to re-run

**Frontend — Order List: Admin Stock Repair panel**
- Scan button at the top of the order list page
- Results table showing broken orders with order ID, customer, date, and per-item reason
- Checkbox selection with Select All / Deselect All
- "Fix Selected Orders" button triggers the repair endpoint and refreshes the list

---

### Backend Changes

**Modified Files**
- `BasketService` — added `isFreeGift(Basket)` helper; replaced `price > 0` guards in `toResponse` and `convertToOrder` with `isFreeGift`-based logic
- `ProductStockEventRepository` — added `existsBySourceReferenceIdAndSourceAndProductIdAndVariantId` derived query for idempotency checks
- `AdminOrderRepairService` — scan now also detects `total_quantity` mismatch for `CONTACT_LENS` products; repair now calls `productService.syncTotalQuantity()` after variant deductions to keep `total_quantity` in sync; injected `ProductService`

**New Files**
- `AdminOrderRepairService` — `scanBrokenOrders()` and `repairOrders(List<String>)` methods
- `AdminOrderRepairController` — `GET /api/v1/admin/orders/broken-stock`, `POST /api/v1/admin/orders/repair-stock`
- `dto/BrokenOrderResponse` — order-level scan result DTO
- `dto/BrokenCartItemInfo` — per-item scan result DTO (includes `reason` field)
- `dto/RepairResultResponse` — repair outcome DTO (`repairedCount`, `skippedCount`, item ID lists)
- `dto/RepairOrdersRequest` — repair request DTO

### Frontend Changes

**Modified Files**
- `order.service.ts` — added `BrokenCartItemInfo`, `BrokenOrderResult`, `RepairResult` interfaces; `scanBrokenOrders()` and `repairOrders()` methods
- `order-list.component.ts` — imported `BrokenOrderRepairComponent`
- `order-list.component.html` — `<app-broken-order-repair />` placed at top of page
- `i18n/en/orders.json` — added `repair` section (14 keys)
- `i18n/vi/orders.json` — added `repair` section (14 keys, Vietnamese)

**New Files**
- `broken-order-repair/broken-order-repair.component.ts` — standalone `OnPush` component with signals
- `broken-order-repair/broken-order-repair.component.html` — scan/repair UI
- `broken-order-repair/broken-order-repair.component.scss` — panel styles

---

### Testing

- Backend: 194 tests passing (0 failures, 0 errors)
- Frontend: Angular build exits 0, no TypeScript errors
- Property tests:
  - `VoucherDiscountBugExplorationTest` (4 tests) — confirms display and stock deduction bugs are fixed
  - `VoucherDiscountPreservationPropertyTest` (11 tests) — confirms no regressions for positive-price, `FREE_PRODUCT`, and partial-discount items
  - `BrokenOrderScanBugConditionTest` (5 tests) — confirms scan correctly identifies broken orders and excludes non-broken ones
  - `BrokenOrderRepairPreservationTest` (4 tests) — confirms repair is idempotent and does not affect non-broken orders
