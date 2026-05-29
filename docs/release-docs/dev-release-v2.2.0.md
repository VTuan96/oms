# Release Notes & Command History — v2.2.0

---

## v2.2.0 — 2026-04-22

**Product List Sorting, Variant View Mode & XLSX Column Remapping**

Three targeted improvements to product management: default product list sorting by name, new variant view mode with backend filtering, and XLSX inventory import column remapping.

### What's New

**Product List Default Sort**
- `GET /api/v1/products` endpoint already had `@PageableDefault(sort = "name", direction = Sort.Direction.ASC, size = 20)` — verified and confirmed working
- Product list displays in alphabetical order by name by default

**Variant View Mode**
- New `GET /api/v1/products/variants` endpoint with filtering by name, code, power, and inStock status
- Backend: `ProductVariantSpecification` with INNER JOIN to `product` for name/code filters
- Backend: `ProductService.filterVariants()` applies in-memory sorting (product name ASC, then power ASC) to handle multi-field sort across joined entities
- Frontend: `ProductListComponent` with `viewMode` signal toggle (product/variant)
- Frontend: Separate column arrays for product mode and variant mode
- Frontend: Mode toggle resets pagination to page 0 and reloads data
- Frontend: `ProductService.getVariants()` method calls the new backend endpoint

**XLSX Column Remapping**
- `XlsxParserService` already had correct column mapping: col 2 = product code, col 3 = product name
- Verified `InventoryService.processInventory()` correctly uses `parsedRow.getProductName()` for new product creation
- No backend changes needed — existing implementation already correct

### Backend Updates

**New Files**
- `ProductVariantSpecification.java` — filtering by name/code/power/inStock with product JOIN

**Modified Files**
- `ProductService.java` — `filterVariants()` method with in-memory sorting and manual pagination
- `ProductController.java` — `GET /api/v1/products/variants` endpoint

### Frontend Updates

**Modified Files**
- `ProductListComponent.ts` — added `viewMode` signal, separate column arrays, dual-mode rendering
- `ProductListComponent.html` — `<mat-button-toggle-group>` for view mode toggle, conditional table rendering
- `ProductService.ts` — added `getVariants()` method
- `product.model.ts` — added `VariantListItem` interface

### Testing

- Backend: 157 unit tests — all passing
- Frontend: Builds successfully with no TypeScript errors

### Technical Notes

- Variant list sorting handled in-memory because JPA `@PageableDefault` cannot reference joined entity properties (`product.name`)
- `ProductVariantRepository` extends `JpaSpecificationExecutor<ProductVariant>` for specification-based queries
- XLSX import column mapping verified: col 2 (product code) and col 3 (product name) are correctly parsed and stored

---

## Command History

### Phase 8 — v2.2.0 Implementation

#### Spec Creation — Product List Sorting, Variant View Mode & XLSX Column Remapping

**Feature:** `product-list-variant-inventory-updates`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request for three targeted improvements: product list default sort by name, new variant view mode, and XLSX column remapping verification.

**Spec Refinements during design:**
- Variant list sorting: product name ASC, then power ASC (multi-field sort across joined entities)
- Variant endpoint: `GET /api/v1/products/variants` with name/code/power/inStock filters
- Frontend: separate column arrays for product vs variant modes, dual-table rendering

**Output:**
- `.kiro/specs/product-list-variant-inventory-updates/requirements.md` — 10 requirements
- `.kiro/specs/product-list-variant-inventory-updates/design.md` — variant filtering, 10 correctness properties
- `.kiro/specs/product-list-variant-inventory-updates/tasks.md` — 12 top-level tasks

#### Spec Execution — All Required Tasks

- Tasks 1–3: XLSX column mapping verified — no changes needed
- Tasks 4–9: `ProductVariantSpecification` created; `filterVariants()` added; `GET /api/v1/products/variants` endpoint added
- Tasks 10–11: `VariantListItem` interface, `getVariants()` method, `viewMode` toggle, dual-table rendering
- Task 12: 157/157 backend tests passing, frontend builds successfully

#### Technical Implementation Details

- Sorting issue: `@PageableDefault(sort = {"name", "power"})` caused `PropertyReferenceException` because "name" doesn't exist on `ProductVariant` — resolved with in-memory sorting in `filterVariants()`
- Frontend type safety: separate tables for product and variant modes with correct datasource types

---

## Final Sprint Status (v2.2.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Product List Sorting, Variant View Mode & XLSX Column Remapping | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Total specs created:** 6 features (cumulative)
**New endpoints:** `GET /api/v1/products/variants`
**New specifications:** `ProductVariantSpecification`
**Backend tests:** 157 passing
**Frontend build:** Success (no errors)
