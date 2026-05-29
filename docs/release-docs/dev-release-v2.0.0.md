# Release Notes & Command History — v2.0.0 & v2.0.1

---

## v2.0.1 — 2026-04-20

**CORS Production Fix**

Fixed the backend rejecting all cross-origin requests from the production frontend at `https://admin.lensbox.vn`.

### What's Fixed

- `SecurityConfig.corsConfigurationSource()` now includes `https://admin.lensbox.vn` in the allowed origins list alongside `http://localhost:4200`
- All API calls and preflight `OPTIONS` requests from the production frontend are now accepted
- Local development (`http://localhost:4200`) and unknown origin rejection behaviour are unchanged

---

## v2.0.0 — 2026-04-20

**Product Attributes, Metadata & Power Variants**

Major feature release introducing extensible product attributes and metadata, per-power variant stock tracking, and cascading changes across basket and order flows. Also removes the legacy `stock` field in favour of auto-computed `totalQuantity`.

### What's New

**Generic Product Attributes & Metadata**
- `Product` entity gains `attributes` (JSON key-value map) and `metadata` (JSON key-value map) stored via `JsonMapConverter` (Jackson-backed JPA `AttributeConverter`)
- Extensible design: any product type can carry arbitrary key-value pairs without schema changes

**Power Variants with Per-Variant Quantity**
- New `ProductVariant` entity (`product_variant` table) — each variant holds a `power` (DECIMAL 4,1) and `quantity`
- Allowed power values: {0, 0.5, 1, 1.5, …, 8} — validated on create and update
- Unique constraint per `(product_id, power)` — duplicate powers rejected with HTTP 400
- `totalQuantity` on `Product` is a denormalized sum of all variant quantities, kept in sync via `syncTotalQuantity()` with `@Retryable` (3 attempts, 50ms backoff) on optimistic lock collision
- `@Version` column on `Product` prevents stale `totalQuantity` under concurrent variant updates

**Packaging Color Metadata**
- `packaging_color` stored in `metadata` map as a `#RRGGBB` hex string
- Backend validates format with regex `^#[0-9A-Fa-f]{6}`

**Concurrent Order Safety**
- `ProductVariantRepository.findByIdForUpdate()` — pessimistic write lock (`SELECT … FOR UPDATE`) serializes concurrent buyers on the same variant row
- `decrementVariantQuantity()` in `OrderService` annotated with `@Retryable(LockAcquisitionException, maxAttempts=3)` — HTTP 503 after 3 failed lock attempts
- Prevents overselling under high concurrency

**Product Update — Variant Merge Strategy**
- `mergeVariants()` in `ProductService`: update existing variants by `id`, create new ones without `id`, delete omitted ones
- Guard: deleting a variant referenced by active basket items returns HTTP 409

**Stock Field Removed**
- Legacy `stock` field removed from `Product` entity, DTOs, and all service logic
- `totalQuantity` (auto-computed from variants) replaces `stock` everywhere
- `ProductSpecification` `inStock` filter now uses `totalQuantity`
- `InventoryReportItem` updated: `stock` → `totalQuantity`; CSV header updated

### Backend Updates

**New Files**
- `JsonMapConverter.java`, `ProductVariant.java`, `ProductVariantRepository.java`, `VariantRequest.java`, `VariantResponse.java`, `ConflictException.java`

**Modified Files**
- `Product.java`, `ProductRequest.java`, `ProductResponse.java`, `ProductService.java`, `ProductSpecification.java`
- `Basket.java`, `BasketService.java`, `BasketItemResponse.java`, `BasketRepository.java`
- `Cart.java`, `OrderService.java`, `CartItemResponse.java`, `OrderItemRequest.java`, `AddToBasketRequest.java`
- `GlobalExceptionHandler.java`, `ReportService.java`, `InventoryReportItem.java`

**Flyway Migrations**

| Version | File | Description |
|---|---|---|
| V8 | `V8__add_product_attributes_metadata.sql` | Add `attributes`, `metadata` JSON, `total_quantity`, `version` to `product` |
| V9 | `V9__create_product_variant_table.sql` | Create `product_variant` table |
| V10 | `V10__add_variant_id_to_basket_and_cart.sql` | Add nullable `variant_id` FK to `basket` and `cart` |

### Frontend Updates

- `ProductVariant` interface, `Product`/`BasketItem`/`CartItem` interfaces extended; `stock` removed
- `ProductForm`: variants FormArray, color picker, edit mode pre-population, live `totalQuantity`
- `ProductDetailScreen`: new component with color swatch, variants table
- `ProductList`: "Total Qty" column, "Color" swatch column, "View Details" button
- `BasketComponent`: two-step power selection, out-of-stock disabled state
- `OrderDetailComponent`: power display per line item
- `OrderList`: "Note" column added

### Testing

- Backend: 136 unit tests — all passing
- Frontend: 82 unit tests passing

### Breaking Changes

- `Product.stock` removed — use `totalQuantity`
- `ProductRequest` no longer accepts `stock`
- `BasketItemResponse` no longer includes `stock`
- `InventoryReportItem` CSV header: `stock` → `totalQuantity`
- `adjustStock` endpoint now throws `UnsupportedOperationException`

---

## Command History

### Phase 6 — v2.0.0 Implementation

#### Spec Creation — Product Attributes & Metadata Feature

**Feature:** `product-attributes-metadata`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add extensible attributes/metadata to products, with `power` as the first attribute and `packaging_color` as the first metadata field. Changes cascade to basket and orders.

**Spec Refinements during design:**
- Added `totalQuantity` as denormalized sum of variant quantities, protected by `@Version` + `@Retryable`
- Added pessimistic write lock on `ProductVariant` during order placement
- Added variant merge strategy for product updates
- Removed legacy `stock` field entirely
- Color picker changed to native `<input type="color">`

**Output:**
- `.kiro/specs/product-attributes-metadata/requirements.md` — 8 requirements
- `.kiro/specs/product-attributes-metadata/design.md` — 18 correctness properties, 3 Flyway migrations
- `.kiro/specs/product-attributes-metadata/tasks.md` — 18 top-level tasks

#### Spec Execution — All Required Tasks

- Tasks 1–9 (Backend): V8/V9/V10 migrations, all entities/DTOs/services updated, 136 tests passing
- Tasks 11–18 (Frontend): all interfaces/components updated, 82 tests passing

#### Post-Implementation Improvements

- `stock` field fully removed from all layers
- Product list: "Total Qty" + "Color" columns
- Basket variant buttons show quantity; disabled when out of stock
- Order list: "Note" column added

---

## Final Sprint Status (v2.0.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Product Attributes & Metadata | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Total specs created:** 4 features (cumulative)
**New entities:** `ProductVariant`
**New components:** `ProductDetailComponent`
**Flyway migrations added:** V8, V9, V10
**Backend tests:** 136 passing
**Frontend tests:** 82 passing
