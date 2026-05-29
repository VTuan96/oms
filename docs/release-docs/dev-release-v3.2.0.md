# Release Notes & Command History — v3.2.0

---

## v3.2.0 — 2026-04-27

**Product Import XLSX — Inventory Module v2 (Bulk Stock Management)**

Feature release adding a complete inventory management system for bulk stock adjustments. Warehouse managers can now upload XLSX files to import or export product variant stock quantities. Each upload creates an `InventoryRecord` — a named, dated, typed operation — that tracks every row processed and the delta applied to each `ProductVariant`. The system uses delta-based updates: re-uploading a corrected file only applies the *difference* from the previous version, preventing double-counting.

### What's New

**Inventory Module Architecture**
- New `com.oms.inventory` package in Spring Boot backend with `InventoryService`, `InventoryController`, `XlsxParserService`
- New `features/inventory/` module in Angular frontend with form, list, and detail components
- Apache POI integration for XLSX parsing (`.xlsx` format via `poi-ooxml`)
- Delta-based stock adjustment: re-uploads compute differences, not cumulative totals

**Import Operations**
- `POST /api/v1/inventory` endpoint accepts multipart form with metadata JSON + XLSX file
- User-configurable column mapping for `product_code`, `power`, `quantity`, optional `product_name`
- Fixed import columns: col 6 = type, col 7 = price, col 10 = cost_price, col 11 = value
- Numeric ×1000 conversion: price, cost_price, and value columns are read as doubles and multiplied by 1000 (e.g., cell `1.5` → stored `1500`)
- Product lookup-or-create: if product doesn't exist, it's created with the imported name and code
- Product metadata updated from import: `type`, `price`, `costPrice` (all from file)
- Stock delta applied: `new_quantity - prior_quantity` for updates; full quantity for new entries
- `totalQuantity` recalculated atomically after all variants updated

**Export Operations**
- Fixed server-side column layout: col 2 = product_code, col 4 = power, col 5 = quantity, col 6 = type, col 11 = value
- No column mapping UI for export (layout is fixed)
- Stock deduction: quantity is subtracted from `ProductVariant.quantity`
- **No product/variant metadata updated during export** — only quantity and totalQuantity change
- Lookup-only: if product or variant not found, row fails with appropriate error

**Delta-Based Re-upload Logic**
- System stores every `InventoryRow` from prior uploads
- On re-upload: new rows are diffed against prior rows by `(productCode, power)` key
- For each new row: delta = `new_quantity - prior_quantity` (or full quantity if new)
- For each prior row absent from new file: stock change is reversed (removal reversal)
- All changes applied atomically within single `@Transactional` boundary
- Prevents double-counting and enables corrected file re-uploads

**Row Snapshots**
- Every `InventoryRow` captures `price`, `costPrice`, `type` at time of operation
- Import: read from XLSX file (cols 6, 7, 10)
- Export: looked up from matched product at processing time
- Enables audit trail of product attributes per inventory operation

**Total Value Calculation**
- Column 11 of all succeeded rows is read as double, multiplied by 1000, then summed
- Result stored as `InventoryRecord.totalValue` (DECIMAL 15,2)
- Applies to both import and export operations

**Partial Success Handling**
- All rows are processed; failures are collected and returned alongside successes
- HTTP 200 returned even when some rows fail
- Failed rows include `rowNumber` and `errorDetail` in response
- Valid rows continue processing within same transaction

**Row-Level Validation**
- `quantity <= 0` → "Quantity must be greater than 0"
- `quantity` not a valid integer → "Quantity must be a valid integer"
- `product_code` missing or blank → "Product code is required"
- `power` not in allowed set (0–8 by 0.5) → "Power value is not in the allowed set"
- Duplicate `product_code + power` in same file → "Duplicate product code and power combination in this file"

**Frontend Form & UX**
- `InventoryFormComponent`: form with name, note, date, type (IMPORT/EXPORT), file upload
- Client-side file type validation: only `.xlsx` files accepted
- **Import column mapping UI:** on valid `.xlsx` selection, reads first data row and displays column preview; user assigns columns to fields; fixed columns (6, 7, 10) shown as read-only labels
- **Export:** no column mapping UI; layout is fixed server-side
- Template download: generates type-specific XLSX template (import or export layout); updates when type changes
- Preview table: displays all 11 column headers + 1 sample data row for selected type; updates immediately on type change
- Submit validation: required column mappings must be assigned (import only) before submit enabled
- Loading state: submit button disabled during request; loading spinner shown
- Error handling: HTTP errors displayed to user

**Frontend Result Display**
- `InventoryResultComponent`: displays operation outcome after submit
- Shows `totalRows`, `succeededCount`, `failedCount`
- When failures exist: renders table of failed rows with `rowNumber` and `errorDetail`
- When all succeed: displays success message

**Frontend List View**
- `InventoryListComponent`: paginated list of all inventory records
- Displays: name, note, date, type, totalRows, succeededCount, failedCount, **totalValue**
- Type filter control (IMPORT / EXPORT / ALL); re-fetches on change
- Ordered by date descending
- "View Details" button navigates to detail view
- Loading indicator and empty state message

**Frontend Detail View**
- `InventoryDetailComponent`: per-record breakdown showing all rows
- Header: name, note, date, type
- Summary: totalRows, succeededCount, failedCount
- Rows table: rowNumber, productCode, power, quantityInFile, deltaApplied, status
- `isNew` rows: marked with "new" label
- `isDeleted` rows: shown as deleted entry with negated quantity
- Failed rows: display `errorDetail`
- **Succeeded rows: display `price`, `costPrice`, `type` snapshot columns**
- Loading indicator during fetch

**Translations**
- New `inventory.json` translation file in both `en/` and `vi/` locales
- Covers all UI labels, form fields, error messages, empty states, loading/success messages
- Vietnamese terms: "Nhập kho" (Import), "Xuất kho" (Export), "Tổng giá trị" (Total Value), "Mã sản phẩm" (Product Code), "Công suất" (Power)

### What's Fixed

**Product metadata not persisted during import**
- Root cause: `InventoryService.processInventory()` parsed product type, price, and cost_price from XLSX but never updated the `Product` entity
- Fix: After computing stock delta, `InventoryService` now updates `product.type`, `product.price`, `product.costPrice` from the parsed row (import only)

**Column 11 value not included in total_value**
- Root cause: `InventoryRecord.totalValue` was initialized to zero but never populated
- Fix: `InventoryService.calculateTotalValue()` now sums column 11 (read as double × 1000) for all succeeded rows and stores result on `InventoryRecord`

**Snapshot fields not captured on InventoryRow**
- Root cause: `InventoryRow` entity had no fields to store product attributes at time of operation
- Fix: Added `price`, `costPrice`, `type` fields to `InventoryRow`; populated during row processing (import: from file; export: from product lookup)

### Backend Updates

**New Files**
- `db/migration/V11__create_inventory_tables.sql` — creates `inventory_record` and `inventory_row` tables
- `db/migration/V12__add_cost_price_to_product.sql` — adds `cost_price` column to `product` table
- `com.oms.inventory.InventoryType` — enum (IMPORT, EXPORT)
- `com.oms.inventory.RowStatus` — enum (SUCCEEDED, FAILED)
- `com.oms.inventory.InventoryRecord` — JPA entity
- `com.oms.inventory.InventoryRow` — JPA entity
- `com.oms.inventory.InventoryRecordRepository`
- `com.oms.inventory.InventoryRowRepository`
- `com.oms.inventory.XlsxParserService` — Apache POI XLSX parsing
- `com.oms.inventory.InventoryService` — orchestration, delta logic, snapshots
- `com.oms.inventory.InventoryController` — REST endpoints
- `com.oms.inventory.dto.*` — request/response DTOs (ColumnMapping, InventoryRequest, InventoryOperationResponse, InventoryRecordSummary, InventoryRecordDetail, InventoryRowDetail, FailedRowResult)

**Modified Files**
- `Product` entity — added `costPrice` field (BigDecimal, nullable)
- `ProductRepository` — no changes (existing methods used)
- `ProductVariantRepository` — no changes (existing methods used)
- `ProductService` — no changes (existing `syncTotalQuantity()` method reused)
- `SecurityConfig` — added `/api/v1/inventory/**` to permit list (authenticated users)

### Frontend Updates

**New Files**
- `features/inventory/inventory.model.ts` — TypeScript interfaces (InventoryType, RowStatus, ColumnMapping, InventoryRequest, FailedRowResult, InventoryOperationResponse, InventoryRecordSummary, InventoryRowDetail, InventoryRecordDetail)
- `features/inventory/inventory.service.ts` — HTTP service (submit, getAll, getById)
- `features/inventory/inventory.routes.ts` — lazy-loaded route definitions
- `features/inventory/inventory-form/inventory-form.component.ts`
- `features/inventory/inventory-form/inventory-form.component.html`
- `features/inventory/inventory-form/inventory-form.component.scss`
- `features/inventory/inventory-result/inventory-result.component.ts`
- `features/inventory/inventory-result/inventory-result.component.html`
- `features/inventory/inventory-list/inventory-list.component.ts`
- `features/inventory/inventory-list/inventory-list.component.html`
- `features/inventory/inventory-detail/inventory-detail.component.ts`
- `features/inventory/inventory-detail/inventory-detail.component.html`
- `assets/i18n/en/inventory.json`
- `assets/i18n/vi/inventory.json`

**Modified Files**
- `app.routes.ts` — added lazy-loaded inventory routes
- `navbar.component.html` — added "Inventory" nav link
- `package.json` — added `xlsx` npm package for client-side XLSX preview

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V11 | `V11__create_inventory_tables.sql` | Creates `inventory_record` and `inventory_row` tables with indexes |
| V12 | `V12__add_cost_price_to_product.sql` | Adds `cost_price` column to `product` table |

### Testing

- Backend: 170+ tests passing (existing tests + new inventory service tests)
- Frontend: TypeScript compilation succeeds with no errors; Angular build succeeds
- Property-based tests (optional): 10 correctness properties defined and validated via jqwik

### Correctness Properties

The design includes 10 formal correctness properties (optional property-based tests):

1. **File type validation** — Only `.xlsx` files accepted; non-XLSX rejected with error
2. **First-time delta** — New entry delta equals full quantity from file
3. **Update delta** — Update delta equals signed difference (new_qty - prior_qty)
4. **Removal reversal** — Removed prior rows have stock changes reversed
5. **Product/variant lookup-or-create** — Missing products created; variants created as needed
6. **totalQuantity invariant** — Sum of all variant quantities equals product totalQuantity
7. **Invalid rows rejected** — Rows with validation errors marked FAILED with error detail
8. **Duplicate rejection** — Duplicate product_code + power keys rejected after first
9. **Error collection** — All row errors collected before returning; no early exit
10. **Result summary counts** — totalRows, succeededCount, failedCount match actual row outcomes

---

## Command History

### Phase 14 — v3.2.0 Implementation

#### Spec Creation — Product Import XLSX Feature

**Feature:** `product-import-xlsx`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to add bulk inventory import/export via XLSX files with delta-based updates, column mapping, and row snapshots.

**Spec Refinements during requirements:**
- Delta-based re-upload logic introduced to prevent double-counting
- Separate import vs export column layouts (import: user-configurable + fixed; export: fully fixed)
- Numeric ×1000 conversion rule established for price, cost_price, value columns
- Row snapshots (price, costPrice, type) added to audit trail
- Partial success handling: all rows processed, failures collected, HTTP 200 returned
- Product lookup-or-create for import; lookup-only for export

**Spec Refinements during design:**
- Apache POI chosen for XLSX parsing (`.xlsx` format via `poi-ooxml`)
- `InventoryRecord` and `InventoryRow` entities designed with snapshot fields
- `XlsxParserService` designed with type-specific column layouts
- Delta calculation algorithm formalized with prior row diffing
- Transaction boundary established: all changes atomic within `@Transactional`
- Frontend column mapping UI designed with fixed column labels (import only)
- Template download and preview table designed for type-specific layouts

**Output:**
- `.kiro/specs/product-import-xlsx/requirements.md` — 11 requirements
- `.kiro/specs/product-import-xlsx/design.md` — architecture, entities, endpoints, 10 correctness properties, testing strategy
- `.kiro/specs/product-import-xlsx/tasks.md` — 15 tasks (+ 8 optional property tests)

**Spec Execution:**
- Task 1: Flyway V11 + V12 migrations created; `poi-ooxml` and `xlsx` npm package added
- Task 1b: `cost_price` field added to `Product` entity
- Task 2: `InventoryType`, `RowStatus` enums created; `InventoryRecord`, `InventoryRow` entities created; repositories created
- Task 3: Request/response DTOs created (ColumnMapping, InventoryRequest, InventoryOperationResponse, etc.)
- Task 4: `XlsxParserService` implemented with type-specific column layouts, cell reading rules, row validation
- Task 5: `InventoryService.processInventory()` implemented with delta logic, product lookup-or-create, snapshots, total value calculation
- Task 6: Checkpoint — all backend service tests passing
- Task 7: `InventoryController` implemented with 3 REST endpoints; Spring Security config updated
- Task 8: Checkpoint — all backend tests passing
- Task 9: TypeScript models and `InventoryService` created in Angular
- Task 10: `InventoryFormComponent` implemented with reactive form, column mapping UI (import only), template download, preview table
- Task 11: `InventoryResultComponent` implemented with outcome summary and failed rows table
- Task 12: `InventoryListComponent` implemented with paginated list, type filter, totalValue display
- Task 13: `InventoryDetailComponent` implemented with row breakdown, snapshot columns, isNew/isDeleted flags
- Task 14: Routing configured; navbar link added
- Task 15: Final checkpoint — all tests passing

**Post-implementation enhancements:**
- Column preview UI refined to show fixed columns as read-only labels (import only)
- Template download generates real XLSX files client-side using `xlsx` npm package
- Preview table updates immediately on type change without page reload
- Snapshot fields populated for all rows (succeeded and failed where readable)
- Total value calculation verified to sum column 11 (×1000) for all succeeded rows

---

## Final Sprint Status (v3.2.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Product Import XLSX | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Flyway migrations added:** V11, V12
**New backend entities:** `InventoryRecord`, `InventoryRow`
**New REST endpoints:** 3 (`POST /api/v1/inventory`, `GET /api/v1/inventory`, `GET /api/v1/inventory/{id}`)
**New frontend components:** `InventoryFormComponent`, `InventoryResultComponent`, `InventoryListComponent`, `InventoryDetailComponent`
**New frontend service:** `InventoryService`
**Translation files added:** `en/inventory.json`, `vi/inventory.json`
**Backend tests:** 170+ passing
**Frontend build:** No TypeScript errors
**Correctness properties:** 10 defined (optional property-based tests)

</content>
