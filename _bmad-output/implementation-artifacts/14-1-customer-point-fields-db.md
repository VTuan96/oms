# Story 14.1: Customer Point Fields & Database Schema

Status: review

## Story

As a system,
I want customer entities to have currentPoint and lifetimePoint fields,
so that point balances can be tracked per customer.

## Acceptance Criteria

1. **Given** a customer exists in the system, **When** I query their point summary, **Then** I see `currentPoint` and `lifetimePoint` values, both defaulting to 0.
2. Flyway migration V28 adds `current_point` (INT, DEFAULT 0) and `lifetime_point` (INT, DEFAULT 0) to the `customer` table.
3. Flyway migration V28 adds `order_point_status` (VARCHAR) column to the `order` table, default NULL.
4. Flyway migration V28 creates the `point_transaction` table per the schema below.
5. `Customer.java` entity includes `currentPoint` (int) and `lifetimePoint` (int) fields mapped to the new columns.
6. `Order.java` entity includes `orderPointStatus` field mapped as `@Enumerated(EnumType.STRING)` with enum values `PENDING`, `EARNED`, `REVERSED`.
7. New `PointTransaction.java` entity in package `com.oms.loyalty` with the schema below.
8. New `PointTransactionStatus` enum: `SUCCESS`, `FAILED`, `REVERSED`.
9. New `PointTransactionType` enum: `EARN`, `DEDUCT`, `ADJUST`, `REVERSE`.
10. `CustomerController.getById()` returns `currentPoint` and `lifetimePoint` in the response.
11. Angular `Customer` model updated with `currentPoint: number` and `lifetimePoint: number`.

## Tasks / Subtasks

- [x] Task 1: Create Flyway migration V28 (AC: #2, #3, #4)
  - [x] 1.1 Add `current_point INT DEFAULT 0` to `customer` table
  - [x] 1.2 Add `lifetime_point INT DEFAULT 0` to `customer` table
  - [x] 1.3 Add `order_point_status VARCHAR(20) NULL` to `order` table
  - [x] 1.4 Create `point_transaction` table with columns: `id CHAR(36) PK`, `customer_id CHAR(36) NOT NULL`, `order_id CHAR(36) NULL`, `type VARCHAR(20) NOT NULL`, `point_change INT NOT NULL`, `balance_after INT NOT NULL`, `description VARCHAR(500) NULL`, `status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS'`, `created_at TIMESTAMP NOT NULL`, `created_by VARCHAR(100) NULL`
- [x] Task 2: Update `Customer.java` entity (AC: #5)
  - [x] 2.1 Add `private int currentPoint = 0;` field
  - [x] 2.2 Add `private int lifetimePoint = 0;` field
- [x] Task 3: Update `Order.java` entity (AC: #6)
  - [x] 3.1 Add `@Enumerated(EnumType.STRING) private OrderPointStatus orderPointStatus;` field
  - [x] 3.2 Create `OrderPointStatus` enum: `PENDING`, `EARNED`, `REVERSED`
- [x] Task 4: Create loyalty domain package (AC: #7, #8, #9)
  - [x] 4.1 Create `com.oms.loyalty` package
  - [x] 4.2 Create `PointTransactionType` enum: `EARN`, `DEDUCT`, `ADJUST`, `REVERSE`
  - [x] 4.3 Create `PointTransactionStatus` enum: `SUCCESS`, `FAILED`, `REVERSED`
  - [x] 4.4 Create `PointTransaction.java` entity (UUID PK, loose FK references, `createdAt`, all fields per schema)
- [x] Task 5: Update API response (AC: #10)
  - [x] 5.1 Update `CustomerResponse` DTO to include `currentPoint` and `lifetimePoint`
  - [x] 5.2 Update response mapping in `CustomerService`
- [x] Task 6: Update frontend model (AC: #11)
  - [x] 6.1 Add `currentPoint: number;` and `lifetimePoint: number;` to `customer.model.ts`

## Dev Notes

### Architecture Patterns to Follow

- **Entity pattern**: All entities use UUID String PK with `@PrePersist` generator, `@Getter/@Setter` from Lombok. See `Customer.java` and `OrderStatusEvent.java` as templates.
- **Enum serialization**: All enums use `@Enumerated(EnumType.STRING)`. Never use ordinal.
- **Loose FK references**: FK fields are plain `String` columns with no `@ManyToOne`/`@OneToMany` JPA annotations. All FK constraints were dropped in V18. Referential integrity enforced at application layer.
- **Flyway naming**: `V28__add_loyalty_point_schema.sql` (next version after V27). Table/column names use `snake_case`.
- **API response pattern**: All responses wrap in `ApiResponse<T>` with `{ "data": { ... } }` format. `PagedResponse<T>` for lists.
- **DTO pattern**: Separate request/response DTOs in `dto/` subpackage per domain. Response DTOs use `@Builder` + `@Data`.
- **Integer arithmetic**: `currentPoint` and `lifetimePoint` are `int`, never `BigDecimal` or `double`.

### PointTransaction Table Schema

```sql
CREATE TABLE point_transaction (
    id CHAR(36) NOT NULL,
    customer_id CHAR(36) NOT NULL,
    order_id CHAR(36) NULL,
    type VARCHAR(20) NOT NULL,
    point_change INT NOT NULL,
    balance_after INT NOT NULL,
    description VARCHAR(500) NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS',
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100) NULL,
    PRIMARY KEY (id)
);
```

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../customer/Customer.java` | ADD `currentPoint`, `lifetimePoint` fields |
| `backend/.../customer/dto/CustomerResponse.java` | ADD `currentPoint`, `lifetimePoint` fields |
| `backend/.../order/Order.java` | ADD `orderPointStatus` field |
| `frontend/.../customers/customer.model.ts` | ADD `currentPoint`, `lifetimePoint` |

### Files Being Created

| File | Package |
|------|---------|
| `V28__add_loyalty_point_schema.sql` | `db/migration/` |
| `OrderPointStatus.java` | `com.oms.order` |
| `PointTransaction.java` | `com.oms.loyalty` |
| `PointTransactionType.java` | `com.oms.loyalty` |
| `PointTransactionStatus.java` | `com.oms.loyalty` |

### References

- [Source: _bmad-output/planning-artifacts/architecture.md#Loyalty Point System]
- [Source: _bmad-output/planning-artifacts/epics.md#Epic 14, FR55, FR57]
- [Source: backend/.../customer/Customer.java] — entity template
- [Source: backend/.../order/OrderStatusEvent.java] — audit entity template
- [Source: backend/.../db/migration/V27__add_dia_gdia_gdia_type_to_product.sql] — migration template

## Dev Agent Record

### Agent Model Used

Claude (CommandCodeBot)

### Debug Log References

### Completion Notes List

All 6 tasks completed. Schema: V28 migration adds `current_point`/`lifetime_point` to customer, `order_point_status` to order, and creates `point_transaction` table. Backend entities updated (Customer, Order) with new fields. New `com.oms.loyalty` package with `PointTransaction`, `PointTransactionType`, `PointTransactionStatus`. `CustomerResponse` DTO and `CustomerService.toResponse()` updated. Frontend `Customer` model extended. Compilation passes (both backend + frontend). All pre-existing tests pass (200/202 — 2 pre-existing failures in AdminOrderRepairService unrelated to this change).

### File List

- `backend/spring-boot/src/main/resources/db/migration/V28__add_loyalty_point_schema.sql` (NEW)
- `backend/spring-boot/src/main/java/com/oms/customer/Customer.java` (MODIFIED — added currentPoint, lifetimePoint)
- `backend/spring-boot/src/main/java/com/oms/customer/dto/CustomerResponse.java` (MODIFIED — added currentPoint, lifetimePoint)
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerService.java` (MODIFIED — updated toResponse())
- `backend/spring-boot/src/main/java/com/oms/order/Order.java` (MODIFIED — added orderPointStatus)
- `backend/spring-boot/src/main/java/com/oms/order/OrderPointStatus.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/loyalty/PointTransaction.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/loyalty/PointTransactionType.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/loyalty/PointTransactionStatus.java` (NEW)
- `frontend/angular/src/app/features/customers/customer.model.ts` (MODIFIED — added currentPoint, lifetimePoint)
