# Release Notes & Command History — v2.4.0

---

## v2.4.0 — 2026-04-25

**Voucher Module, Product Type Classification & Order Details Voucher Display Fix**

Major feature release introducing a full voucher module with per-basket-item discount and free-product vouchers, product type classification (Contact Lens vs Accessories), and a bugfix ensuring voucher data is correctly displayed in order details.

### What's New

**Product Type Classification**
- `Product` entity gains a `type` field (`CONTACT_LENS` / `ACCESSORIES`) — non-nullable, defaults to `CONTACT_LENS` for all existing products (Flyway V13)
- `CONTACT_LENS` products: require at least one power variant; `totalQuantity` is auto-computed from variant sum
- `ACCESSORIES` products: no variants required; `totalQuantity` set directly; `syncTotalQuantity` is a no-op
- Product filter endpoint accepts optional `type` query parameter
- Product list UI: new Type column with human-readable labels, type filter dropdown (All / Contact Lens / Accessories)
- Product form UI: type selector defaults to `CONTACT_LENS`; switching type shows/hides variant management vs direct quantity input
- CSV import (XLSX): column 7 now specifies product type — `CONTACT_LENS` rows parse power + variant quantity; `ACCESSORIES` rows skip power and set `totalQuantity` directly

**Voucher Module (Backend)**
- New `com.oms.voucher` package: `Voucher`, `VoucherApplication`, `VoucherService`, `VoucherController`, `VoucherRepository`, `VoucherApplicationRepository`
- `VoucherType`: `DISCOUNT` (reduces basket item price) / `FREE_PRODUCT` (adds a free product to basket)
- `VoucherStatus`: `ACTIVE` / `USED` / `EXPIRED`
- `DiscountType`: `FIXED` (subtract fixed amount, min 0) / `PERCENTAGE` (floor(price × value / 100))
- Voucher CRUD: `POST /vouchers`, `GET /vouchers`, `GET /vouchers/{code}`, `PUT /vouchers/{code}`, `DELETE /vouchers/{code}`
- Apply/remove voucher on basket item: `POST /basket/{itemId}/voucher`, `DELETE /basket/{itemId}/voucher`
- Validation: unique code, date range (`validUntil >= validFrom`), PERCENTAGE range [1–100], `freeProductQuantity >= 1`, sufficient stock for FREE_PRODUCT, one voucher per basket item
- `VoucherApplication` immutable benefit snapshot: all benefit fields copied at application time — future voucher edits do not affect existing applications
- Voucher carry-through to order: `VoucherApplication` FK transferred from basket item to cart item on basket-to-order conversion
- Order cancellation reversal: `VoucherService.reverseApplicationsForOrder()` restores prices, inventory, and voucher status to `ACTIVE` in a single transaction
- Flyway migrations: V13 (product type), V14 (voucher table), V15 (voucher_application table), V16 (basket extensions: quantity, price, voucher_application_id), V17 (cart voucher_application_id)

**Voucher Module (Frontend)**
- New `features/vouchers/` module: `VoucherListComponent` (table with status badges), `VoucherFormComponent` (create/edit with type-aware fields)
- `VoucherFormComponent`: DISCOUNT branch shows discount type + value; FREE_PRODUCT branch shows product selector — if `CONTACT_LENS` product selected, variant/power selector appears; if `ACCESSORIES`, variant selector hidden
- Basket UI: each basket item row shows "Apply Voucher" button (opens dropdown of ACTIVE vouchers) or applied voucher code + benefit summary + "Remove Voucher" button
- Savings summary section at basket bottom: total discount across all applied vouchers (hidden when no vouchers applied)
- "Vouchers" link added to navbar
- Routes: `/vouchers`, `/vouchers/new`, `/vouchers/:id`
- Full EN/VI i18n coverage for all voucher and product type UI strings

### What's Fixed

**Voucher Not Displayed in Order Details**
- `OrderService.findById()` was missing `@Transactional(readOnly = true)` — Hibernate session closed before lazy-loaded `voucherApplication` could be accessed, returning `null` even when `cart.voucher_application_id` was set in the DB
- Added `@Transactional(readOnly = true)` to `OrderService.findById()`
- Order details price column now shows: original price (struck through) → voucher code + discount badge → final price for DISCOUNT vouchers; FREE_PRODUCT items show a voucher badge with the voucher code

**TransientObjectException on Basket-to-Order Conversion**
- `VoucherApplication.basketItem` held an in-memory reference to the `Basket` after `basket.setVoucherApplication(null)` — Hibernate tried to cascade-flush the basket through that reference on VA save
- Fixed by adding `va.setBasketItem(null)` before `voucherApplicationRepository.save(va)` in `BasketService.convertToOrder()`

**Voucher Edit Form — Contact Lens Power Row Hidden**
- Race condition: `onProductSelected()` called with `freeProductId` before `products` signal populated — `selectedProduct` stayed null, `isContactLens` false, variant row hidden in edit mode
- Fixed `loadProducts()` to re-run `onProductSelected()` after products load if `selectedProduct` is still null

**Order Details — Complimentary Gift Label**
- Free product items (price = 0, matching a `FREE_PRODUCT` voucher's `freeProductId`) now show a green "🎁 Complimentary Gift" badge next to the product name to prevent confusion with user-selected items

### Backend Updates

**New Files**
- `com.oms.voucher`: `Voucher.java`, `VoucherApplication.java`, `VoucherType.java`, `VoucherStatus.java`, `DiscountType.java`, `VoucherRepository.java`, `VoucherApplicationRepository.java`, `VoucherService.java`, `VoucherController.java`
- `com.oms.voucher.dto`: `VoucherRequest.java`, `VoucherUpdateRequest.java`, `VoucherResponse.java`, `VoucherApplicationResponse.java`
- `com.oms.product`: `ProductType.java`
- `db/migration`: `V13__add_product_type.sql`, `V14__create_voucher_table.sql`, `V15__create_voucher_application_table.sql`, `V16__extend_basket_table.sql`, `V17__extend_cart_table.sql`
- `VoucherOrderDetailBugConditionTest.java`, `VoucherOrderDetailPreservationTest.java`

**Modified Files**
- `Product.java`, `ProductRequest.java`, `ProductResponse.java`, `ProductService.java`, `ProductSpecification.java`, `ProductController.java`
- `XlsxParserService.java`, `InventoryService.java`
- `Basket.java`, `BasketService.java`, `BasketController.java`
- `Cart.java`, `OrderService.java`, `CartItemResponse.java`, `basket.dto.VoucherApplicationSummary.java`
- `OrderServiceFilterTest.java`, `BasketConversionTest.java`

### Frontend Updates

**New Files**
- `features/vouchers/voucher.model.ts`, `voucher.service.ts`, `voucher-list/`, `voucher-form/`
- `shared/pipes/product-type-label.pipe.ts`
- `src/assets/i18n/en/vouchers.json`, `vi/vouchers.json`

**Modified Files**
- `product.model.ts`, `product.service.ts`, `product-form.component.*`, `product-list.component.*`
- `basket.model.ts`, `basket.component.*`
- `order-detail.component.*`, `voucher-form.component.ts`
- `app.routes.ts`, `navbar.component.html`
- `src/assets/i18n/en/products.json`, `vi/products.json`, `en/basket.json`, `vi/basket.json`, `en/orders.json`, `vi/orders.json`

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V13 | `V13__add_product_type.sql` | Add `type` column to `product` table (default `CONTACT_LENS`) |
| V14 | `V14__create_voucher_table.sql` | Create `voucher` table |
| V15 | `V15__create_voucher_application_table.sql` | Create `voucher_application` table with snapshot columns |
| V16 | `V16__extend_basket_table.sql` | Add `quantity`, `price`, `voucher_application_id` to `basket` |
| V17 | `V17__extend_cart_table.sql` | Add `voucher_application_id` to `cart` |

### Testing

- Backend: 164 tests passing
- Preservation tests confirm no regressions: orders without vouchers continue to return `voucherApplication: null`
- Frontend: No TypeScript errors

---

## Command History

### Phase 11 — v2.4.0 Implementation

#### Spec Creation — Voucher Module Feature

**Feature:** `voucher-module`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add a full voucher module with per-basket-item discount and free-product vouchers, product type classification (Contact Lens vs Accessories), and type-aware CSV import.

**Spec Refinements during requirements:**
- Product type classification added as a prerequisite for voucher creation
- `VoucherApplication` immutability requirement added — benefit snapshot copied at application time
- Order cancellation reversal requirement added — all voucher effects reversed in a single transaction

**Spec Refinements during design:**
- `syncTotalQuantity` updated to be a no-op for ACCESSORIES products
- Basket entity extended with `quantity`, `price`, `voucher_application_id` (V16)
- Cart entity extended with `voucher_application_id` (V17)
- `VoucherApplication.basketItem` set to null before VA save to avoid `TransientObjectException`

**Output:**
- `.kiro/specs/voucher-module/requirements.md` — 22 requirements
- `.kiro/specs/voucher-module/design.md` — 18 correctness properties, 5 Flyway migrations, data flow diagrams
- `.kiro/specs/voucher-module/tasks.md` — 18 top-level tasks

#### Spec Execution — Voucher Module Tasks

- Task 1: V13–V17 Flyway migrations created
- Tasks 2–3: `ProductType` enum, `Product.type` field, type-aware `ProductService`, `XlsxParserService` column 7 parsing
- Tasks 4–8: `VoucherType`/`VoucherStatus`/`DiscountType` enums, `Voucher`/`VoucherApplication` entities, `VoucherService` (CRUD + apply + remove + reversal), `VoucherController`, basket apply/remove endpoints
- Task 9: `Cart.voucherApplication` FK, `BasketService.convertToOrder()` carry-through, `OrderService.findById()` `@Transactional`, cancellation reversal
- Task 11: 164/164 backend tests passing
- Tasks 12–17: Frontend product type, voucher module, basket voucher controls, i18n
- Task 18: All tests passing, no TypeScript errors

---

#### Bugfix — Voucher Order Details Display Fix

**Feature:** `voucher-order-details-display-fix`
**Workflow:** Bugfix (Requirements → Design → Tasks)

**Root Cause Analysis:**
- Primary: `OrderService.findById()` lacked `@Transactional(readOnly = true)` — `LazyInitializationException` on `voucherApplication` access
- Secondary: Order detail template missing FREE_PRODUCT badge and Complimentary Gift label

**Output:**
- `.kiro/specs/voucher-order-details-display-fix/bugfix.md` — Bug condition (1.1–1.4), expected behavior (2.1–2.4), preservation (3.1–3.5)
- `.kiro/specs/voucher-order-details-display-fix/design.md` — 2 correctness properties
- `.kiro/specs/voucher-order-details-display-fix/tasks.md` — 4 top-level tasks

**Spec Execution:**
- Task 1: `VoucherOrderDetailBugConditionTest.java` — 3 tests FAILED on unfixed code (confirmed bug)
- Task 2: `VoucherOrderDetailPreservationTest.java` — 3 tests PASSED on unfixed code (baseline confirmed)
- Task 3.1: `@Transactional(readOnly = true)` added to `OrderService.findById()`
- Task 3.2: `CartRepository.findByOrderWithVouchers()` JPQL already correct — no changes needed
- Task 3.3–3.5: FREE_PRODUCT badge, i18n keys, Complimentary Gift badge added
- Task 3.6–3.7: All tests PASS — fix confirmed, no regressions
- Task 4: Fixed stale mocks in `OrderServiceFilterTest`; rewrote `BasketConversionTest`; 164/164 passing

#### Additional Fixes (same session)

- `TransientObjectException`: `va.setBasketItem(null)` added in `BasketService.convertToOrder()`
- Voucher edit form race condition: `loadProducts()` re-runs `onProductSelected()` after products load
- Complimentary Gift label: `isComplimentaryGift()` helper + `.gift-badge` SCSS style

---

## Final Sprint Status (v2.4.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Voucher Module | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |
| Voucher Order Details Display Fix | ✅ Complete (Bugfix + Design + Tasks) | ✅ Implemented & tested |

**Total specs created:** 12 features (cumulative)
**New entities:** `Voucher`, `VoucherApplication`
**New components:** `VoucherListComponent`, `VoucherFormComponent`
**New pipes:** `ProductTypeLabelPipe`
**Flyway migrations added:** V13, V14, V15, V16, V17
**Backend tests:** 164 passing
**Frontend build:** No TypeScript errors
