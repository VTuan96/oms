# Release Notes & Command History — v2.1.0

---

## v2.1.0 — 2026-04-22

**Inventory Module — XLSX Import/Export with Delta-Based Stock Management**

Major feature release introducing a dedicated Inventory module for bulk stock management via XLSX file upload. Supports import (add stock) and export (subtract stock) operations with delta-based quantity tracking, full audit history, and a new inventory management UI.

### What's New

**Inventory Module (Backend)**
- New `com.oms.inventory` package with `InventoryRecord`, `InventoryRow` JPA entities
- `InventoryType` enum (`IMPORT` / `EXPORT`), `RowStatus` enum (`SUCCEEDED` / `FAILED`)
- `XlsxParserService` — Apache POI-based XLSX parsing with fixed column layout (col 3=code, col 4=power, col 5=quantity, col 6=price); sentinel check on col 1 (stops reading when non-numeric); currency-aware price parsing (strips `₫`, handles `1.234,56` and `1,234.56` formats)
- `InventoryService.processInventory()` — `@Transactional` delta-based algorithm: first-time rows add full quantity; re-uploads apply only the difference; removed rows reverse their prior contribution
- `InventoryController` — `POST /api/v1/inventory` (multipart), `GET /api/v1/inventory` (paginated + type filter), `GET /api/v1/inventory/{id}` (full detail), `PUT /api/v1/inventory/{id}` (re-upload)
- Flyway V11 migration: `inventory_record` and `inventory_row` tables
- Flyway V12 migration: fixes `power` column precision from `DECIMAL(4,1)` to `DECIMAL(4,2)` to correctly store 0.25-increment values (e.g. `2.25`, `2.75`)

**Inventory Module (Frontend)**
- New `features/inventory/` Angular module with 4 components:
  - `InventoryFormComponent` — create record (name, note, date, type), file upload with `.xlsx` validation, download template button, inline result display
  - `InventoryResultComponent` — reusable summary (total/succeeded/failed) + failed rows table
  - `InventoryListComponent` — paginated list with IMPORT/EXPORT type filter, "View Details" navigation
  - `InventoryDetailComponent` — per-row breakdown with delta labels (new/updated/removed), re-upload section
- "Inventory" link added to navbar
- Routes: `/inventory`, `/inventory/new`, `/inventory/:id`

**Row Validation**
- Quantity must be > 0
- Product code required (empty code → row error)
- Power must be in allowed set (0–8 in 0.25 steps)
- Duplicate code+power within same file → row error
- Price must be > 0 if present; price must be consistent per product code across rows (conflict → row error)
- Col 1 sentinel: stops reading when non-numeric (handles trailing summary rows)

**Product Module Updates**
- Power values updated from 0.5 increments to 0.25 increments (0, 0.25, 0.5, … 8.0) — 33 values
- `ProductService.validateVariants()` and `mergeVariants()` use `compareTo` instead of `Set.contains()` for BigDecimal scale-safe comparison
- `VariantRequest` `@Min` changed from 1 to 0 — allows zero quantity (out-of-stock products)
- Product list: default filter changed to in-stock only (`totalQuantity > 0`)
- Product list: new "Power" filter dropdown — filters products where the specific variant has `quantity > 0`
- `ProductSpecification` extended with `power` filter using variant JOIN + `quantity > 0` condition
- `JacksonConfig` updated with `WRITE_BIGDECIMAL_AS_PLAIN` to prevent `2.25` → `2.3` serialization rounding

### Bug Fixes

- Fixed `BigDecimal` scale mismatch causing `findByProductIdAndPower` to return empty after upsert — replaced JPQL query with native SQL using `CAST(:power AS DECIMAL(4,2))`
- Fixed duplicate variant insert (`uq_product_variant_power` constraint violation) on re-upload — replaced `save()` with `INSERT ... ON DUPLICATE KEY UPDATE` native upsert + `EntityManager.flush()/clear()` cycle
- Fixed negative quantity on multiple re-uploads — prior map now only loads `isDeleted=false` succeeded rows
- Fixed `Invalid power value: 7.0` on product update — `VALID_POWERS` comparison now uses `compareTo` (scale-insensitive)
- Fixed power precision loss (`2.25` stored as `2.3`) — V12 migration changes `DECIMAL(4,1)` to `DECIMAL(4,2)`

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V11 | `V11__create_inventory_tables.sql` | Create `inventory_record` and `inventory_row` tables |
| V12 | `V12__fix_power_decimal_precision.sql` | Alter `product_variant.power` and `inventory_row.power` from `DECIMAL(4,1)` to `DECIMAL(4,2)` |

---

**UI Redesign — Brown Theme**

Redesigned the entire frontend with a warm brown color palette, consistent across all pages.

### What's Changed

- Global design system with brown primary palette (`#7c5c3e` → `#5a3e28`) replacing the previous purple theme
- Navbar updated with brown gradient, sticky positioning, and active route highlighting
- Login page, all list pages, detail pages, and form pages restyled with consistent card layout, shadows, and typography
- Table headers use warm brown tint background with uppercase labels
- All primary buttons use brown gradient
- Status badges, filter chips, and date range filter active states updated to match brown theme
- Background changed to warm off-white (`#faf7f4`)

---

## Command History

### Phase 7 — v2.1.0 Implementation

#### Spec Creation — Product Import XLSX / Inventory Module Feature

**Feature:** `product-import-xlsx`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add bulk product import via XLSX in the inventory module, with named inventory records, delta-based quantity tracking, import/export operations, inventory history screen, and re-upload support.

**Spec Refinements during requirements:**
- Moved from products module to dedicated inventory module
- Replaced filename-based session tracking with user-created named records
- Delta-based quantity logic: re-uploading applies only the difference
- Added export inventory (subtracts stock)
- Added inventory detail screen showing per-row changes

**Spec Refinements during design:**
- Fixed column layout: col 3=code, col 4=power, col 5=quantity, col 6=price
- Col 1 sentinel check; currency-aware price parsing; price consistency validation
- `INSERT ... ON DUPLICATE KEY UPDATE` for variant upsert
- `EntityManager.flush()/clear()` cycle to bypass Hibernate write-behind cache
- `DECIMAL(4,2)` precision fix for power values

**Output:**
- `.kiro/specs/product-import-xlsx/requirements.md` — 8 requirements
- `.kiro/specs/product-import-xlsx/design.md` — delta algorithm, 15 correctness properties
- `.kiro/specs/product-import-xlsx/tasks.md` — 15 top-level tasks, 35 sub-tasks

#### Spec Execution — All Required Tasks

- Tasks 1–8 (Backend): V11 migration, all entities/DTOs/services, `XlsxParserService`, `InventoryController`
- Tasks 9–14 (Frontend): all 4 inventory components, routes, navbar link

#### Post-Implementation Bug Fixes

- Duplicate variant insert → `INSERT ... ON DUPLICATE KEY UPDATE` + `EntityManager.flush()/clear()`
- Negative quantity on re-upload → filter prior map to `isDeleted=false` only
- Power precision loss → V12 migration to `DECIMAL(4,2)`
- `Invalid power value: 7.0` → `compareTo` in `validateVariants()` and `mergeVariants()`
- Currency price parsing → `parseNumeric()` stripping non-numeric chars
- Price conflict detection → row-level error instead of silent override

#### Product Module Updates (same session)

- Power increments: 0.5 → 0.25 (33 values)
- `VariantRequest @Min(1)` → `@Min(0)`
- Product list default filter: `inStock=true`
- New "Power" filter on product list
- `JacksonConfig`: `WRITE_BIGDECIMAL_AS_PLAIN` enabled

---

## Final Sprint Status (v2.1.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Product Import XLSX / Inventory Module | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & bug-fixed |

**Total specs created:** 5 features (cumulative)
**New entities:** `InventoryRecord`, `InventoryRow`
**New components:** `InventoryFormComponent`, `InventoryResultComponent`, `InventoryListComponent`, `InventoryDetailComponent`
**Flyway migrations added:** V11, V12
**New services:** `XlsxParserService`, `InventoryService`, Angular `InventoryService`
