# Release Notes — v4.0.0

---

## v4.0.0 — 2026-05-20

**Feature: Loyalty Point System**

Major release adding a complete loyalty point system. Customers earn points on order confirmation, points are reversed on returns, and administrators can manually adjust point balances. Full audit trail with pessimistic concurrency protection.

---

### What's New

**Point Earning on Order Confirmation**

- Points equal to `order.totalPrice` are automatically earned when an order transitions from DRAFT to CONFIRMED
- Both `currentPoint` and `lifetimePoint` fields on the Customer entity are incremented
- A `PointTransaction` record (type=EARN, status=SUCCESS) is created for every point-earning event
- Idempotency enforced via `order.orderPointStatus` (PENDING → EARNED) — duplicate confirmations do not double-earn points

**Point Reversal on Order Return**

- Earned points are deducted from `currentPoint` when a confirmed order transitions to RETURNED
- `lifetimePoint` remains unchanged — lifetime total is never reduced
- A `PointTransaction` record (type=REVERSE, status=SUCCESS) is created
- The original EARN transaction is marked REVERSED for audit integrity
- Idempotency enforced via `orderPointStatus` (EARNED → REVERSED)

**Manual Point Adjustment**

- Administrators can manually adjust customer points (positive or negative) with a required description
- A `PointTransaction` record (type=ADJUST or DEDUCT) is created with `createdBy` field
- Negative `currentPoint` balance is prevented
- Positive adjustments affect both `currentPoint` and `lifetimePoint`; negative adjustments affect `currentPoint` only

**Point Transaction History**

- Paginated point transaction history per customer, sorted by most recent first
- Each transaction shows: type, pointChange, balanceAfter, description, status, and createdAt
- Accessible from the customer detail screen via a "Point History" button

**Concurrency Protection**

- Pessimistic locking (`SELECT ... FOR UPDATE`) on customer rows during point mutations
- `@Retryable` annotation handles `CannotAcquireLockException` (3 retries, 50ms backoff)
- Serializes concurrent point operations to prevent race conditions and balance corruption

**Customer Point Fields**

- `currentPoint` (INT, DEFAULT 0) — the customer's current redeemable point balance
- `lifetimePoint` (INT, DEFAULT 0) — the customer's total lifetime accumulated points (immutable, never decreases)
- Both fields added to the Customer entity and visible in the customer detail screen

---

### Backend Changes

**New Module: `com.oms.loyalty`**

| File | Description |
|---|---|
| `LoyaltyService.java` | Core service: `earnPoints()`, `reversePoints()`, `adjustPoints()`, `getTransactionHistory()` |
| `LoyaltyController.java` | REST endpoints for point adjustments and transaction history |
| `PointTransaction.java` | JPA entity — records every point change with type, amount, balance, description, status |
| `PointTransactionRepository.java` | JPA repository with `findByCustomerIdOrderByCreatedAtDesc()` pagination |
| `PointTransactionStatus.java` | Enum: `SUCCESS`, `REVERSED` |
| `PointTransactionType.java` | Enum: `EARN`, `REVERSE`, `ADJUST`, `DEDUCT` |
| `dto/PointTransactionResponse.java` | Response DTO with type, pointChange, balanceAfter, description, status, createdAt |
| `dto/AdjustPointsRequest.java` | Request DTO with `pointChange` (int) and `description` (required string) |

**Modified Entities**

- `Customer.java` — added `currentPoint` (int, default 0) and `lifetimePoint` (int, default 0) fields
- `Order.java` — added `orderPointStatus` field (`OrderPointStatus` enum: PENDING, EARNED, REVERSED)

**Modified Services**

- `OrderService.java` — `createOrder()` sets `orderPointStatus = PENDING`; `updateStatus()` calls `loyaltyService.earnPoints()` on CONFIRMED and `loyaltyService.reversePoints()` on RETURNED
- `CustomerRepository.java` — added `findByIdForUpdate()` with `@Lock(PESSIMISTIC_WRITE)` and `@Query("SELECT ... FOR UPDATE")`
- `OrderRepository.java` — added `findByIdForUpdate()` with pessimistic lock

**New Endpoints**

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/loyalty/{customerId}/adjust` | Manual point adjustment (admin only) |
| `GET` | `/api/v1/loyalty/{customerId}/transactions` | Paginated point transaction history |

**Flyway Migrations**

| Version | File | Description |
|---|---|---|
| V24 | `V24__add_customer_points.sql` | Adds `current_point` and `lifetime_point` columns to `customer` table |
| V25 | `V25__create_point_transaction_table.sql` | Creates `point_transaction` table with indexes on `customer_id` and `created_at` |

---

### Frontend Changes

**New Module: `features/loyalty`**

| File | Description |
|---|---|
| `loyalty.model.ts` | `PointTransaction`, `AdjustPointsRequest`, `PointTransactionType` types |
| `loyalty.service.ts` | `getTransactionHistory()`, `adjustPoints()` methods |
| `adjust-points-dialog/` | Angular Material dialog for manual point adjustment with description field |
| `transaction-history/` | Paginated transaction history component with type badges and balance tracking |

**Modified Components**

- `customer-detail/customer-detail.component.ts` — added "Point History" and "Adjust Points" buttons, displays `currentPoint` and `lifetimePoint` values
- `customer-detail/customer-detail.component.html` — point balance display card section

---

### Stories

| Story | Description | Status |
|---|---|---|
| 14.1 | Customer Point Fields & Database Schema | done |
| 14.2 | Earn Points on Order Confirmation | done |
| 14.3 | Reverse Points on Order Return | done |
| 14.4 | Point Transaction History | done |
| 14.5 | Manual Point Adjustment | done |
| 14.6 | Concurrency Protection for Point Updates | done |

---

### Testing

- Backend: `mvn compile` passes
- Frontend: TypeScript compilation succeeds; Angular build succeeds
- Manual verification: points earned on confirmation, reversed on return, adjustment dialog, transaction history pagination
