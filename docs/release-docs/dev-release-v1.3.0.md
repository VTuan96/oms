# Release Notes & Command History — v1.3.0

---

## v1.3.0 — 2026-04-08

**Basket Customer Phone Search + Timestamp Migration**

Two major enhancements: phone-based customer search in the basket module with inline customer creation, and migration of all date fields to full datetime precision.

### What's New

**Basket Customer Phone Search**
- Replaced static customer dropdown with phone number autocomplete input
- Real-time customer search by phone with 300ms debounce, minimum 3 characters, max 10 results
- "Add Customer" button when no matches found — opens inline modal for customer creation
- Newly created customers auto-selected into the basket
- Backend: Extended `CustomerSpecification` and `CustomerService` with phone-based filtering
- Frontend: New `AddCustomerDialogComponent` with reactive form (name, phone pre-filled, email, address, type)
- API: `GET /api/v1/customers?phone={term}&size=10` returns up to 10 matching customers

**Timestamp Migration — Date to DateTime**
- Migrated all date fields from `DATE`/`LocalDate` to `TIMESTAMP`/`LocalDateTime` across Order, Cart, and Basket modules
- Flyway V7 migration: Renamed `order.date` → `order.created_at TIMESTAMP`, `cart.date` → `cart.created_at TIMESTAMP`
- Added `basket.created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP`
- Existing DATE values preserved as midnight timestamps (`T00:00:00`)

### Backend Updates

**Customer Phone Search**
- `CustomerSpecification.withFilters()`: Added phone predicate with case-insensitive LIKE matching
- `CustomerService.filter()`: Extended signature to accept phone parameter
- `CustomerController.filter()`: Added `@RequestParam phone` with automatic page size override to 10 when phone search is active

**Timestamp Migration**
- Order, Cart, and Basket entities now use `LocalDateTime createdAt` field with `@Column(name="created_at")`
- OrderService: `createOrder()` and cart item creation use `LocalDateTime.now()`
- OrderService: `toResponse()` and `toDetailResponse()` serialize datetime as ISO-8601 strings
- OrderSpecification: Date range filters convert `LocalDate` boundaries to `LocalDateTime` (start/end of day)
- ReportService: `resolveFrom()` and `resolveTo()` return `LocalDateTime` boundaries; `exportOrdersCsv()` formats datetime as `yyyy-MM-dd HH:mm:ss`
- Jackson configuration: LocalDateTime serializes to ISO-8601 without timezone offset

### Frontend Updates

**Basket Customer Phone Search**
- `BasketComponent`: Replaced customer mat-select with phone autocomplete input
- `phoneSearchControl` with debounce(300ms), distinctUntilChanged, min 3 chars guard
- `customerSuggestions` signal displays up to 10 matching customers (name + phone)
- Loading spinner shown during search
- "Add Customer" button visible when no results and term ≥ 3 chars
- `AddCustomerDialogComponent`: Reactive form with name (required), phone (pre-filled), email, address, type (required)
- Error handling: API errors displayed inline in modal, modal stays open on error
- Auto-select: Newly created customer automatically selected into basket

**Timestamp Migration**
- Order list and detail components display dates with time: `dd/MM/yyyy HH:mm` format using DatePipe
- Report date range inputs remain as date pickers (date-only selection)
- CSV export shows full datetime in `yyyy-MM-dd HH:mm:ss` format
- Null-safe formatting: empty string on null/missing values

### Tech Updates

- Added `java.time.LocalDateTime` and `DateTimeFormatter` imports
- Added `DatePipe` to Angular standalone components
- Extended `CustomerSpecification` with phone predicate
- Overloaded `OrderSpecification.withFilters()` to accept `LocalDateTime` parameters
- New `AddCustomerDialogComponent` with Material Dialog integration

### Data Integrity

- All existing orders and cart items migrated with timestamps at midnight of original date
- Round-trip serialization/deserialization preserves seconds precision
- Null-safe datetime handling in all service methods
- Phone search: case-insensitive partial matching, max 10 results per query

### Testing

- Backend: 6 unit tests for phone filtering (CustomerServiceTest, CustomerSpecificationTest)
- Backend: 6 unit tests for timestamp migration (OrderServiceTest, OrderSpecificationTest, ReportServiceTest)
- Frontend: 6 unit tests for BasketComponent autocomplete and dialog integration
- Frontend: 7 unit tests for AddCustomerDialogComponent form validation and error handling
- Property-based tests: jqwik for backend (Properties 6–8), fast-check for frontend (Properties 1–5, 9–14)

---

## Command History

### Phase 4 — Implementation (continued)

#### Spec Creation — Basket Customer Phone Search Feature

**Feature:** `basket-customer-search`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to replace dropdown customer selector with phone autocomplete search
**Output:**
- `.kiro/specs/basket-customer-search/requirements.md` — 6 requirements
- `.kiro/specs/basket-customer-search/design.md` — 14 correctness properties, error handling table
- `.kiro/specs/basket-customer-search/tasks.md` — 11 top-level tasks

**Implementation Summary:**
- Backend: Extended `CustomerSpecification.withFilters()` with phone predicate; `CustomerService.filter()` accepts phone param; `CustomerController` adds phone query param with size-10 default
- Frontend: Refactored `BasketComponent` — removed mat-select, added `phoneSearchControl` with debounce(300ms), min 3 chars, max 10 results; created `AddCustomerDialogComponent` with reactive form
- Tests: 6 unit tests for BasketComponent, 7 unit tests for AddCustomerDialogComponent

Sprint status: `basket-customer-search` feature → `done`

---

#### Spec Creation — Timestamp Migration Feature

**Feature:** `timestamp-migration`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to replace date fields with timestamp without timezone and display day + time in UI
**Output:**
- `.kiro/specs/timestamp-migration/requirements.md` — 10 requirements
- `.kiro/specs/timestamp-migration/design.md` — Flyway V7 migration SQL, 4 correctness properties
- `.kiro/specs/timestamp-migration/tasks.md` — 13 top-level tasks

Sprint status: `timestamp-migration` feature → `done`

---

## Final Sprint Status (v1.3.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| Basket Customer Phone Search | ✅ Complete (Req + Design + Tasks) | ✅ Implemented |
| Timestamp Migration | ✅ Complete (Req + Design + Tasks) | ✅ Implemented |

**Total specs created:** 2 features
**Total implementation tasks:** 24 tasks (11 + 13)
