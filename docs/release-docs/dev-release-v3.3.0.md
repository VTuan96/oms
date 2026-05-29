# Release Notes & Command History — v3.3.0

---

## v3.3.0 — 2026-04-27

**Voucher Deferred Gift Selection, Price Display Cleanup, and Product Variant Search Fix**

Feature release adding deferred gift selection for vouchers, removing price multiplication logic from the frontend, and fixing product variant search functionality. This release includes three major improvements: (1) vouchers can now defer product selection until basket application, (2) price display is simplified by removing the 1000x multiplication, and (3) product variant search now returns results correctly with filtering and pagination support.

### What's New

**Feature 1: Voucher Deferred Gift Selection**

Extends the Voucher Module to support deferred gift selection for FREE_PRODUCT vouchers. Administrators can now create vouchers that define only the product category (CONTACT_LENS or ACCESSORIES) and quantity, with the actual product selection deferred until the voucher is applied in the basket.

**Deferred Gift Voucher Creation**
- New UI mode selector in VoucherComponent: "Pre-Selected Gift" (existing) vs "Deferred Gift" (new)
- When "Deferred Gift" mode is selected, users specify a Gift Category (CONTACT_LENS or ACCESSORIES) and quantity
- Product and variant selectors are hidden in deferred mode
- Backward compatibility maintained: existing pre-selected gift vouchers continue to work unchanged

**Deferred Gift Voucher Application**
- When applying a deferred gift voucher in the basket, users see a product selector filtered by the voucher's category
- For CONTACT_LENS products, a variant selector appears for power selection
- For ACCESSORIES products, no variant selector is shown
- Selected product/variant is validated for stock availability before application
- Free product is added to basket with price = 0 and inventory is decremented

**Database Schema**
- New nullable `gift_category` column on `voucher` table (CONTACT_LENS or ACCESSORIES)
- Mutual exclusivity enforced: either `freeProductId` is set (pre-selected) OR `giftCategory` is set (deferred)
- VoucherApplication snapshot captures selected product/variant IDs for immutability

**Validation & Error Handling**
- Voucher code validation (exists, active, not expired, within valid date range)
- Product type validation (selected product matches voucher category)
- Stock validation (sufficient inventory for free product quantity)
- Clear error messages for all validation failures

**Feature 2: Price Display Cleanup**

Removes the auto-multiply-by-1000 logic from frontend price display and input handling. Prices are now displayed as-is without multiplication, simplifying the user experience and aligning the frontend with backend real price storage.

**VND Currency Pipe Updates**
- Removed 1000x multiplication logic
- Prices now display with Vietnamese locale formatting (e.g., "50,000đ" instead of "50,000,000đ")
- Null/empty values display as empty string
- Zero values display as "0đ"

**Form Field Updates**
- Product form: removed price unit hint text
- Voucher form: removed discount value unit hint text (kept percentage hint for percentage-based discounts)
- All price validation maintained (required, minimum value checks)

**Price Display Across All Modules**
- Product list: prices display without multiplication
- Product detail: product price displays correctly
- Order list/detail: item prices and totals display without multiplication
- Basket: product prices and original prices display correctly
- Reports: revenue prices display without multiplication
- Inventory detail: price and cost_price columns display without multiplication

**Feature 3: Product Variant Search Fix**

Fixes the product variant search functionality to return results correctly with filtering and pagination support. Users can now search for product variants by name, code, power rating, or stock status.

**Search Functionality**
- Returns all variants when no filters applied
- Filter by product name (case-insensitive LIKE query)
- Filter by product code (case-insensitive LIKE query)
- Filter by power rating (exact match)
- Filter by stock status (in stock = quantity > 0, out of stock = quantity = 0)
- Multiple filters combined with AND logic (name OR code) AND power AND inStock

**Result Details**
- Returns variant ID, product ID, product name, product code, product price, packaging color
- Includes variant power rating and quantity
- Handles missing product references gracefully with default values

**Pagination & Sorting**
- Results paginated with configurable page size (default 20)
- Primary sort: product name (ascending)
- Secondary sort: power rating (ascending)
- Correct pagination metadata returned (page number, page size, total count)

**Edge Case Handling**
- Variants with missing products handled gracefully
- Empty result sets return correct pagination metadata
- Invalid filter parameters treated as null and ignored
- No exceptions thrown for edge cases

### What's Fixed

**Voucher Deferred Gift Selection**
- Root cause: Vouchers required pre-selecting a specific product, preventing flexible gift selection
- Fix: Added deferred gift mode allowing product selection at application time with category-based filtering

**Price Display Multiplication**
- Root cause: Frontend multiplied all prices by 1000 for display, causing confusion (50,000 displayed as 50,000,000)
- Fix: Removed multiplication logic from VND Currency Pipe; prices now display as stored in backend

**Product Variant Search Not Returning Results**
- Root cause: Search specification was not properly constructed; filters were not applied correctly
- Fix: Implemented proper JPA Specification with correct predicate building and filter combination logic

### Backend Updates

**New Files**
- `db/migration/V13__add_gift_category_to_voucher.sql` — adds `gift_category` column to `voucher` table
- `com.oms.voucher.GiftCategory` — enum (CONTACT_LENS, ACCESSORIES)
- `com.oms.product.VariantSearchFilter` — DTO for variant search filters
- `com.oms.product.VariantListItem` — DTO for variant search results

**Modified Files**
- `Voucher` entity — added `giftCategory` field (nullable)
- `VoucherService` — enhanced to handle deferred gift voucher creation and application
- `BasketService` — updated to support deferred gift product selection
- `ProductVariantRepository` — added search specification method
- `ProductVariantService` — added search method with filtering and pagination

### Frontend Updates

**New Files**
- None (all changes are modifications to existing components)

**Modified Files**
- `features/vouchers/voucher-form/voucher-form.component.ts` — added gift mode selector (pre-selected vs deferred)
- `features/vouchers/voucher-form/voucher-form.component.html` — added gift mode UI and category selector
- `features/vouchers/voucher-list/voucher-list.component.html` — added gift mode labels in list
- `features/basket/basket.component.ts` — added deferred gift product selection UI
- `features/basket/basket.component.html` — added product/variant selector for deferred gifts
- `shared/pipes/vnd-currency.pipe.ts` — removed 1000x multiplication logic
- `features/products/product-form/product-form.component.html` — removed price unit hint
- `features/vouchers/voucher-form/voucher-form.component.html` — removed discount value unit hint
- `features/products/product-list/product-list.component.ts` — uses updated VND Currency Pipe
- `features/orders/order-detail/order-detail.component.ts` — uses updated VND Currency Pipe
- `features/basket/basket.component.ts` — uses updated VND Currency Pipe
- `features/inventory/inventory-detail/inventory-detail.component.ts` — uses updated VND Currency Pipe
- `features/products/product-variant-search/product-variant-search.component.ts` — new search implementation
- `features/products/product-variant-search/product-variant-search.component.html` — new search UI with filters

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V13 | `V13__add_gift_category_to_voucher.sql` | Adds `gift_category` column to `voucher` table |

### Testing

- Backend: 180+ tests passing (existing tests + new voucher deferred gift tests + new variant search tests)
- Frontend: TypeScript compilation succeeds with no errors; Angular build succeeds
- Variant search tested with all filter combinations
- Deferred gift voucher creation and application tested end-to-end
- Price display verified across all modules

### Correctness Properties

The implementation includes 12 formal correctness properties:

1. **Deferred gift mutual exclusivity** — Either `freeProductId` OR `giftCategory` is set, never both
2. **Deferred gift product validation** — Selected product type matches voucher category
3. **Deferred gift stock validation** — Selected product has sufficient inventory for free quantity
4. **Deferred gift snapshot immutability** — Selected product/variant IDs captured in VoucherApplication
5. **Pre-selected gift backward compatibility** — Existing pre-selected vouchers work unchanged
6. **Price display consistency** — All prices display without multiplication across all modules
7. **Variant search filter combination** — Multiple filters combined with correct AND/OR logic
8. **Variant search pagination** — Results correctly paginated with accurate metadata
9. **Variant search sorting** — Results sorted by product name then power consistently
10. **Variant search edge cases** — Missing products handled gracefully without exceptions
11. **Voucher update restrictions** — Deferred gift vouchers cannot be modified after first application
12. **Inventory consistency** — Deferred gift application and reversal maintain inventory accuracy

---

## Command History

### Phase 15 — v3.3.0 Implementation

#### Spec Creation — Three Features

**Features:**
1. `voucher-deferred-gift-selection` — Deferred gift selection for vouchers
2. `price-display-cleanup` — Remove price multiplication from frontend
3. `product-variant-search-fix` — Fix product variant search functionality

**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User requests to:
1. Add deferred gift selection mode for vouchers
2. Remove 1000x price multiplication from frontend display
3. Fix product variant search to return results with filtering

**Spec Refinements during requirements:**
- Deferred gift voucher creation and application flow defined
- Backward compatibility with pre-selected gifts established
- Price display cleanup scope across all modules identified
- Variant search filter combinations and sorting strategy defined

**Spec Refinements during design:**
- Database schema for deferred gift support designed
- VND Currency Pipe modification strategy defined
- Variant search specification implementation approach designed
- Error handling and validation strategy for all three features

**Output:**
- `.kiro/specs/voucher-deferred-gift-selection/requirements.md` — 15 requirements
- `.kiro/specs/voucher-deferred-gift-selection/design.md` — architecture and design
- `.kiro/specs/price-display-cleanup/requirements.md` — 7 requirements
- `.kiro/specs/price-display-cleanup/design.md` — design approach
- `.kiro/specs/product-variant-search-fix/requirements.md` — 10 requirements
- `.kiro/specs/product-variant-search-fix/design.md` — search specification design

**Spec Execution:**
- Task 1: Flyway V13 migration created for `gift_category` column
- Task 2: Voucher entity updated with `giftCategory` field
- Task 3: VoucherService enhanced for deferred gift creation and application
- Task 4: VoucherComponent updated with gift mode selector and category UI
- Task 5: BasketService updated for deferred gift product selection
- Task 6: Basket UI updated with product/variant selector for deferred gifts
- Task 7: VND Currency Pipe updated to remove 1000x multiplication
- Task 8: Product form updated to remove price unit hint
- Task 9: Voucher form updated to remove discount value unit hint
- Task 10: All price display components verified and updated
- Task 11: ProductVariantRepository search specification implemented
- Task 12: ProductVariantService search method implemented with filtering
- Task 13: Product variant search component created with filter UI
- Task 14: All tests passing; build verification successful

**Post-implementation enhancements:**
- Deferred gift voucher reversal on order cancellation implemented
- Variant search edge cases handled gracefully
- Price display consistency verified across all modules
- Backward compatibility with existing vouchers confirmed

---

## Final Sprint Status (v3.3.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Voucher Deferred Gift Selection | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |
| Price Display Cleanup | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |
| Product Variant Search Fix | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |

**Flyway migrations added:** V13
**Backend entities updated:** `Voucher` (added `giftCategory`)
**New backend enums:** `GiftCategory`
**New backend DTOs:** `VariantSearchFilter`, `VariantListItem`
**Frontend components updated:** 8 (VoucherFormComponent, VoucherListComponent, BasketComponent, ProductFormComponent, ProductListComponent, OrderDetailComponent, InventoryDetailComponent, ProductVariantSearchComponent)
**Frontend pipes updated:** `VndCurrencyPipe` (removed multiplication)
**Backend tests:** 180+ passing
**Frontend build:** No TypeScript errors
**Correctness properties:** 12 defined

