# Release Notes & Command History — v3.0.0

---

## v3.0.0 — 2026-04-26

**UUID Entity Migration, Database Schema Fix & Frontend UUID ID Type Fix**

Major breaking release migrating all entity primary keys from auto-increment integers to UUID strings, removing all database-level foreign key constraints, fixing the resulting CHAR/VARCHAR schema mismatch, and updating the entire frontend to use `string` types for all ID fields.

### What's New

**UUID Entity Migration (Backend)**
- All 11 entity primary keys migrated from `INT AUTO_INCREMENT` to `CHAR(36)` UUID strings: `User`, `Customer`, `Product`, `ProductVariant`, `Order`, `Cart`, `Basket`, `Voucher`, `VoucherApplication`, `InventoryRecord`, `InventoryRow`
- UUIDs generated at the application layer via `@PrePersist` — no database sequence dependency
- All JPA relationship annotations removed (`@ManyToOne`, `@OneToMany`, `@OneToOne`, `@ManyToMany`, `@JoinColumn`, `cascade`, `orphanRemoval`, `mappedBy`) — entities are now plain data holders with `String` FK fields
- All FK reference columns changed from `INT` to `CHAR(36)` across all tables
- All database-level `FOREIGN KEY` constraints dropped — referential integrity enforced exclusively in the service layer via `EntityNotFoundException`
- All repositories updated to `JpaRepository<Entity, String>`
- All service method signatures, controller path variables, and DTOs updated to use `String` IDs
- Flyway V18 migration: `V18__uuid_migration_and_fk_removal.sql` — drops FK constraints, alters all PK and FK columns, sets UUID defaults for existing rows

**Database Schema CHAR to VARCHAR Fix (Backend)**
- After V18 migration, entity annotations expected `VARCHAR(36)` but the database had `CHAR(36)` — Hibernate schema validation failed on startup
- Flyway V19 migration: `V19__char_to_varchar_conversion.sql` — converts all `CHAR(36)` columns to `VARCHAR(36)` across all 11 affected tables
- All entity `@Column(columnDefinition = "CHAR(36)")` annotations replaced with `@Column(length = 36)` to match the new `VARCHAR(36)` schema
- Application now starts cleanly with `ddl-auto=validate`

**Frontend UUID ID Type Fix**
- All frontend models updated: `id`, `customerId`, `productId`, `variantId`, and all other ID fields changed from `number` to `string`
- All services updated: `getById()`, `update()`, `delete()`, and related methods now accept `string` IDs
- All components updated: removed all `Number()` conversions of UUID strings (which produced `NaN`)
- All detail screens (Order, Product, Customer, Voucher, Inventory) now load correctly with UUID string IDs
- TypeScript compilation succeeds with no type errors

### What's Fixed

**Schema Validation Failure on Startup**
- Root cause: V18 created `CHAR(36)` columns but entity annotations specified `VARCHAR(36)` — Hibernate `ddl-auto=validate` rejected the mismatch
- Fix: V19 migration converts all `CHAR(36)` to `VARCHAR(36)`; entity annotations updated to `@Column(length = 36)`

**Detail Screens Failing to Load (NaN IDs)**
- Root cause: Frontend models had `number` type IDs; UUID strings converted via `Number(uuid)` produced `NaN`; API calls with `NaN` IDs failed
- Fix: All frontend models, services, and components updated to use `string` type for all ID fields; all `Number()` conversions removed

**Order Detail Loading Bug**
- `OrderService.findById()` was calling `cartRepository.findByOrderIdWithVouchers()` which failed due to old relationship structure
- Fixed JPQL query to use new `String` FK field structure; `OrderService` method signatures updated to accept `String` IDs

### Backend Updates

**New Files**
- `db/migration/V18__uuid_migration_and_fk_removal.sql` — UUID migration and FK constraint removal
- `db/migration/V19__char_to_varchar_conversion.sql` — CHAR(36) to VARCHAR(36) conversion
- `com.oms.database.SchemaValidationCharToVarcharBugExplorationTest.java`
- `com.oms.database.CharToVarcharPreservationTest.java`

**Modified Files**
- All 11 entity classes: `User`, `Customer`, `Product`, `ProductVariant`, `Order`, `Cart`, `Basket`, `Voucher`, `VoucherApplication`, `InventoryRecord`, `InventoryRow`
- All 11 repositories: updated generic type parameter from `Integer` to `String`
- All service classes: `OrderService`, `BasketService`, `VoucherService`, `ProductService`, `InventoryService`, `UserService`, `CustomerService`
- All controller classes: path variables updated to `String`
- All DTO classes: ID fields updated to `String`
- `CartRepository.java` — JPQL query updated for new entity structure

### Frontend Updates

**Modified Files**
- `features/orders/order.model.ts` — `id`, `customerId` changed to `string`
- `features/orders/order.service.ts` — `getById()`, `updateStatus()` accept `string`
- `features/orders/order-detail/order-detail.component.ts` — ID passed as string
- `features/products/product.model.ts` — `id` changed to `string`
- `features/products/product.service.ts` — `getById()`, `update()`, `delete()` accept `string`
- `features/products/product-detail/product-detail.component.ts`
- `features/products/product-form/product-form.component.ts`
- `features/customers/customer.model.ts` — `id` changed to `string`
- `features/customers/customer.service.ts` — `getById()`, `update()`, `delete()` accept `string`
- `features/customers/customer-detail/customer-detail.component.ts`
- `features/customers/customer-form/customer-form.component.ts`
- `features/vouchers/voucher.model.ts` — `id` changed to `string`
- `features/vouchers/voucher.service.ts` — `getById()`, `update()`, `delete()` accept `string`
- `features/vouchers/voucher-form/voucher-form.component.ts`
- `features/basket/basket.model.ts` — `id`, `productId`, `variantId` changed to `string`
- `features/basket/basket.service.ts` — all ID parameters changed to `string`
- `features/inventory/inventory.service.ts` — `getById()`, `update()`, `delete()` accept `string`
- `features/inventory/inventory-detail/inventory-detail.component.ts`

### Flyway Migrations

| Version | File | Description |
|---|---|---|
| V18 | `V18__uuid_migration_and_fk_removal.sql` | Drop all FK constraints; alter all PK columns to `CHAR(36)`; alter all FK reference columns to `CHAR(36)`; set UUID defaults for existing rows |
| V19 | `V19__char_to_varchar_conversion.sql` | Convert all `CHAR(36)` columns to `VARCHAR(36)` across all 11 affected tables |

### Testing

- Backend: 170 tests passing (includes new schema validation exploration and preservation tests)
- Frontend: TypeScript compilation succeeds with no type errors; all detail screens load correctly with UUID IDs
- Property-based tests confirm schema conversion preserves all data and referential integrity

---

## Command History

### Phase 12 — v3.0.0 Implementation

#### Spec Creation — UUID Entity Migration Feature

**Feature:** `uuid-entity-migration`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Input:** User request to migrate all entity IDs from auto-increment integers to UUID strings and remove all database-level FK constraints.

**Spec Refinements during requirements:**
- DTO embedding strategy added (Requirement 6b) — summary DTOs use only `String` ID, detail DTOs embed nested objects only when needed
- Unique constraint preservation requirement added (Requirement 13)
- Hibernate validation compatibility requirement added (Requirement 14)

**Spec Refinements during design:**
- `@PrePersist` UUID generation strategy chosen over `@GeneratedValue(strategy = GenerationType.UUID)` for broader compatibility
- FK constraint drop order specified to avoid constraint violation errors during migration
- Application-layer referential integrity validation patterns documented

**Output:**
- `.kiro/specs/uuid-entity-migration/requirements.md` — 14 requirements, 80+ acceptance criteria
- `.kiro/specs/uuid-entity-migration/design.md` — migration strategy, entity changes, correctness properties
- `.kiro/specs/uuid-entity-migration/tasks.md` — implementation tasks

#### Spec Creation — Database Schema CHAR to VARCHAR Fix

**Feature:** `database-schema-char-to-varchar-fix`
**Workflow:** Bugfix (Requirements → Design → Tasks)

**Root Cause Analysis:**
- V18 migration created `CHAR(36)` columns
- Entity annotations specified `VARCHAR(36)` (via `columnDefinition`)
- Hibernate `ddl-auto=validate` rejected the type mismatch on startup

**Output:**
- `.kiro/specs/database-schema-char-to-varchar-fix/bugfix.md` — Bug condition (1.1–1.2), expected behavior (2.1–2.4), preservation (3.1–3.4)
- `.kiro/specs/database-schema-char-to-varchar-fix/design.md` — V19 migration design, correctness properties
- `.kiro/specs/database-schema-char-to-varchar-fix/tasks.md` — 4 tasks

**Spec Execution:**
- Task 1: `SchemaValidationCharToVarcharBugExplorationTest.java` — confirmed bug (CHAR vs VARCHAR mismatch)
- Task 2: `CharToVarcharPreservationTest.java` — 5 preservation property tests established baseline
- Task 3: V19 migration created; all entity annotations updated from `columnDefinition = "CHAR(36)"` to `length = 36`
- Task 4: 170/170 backend tests passing

#### Spec Creation — Frontend UUID ID Type Fix

**Feature:** `frontend-uuid-id-type-fix`
**Workflow:** Bugfix (Requirements → Design → Tasks)

**Root Cause Analysis:**
- Frontend models had `number` type for all ID fields
- Backend now returns UUID strings for all IDs
- `Number(uuid_string)` → `NaN` — all ID-based API calls and routing broke

**Output:**
- `.kiro/specs/frontend-uuid-id-type-fix/bugfix.md` — Bug condition (1.1–1.4), expected behavior (2.1–2.4), preservation (3.1–3.5)
- `.kiro/specs/frontend-uuid-id-type-fix/design.md` — affected files, fix strategy, PBT approach
- `.kiro/specs/frontend-uuid-id-type-fix/tasks.md` — 4 phases

**Spec Execution:**
- Phase 1: Bug condition exploration test (`product.model.pbt.spec.ts`) — confirmed UUID string ID type mismatch
- Phase 2: 6 preservation property test suites (58 tests) established baseline for all services
- Phase 3: All 6 model files and 6 service files updated to `string` type; all `Number()` conversions removed
- Phase 4: TypeScript compilation succeeds; 412 unit tests pass; all preservation tests pass

---

## Final Sprint Status (v3.0.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| UUID Entity Migration | ✅ Complete (Req + Design + Tasks) | ✅ Implemented & tested |
| Database Schema CHAR to VARCHAR Fix | ✅ Complete (Bugfix + Design + Tasks) | ✅ Implemented & tested |
| Frontend UUID ID Type Fix | ✅ Complete (Bugfix + Design + Tasks) | ✅ Implemented & tested |

**Total specs created:** 15 features (cumulative)
**Flyway migrations added:** V18, V19
**Entities migrated to UUID:** 11 (User, Customer, Product, ProductVariant, Order, Cart, Basket, Voucher, VoucherApplication, InventoryRecord, InventoryRow)
**FK constraints removed:** All database-level constraints dropped
**Frontend files updated:** 18 files (models, services, components)
**Backend tests:** 170 passing
**Frontend build:** No TypeScript errors
