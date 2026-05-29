# Release Notes & Command History — v3.4.0

---

## v3.4.0 — 2026-05-03

**Product Lens Geometry Fields, Multi-Select Power Filter, Filter State Persistence, Order ID Search, and History Navigation**

Feature release adding lens geometry fields (`dia`, `gdia`, `gdia_type`) to contact lens products, upgrading the power filter to multi-select, persisting search filter and pagination state across navigation, adding order ID search to the order list, and enabling direct navigation to order details from customer order history and product stock event history.

### What's New

**Feature 1: Dia, GDia, and GDia Type Fields on Contact Lens Products**

Three new lens geometry fields are added to the `Product` entity, applicable to `CONTACT_LENS` products only. `ACCESSORIES` products always have `null` for these fields regardless of what is submitted.

**Allowed values:**
- `dia`: `14.0`, `14.2`, `14.5`
- `gdia`: `12.6`, `12.7`, `12.9`, `13.0`, `13.1`, `13.2`, `13.3`, `13.6`, `13.65`, `13.9`
- `gdia_type`: `NON_ENLARGING`, `SLIGHTLY_ENLARGING`, `MEDIUM_ENLARGING`, `LARGE_ENLARGING`

**Product CRUD Form**
- `dia`, `gdia`, and `gdia_type` dropdowns shown only when product type is `CONTACT_LENS`
- Hidden for `ACCESSORIES` products
- Pre-populated with stored values in edit mode
- Included in the `ProductRequest` payload on submit

**Product Search Filters**
- New `dia`, `gdia`, and `gdia_type` dropdown filters in the product list
- Each includes a blank "All" option
- Backend accepts these as optional query parameters on `GET /api/v1/products`
- `gdia_type` values displayed with human-readable labels (e.g., `NON_ENLARGING` → `Non Enlarging`)

**Product List Table**
- `Dia`, `GDia`, and `GDia Type` columns added to the product list table
- Shown for `CONTACT_LENS` products; blank for `ACCESSORIES`
- `—` placeholder when value is not set

**Product Detail View**
- `dia`, `gdia`, and `gdia_type` displayed in the product detail page for `CONTACT_LENS` products
- Hidden for `ACCESSORIES` products
- `—` placeholder when value is null

**Clear Filters Button**
- New "Clear Filters" button in the product list resets all filter controls and returns to page 1

**XLSX Import Support**
- `dia` read from column 12, `gdia` from column 13, `gdia_type` from column 14 (1-based)
- First-row-wins strategy: first variant's values used for the product
- Cross-row consistency validation: all variants for the same product code must have identical `dia`, `gdia`, `gdia_type`
- Invalid non-blank values mark the row as failed with a descriptive error
- Import template (`IMPORT_HEADERS`, `IMPORT_SAMPLE_ROW`) updated to include columns 12–14
- Downloadable XLSX template updated automatically
- `ColumnMapping` DTO extended with `diaColumn`, `gdiaColumn`, `gdiaTypeColumn`

**Feature 2: Multi-Select Power Filter**

The power filter in the product list is upgraded from single-select to multi-select.

- `powerControl` changed to `FormControl<number[] | null>` with `[multiple]="true"` on the `mat-select`
- Each selected power value sent as a repeated `?power=1.0&power=1.25` query parameter
- Backend `ProductController` accepts `power` as `List<BigDecimal>` on both `GET /api/v1/products` and `GET /api/v1/products/variants`
- `ProductSpecification` uses a subquery against `product_variant` (not a join, since `Product` has no mapped `variants` collection) with `.in(powers)` predicate
- `ProductVariantSpecification` similarly updated to use `.in(powers)`

**Feature 3: Persist Search Filters and Pagination State**

Navigating from a list page to a detail page and pressing Back now restores the previous filter values and page number.

**New `FilterStateService`** (`core/services/filter-state.service.ts`)
- `save(key, state)` / `load(key)` / `clear(key)` methods
- Session-ID-based staleness detection using `sessionStorage` — stale state from a previous browser session is discarded
- 8 unit tests covering save/load/clear, session isolation, multiple keys, and overwrite behavior

**List components updated:**
- `ProductListComponent` — saves all filter controls (`name`, `code`, `power`, `type`, `dia`, `gdia`, `gdiaType`, `stockFilter`, `viewMode`) and page on destroy and before navigating to detail; restores on init
- `CustomerListComponent` — saves `search`, `typeFilter`, and page; restores on init
- `OrderListComponent` — saves `search`, `fromDate`, `toDate`, `orderId`, and page; restores on init

**Feature 4: Order ID Search in Order List**

A new order ID search field is added to the order list alongside the existing customer name and date range filters.

- `orderIdControl` with 300 ms debounce
- `OrderService.getAll()` accepts optional `orderId?` param, appended as a query parameter
- Backend `OrderController` accepts optional `orderId` on `GET /api/v1/orders`
- `OrderSpecification` adds a case-insensitive `LIKE '%orderId%'` predicate on `order.id`
- Filter state persisted and restored with the other order list filters

**Feature 5: Navigate to Order Details from History Modals**

"View Order" buttons appear on relevant rows in the customer order history and product/variant stock event history modals.

**`HistoryModalConfig` extended with:**
- `orderNavigationKey?` — key on each row whose value is checked against `navigableValues`
- `orderIdKey?` — key whose value is used as the order ID for navigation
- `navigableValues?` — values that trigger showing the "View Order" button

**Customer order history** (`customer-detail` and `customer-list`):
- Button shown for rows with `status` in `CONFIRMED`, `RETURNED`, `CANCELLED`
- Button hidden for `DRAFT` rows
- Clicking closes the dialog then navigates to `/orders/:id`

**Product/variant stock event history** (`product-detail`):
- Button shown for rows with `source` in `ORDER_DEDUCTION`, `ORDER_CANCELLATION`
- Button hidden when `sourceReferenceId` is null
- Clicking closes the dialog then navigates to `/orders/:sourceReferenceId`

### What's Fixed

**Power filter join error (`Could not resolve attribute 'variants' of Product`)**
- Root cause: `ProductSpecification` used `root.join("variants", JoinType.INNER)` but `Product` has no JPA-mapped `variants` collection — variants are linked by `productId` foreign key only
- Fix: Replaced the join with a correlated subquery against `ProductVariant` using `productId IN (SELECT pv.productId FROM ProductVariant pv WHERE pv.power IN (...) AND pv.quantity > 0)`

### Backend Updates

**New Files**
- `db/migration/V27__add_dia_gdia_gdia_type_to_product.sql` — adds `dia DECIMAL(4,2)`, `gdia DECIMAL(5,2)`, `gdia_type VARCHAR(30)` nullable columns to `product` table
- `com.oms.product.GDiaType` — enum (`NON_ENLARGING`, `SLIGHTLY_ENLARGING`, `MEDIUM_ENLARGING`, `LARGE_ENLARGING`)

**Modified Files**
- `Product` entity — added `dia`, `gdia`, `gdiaType` fields with JPA annotations
- `ProductRequest` DTO — added `dia`, `gdia`, `gdiaType` fields
- `ProductResponse` DTO — added `dia`, `gdia`, `gdiaType` fields
- `ProductService` — added `VALID_DIA`, `VALID_GDIA` sets; `validateLensGeometry()` helper; ACCESSORIES null-out logic; `toResponse()` maps new fields
- `ProductSpecification` — added `dia`, `gdia`, `gdiaType` equality predicates; power filter changed from join to subquery with `IN` predicate
- `ProductVariantSpecification` — power filter changed from `cb.equal` to `.in(powers)`
- `ProductController` — `power` changed to `List<BigDecimal>`; added `dia`, `gdia`, `gdiaType` query params
- `ParsedRow` — added `dia`, `gdia`, `gdiaType` fields
- `XlsxParserService` — added column constants 12/13/14; validation sets; reads and validates new columns
- `InventoryService` — first-row-wins logic and cross-row consistency check for `dia`, `gdia`, `gdiaType`
- `ColumnMapping` DTO — added `diaColumn`, `gdiaColumn`, `gdiaTypeColumn` fields
- `OrderSpecification` — added `orderId` case-insensitive LIKE predicate
- `OrderController` — added optional `orderId` query parameter
- `OrderService` — `filter()` overload passes `orderId` to specification

### Frontend Updates

**New Files**
- `core/services/filter-state.service.ts` — `FilterStateService` with session-scoped state persistence
- `core/services/filter-state.service.spec.ts` — 8 unit tests
- `features/products/gdia-type-label.pipe.ts` — `GDiaTypeLabelPipe` mapping enum values to readable labels

**Modified Files**
- `features/products/product.model.ts` — added `GDiaType` union type; `dia`, `gdia`, `gdiaType` fields on `Product`
- `features/products/product.service.ts` — `power` changed to `number[]`; added `dia`, `gdia`, `gdiaType` params; `ProductRequest` extended
- `features/products/product-list/product-list.component.ts` — new filter controls; multi-select power; `FilterStateService` integration; `clearFilters()`; `dia`/`gdia`/`gdiaType` columns
- `features/products/product-list/product-list.component.html` — new filter dropdowns; "Clear Filters" button; `dia`/`gdia`/`gdiaType` table columns
- `features/products/product-form/product-form.component.ts` — `diaControl`, `gdiaControl`, `gdiaTypeControl`; pre-populated on edit; included in payload
- `features/products/product-form/product-form.component.html` — conditional lens geometry dropdowns with `GDiaTypeLabelPipe`
- `features/products/product-detail/product-detail.component.ts` — `GDiaTypeLabelPipe` imported
- `features/products/product-detail/product-detail.component.html` — `dia`, `gdia`, `gdiaType` display rows
- `features/inventory/inventory.model.ts` — `ColumnMapping` extended with `diaColumn`, `gdiaColumn`, `gdiaTypeColumn`
- `features/inventory/inventory-form/inventory-form.component.ts` — `IMPORT_HEADERS` and `IMPORT_SAMPLE_ROW` updated; `columnMapping` updated
- `features/customers/customer-list/customer-list.component.ts` — `FilterStateService` integration
- `features/orders/order-list/order-list.component.ts` — `orderIdControl`; `FilterStateService` integration
- `features/orders/order-list/order-list.component.html` — order ID search field
- `features/orders/order.service.ts` — `orderId?` param added to `getAll()`
- `shared/components/history-modal/history-modal.component.ts` — `orderNavigationKey`, `orderIdKey`, `navigableValues` on `HistoryModalConfig`; `shouldShowViewOrder()` and `navigateToOrder()` methods; `Router` injected
- `shared/components/history-modal/history-modal.component.html` — "View Order" button column
- `features/customers/customer-detail/customer-detail.component.ts` — history modal configured with order navigation
- `features/customers/customer-list/customer-list.component.ts` — history modal configured with order navigation
- `features/products/product-detail/product-detail.component.ts` — history modal configured with order navigation

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V27 | `V27__add_dia_gdia_gdia_type_to_product.sql` | Adds `dia`, `gdia`, `gdia_type` nullable columns to `product` table |

### Testing

- Backend: 185 tests passing (0 failures, 0 errors)
- Frontend: TypeScript compilation succeeds with no errors; Angular production build succeeds (exit 0)
- Power filter subquery fix verified in runtime — no more `Could not resolve attribute 'variants'` error
- Filter state persistence verified across product, customer, and order list navigation

---

## Command History

### Phase 16 — v3.4.0 Implementation

#### Spec Creation

**Feature:** `product-enhancements-and-ux`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User requests:
1. Add `dia`, `gdia`, `gdia_type` fields to products (contact lens only), with import support (columns 12–14), CRUD form, search filters, and product list display
2. Multi-select power filter in product search
3. Persist search filter and pagination state across navigation (product, customer, order, search-by-variant lists)
4. Order ID search in order list
5. "View Order" button in customer order history and product/variant stock event history for order-related events

**Spec Refinements:**
- `gdia` allowed values expanded from `{13.0, 13.3}` to 10 values
- `gdia_type` field added with 4 enum values
- Import template update (columns 12–14) added to design
- `gdia_type` label pipe added for human-readable display

#### Implementation

**Task 1:** Flyway V27 migration — `dia`, `gdia`, `gdia_type` columns added to `product` table

**Task 2:** `GDiaType` enum, `Product` entity fields, `ProductRequest`/`ProductResponse` DTOs

**Task 3:** `ProductService` validation — `VALID_DIA`, `VALID_GDIA` sets; `validateLensGeometry()`; ACCESSORIES null-out; `toResponse()` mapping

**Task 4:** `ProductSpecification` and `ProductController` — `dia`, `gdia`, `gdiaType` filter predicates and query params

**Task 5:** Multi-select power filter — `ProductController`/`ProductService` changed to `List<BigDecimal>`; `ProductSpecification` and `ProductVariantSpecification` use `.in(powers)`

**Task 6:** XLSX import pipeline — `ParsedRow`, `XlsxParserService` (columns 12/13/14), `InventoryService` (first-row-wins + consistency), `ColumnMapping` DTO

**Task 7:** Order ID search — `OrderSpecification` LIKE predicate, `OrderController`/`OrderService` updated

**Task 8:** Backend checkpoint — 185 tests passing

**Task 9:** `product.model.ts` + `ProductService` frontend updates

**Task 10:** `ProductListComponent` — new filter dropdowns, multi-select power, `dia`/`gdia`/`gdiaType` table columns, "Clear Filters" button

**Task 11:** `ProductFormComponent` — conditional lens geometry fields, pre-populated on edit, included in payload

**Task 12:** `ProductDetailComponent` — `dia`/`gdia`/`gdiaType` display

**Task 13:** `InventoryFormComponent` — updated headers, sample row, column mapping, downloadable template

**Task 14:** `FilterStateService` — session-scoped state persistence; `ProductListComponent`, `CustomerListComponent`, `OrderListComponent` integration

**Task 15:** `OrderListComponent` — order ID search field; `OrderService.getAll()` updated

**Task 16:** `HistoryModalComponent` — "View Order" button; customer and product history callers configured

**Post-implementation fixes:**
- Power filter runtime error fixed: replaced `root.join("variants")` with correlated subquery against `ProductVariant`
- `GDiaTypeLabelPipe` created for human-readable `gdia_type` display in list, form, and detail

---

## Final Sprint Status (v3.4.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Dia/GDia/GDiaType on Products | ✅ Complete | ✅ Implemented & tested |
| Multi-Select Power Filter | ✅ Complete | ✅ Implemented & tested |
| Filter State Persistence | ✅ Complete | ✅ Implemented & tested |
| Order ID Search | ✅ Complete | ✅ Implemented & tested |
| View Order from History | ✅ Complete | ✅ Implemented & tested |

**Flyway migrations added:** V27
**Backend entities updated:** `Product` (added `dia`, `gdia`, `gdiaType`)
**New backend enums:** `GDiaType`
**New frontend services:** `FilterStateService`
**New frontend pipes:** `GDiaTypeLabelPipe`
**Backend tests:** 185 passing
**Frontend build:** No TypeScript errors; production build exit 0
