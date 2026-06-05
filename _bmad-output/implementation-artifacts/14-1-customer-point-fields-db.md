# Story 14.1: Customer Point Fields & Database Schema

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want customer entities to have point balance fields and a point transaction table,  
So that loyalty point balances and history can be tracked per customer.

---

## Acceptance Criteria

### AC1: Customer Point Fields
**Given** a customer exists in the system  
**When** I query their data  
**Then** I see `currentPoint` (int, default 0) and `lifetimePoint` (int, default 0) fields

### AC2: Flyway Migration
**Given** the schema migration runs  
**When** V28 is applied  
**Then** `current_point INT DEFAULT 0` and `lifetime_point INT DEFAULT 0` are added to the `customer` table  
**And** `order_point_status VARCHAR(20) NULL` is added to the `order` table  
**And** the `point_transaction` table is created

### AC3: Point Transaction Table
**Given** the migration creates the `point_transaction` table  
**When** I examine the schema  
**Then** it has: id CHAR(36) PK, customer_id CHAR(36) NOT NULL, order_id CHAR(36) NULL, type VARCHAR(20) NOT NULL, point_change INT NOT NULL, balance_after INT NOT NULL, description VARCHAR(500) NULL, status VARCHAR(20) NOT NULL DEFAULT 'SUCCESS', created_at TIMESTAMP NOT NULL, created_by VARCHAR(100) NULL

### AC4: Entities Updated
**Given** the migration is applied  
**When** the backend entities are queried  
**Then** `Customer.java` includes `currentPoint` and `lifetimePoint` fields  
**And** `Order.java` includes `orderPointStatus` field with enum `OrderPointStatus` (PENDING, EARNED, REVERSED)

### AC5: Enums Created
**Given** the loyalty domain is set up  
**When** the enums are available  
**Then** `PointTransactionType` has: EARN, DEDUCT, ADJUST, REVERSE  
**And** `PointTransactionStatus` has: SUCCESS, FAILED, REVERSED

### AC6: API Response Includes Points
**Given** I query a customer via API  
**When** the response is returned  
**Then** `CustomerResponse` includes `currentPoint` and `lifetimePoint`

---

## Technical Requirements

### Backend (Spring Boot)

**Flyway Migration:**
- `V28__add_loyalty_point_schema.sql`:
  - ALTER TABLE customer ADD current_point INT DEFAULT 0
  - ALTER TABLE customer ADD lifetime_point INT DEFAULT 0
  - ALTER TABLE `order` ADD order_point_status VARCHAR(20) NULL
  - CREATE TABLE point_transaction (schema per AC3)

**Entities:**
- `Customer.java` — add `private int currentPoint = 0;` and `private int lifetimePoint = 0;`
- `Order.java` — add `@Enumerated(EnumType.STRING) private OrderPointStatus orderPointStatus;`
- `PointTransaction.java` in `com.oms.loyalty` package — UUID PK, all fields per AC3
- `OrderPointStatus` enum in `com.oms.order` — PENDING, EARNED, REVERSED
- `PointTransactionType` enum in `com.oms.loyalty` — EARN, DEDUCT, ADJUST, REVERSE
- `PointTransactionStatus` enum in `com.oms.loyalty` — SUCCESS, FAILED, REVERSED

**DTOs:**
- `CustomerResponse` — add `currentPoint`, `lifetimePoint` fields
- `CustomerService.toResponse()` — map new fields

**Key Files:**
- `V28__add_loyalty_point_schema.sql` in `db/migration/`
- `Customer.java` — add point fields
- `Order.java` — add orderPointStatus
- `PointTransaction.java` — new entity
- `OrderPointStatus.java`, `PointTransactionType.java`, `PointTransactionStatus.java` — new enums
- `CustomerResponse.java` — add point fields

### Frontend (Angular)

**Model:**
- `customer.model.ts` — add `currentPoint: number` and `lifetimePoint: number`

---

## Dependencies

### Preceded By
- 2-1-add-new-customer

### Followed By
- 14-2-earn-points-on-confirmation, 14-3-reverse-points-on-return, 14-4-point-transaction-history, 14-5-manual-point-adjustment

---

## Definition of Done

- [ ] Flyway V28 migration with all schema changes
- [ ] Customer entity updated with point fields
- [ ] Order entity updated with orderPointStatus
- [ ] PointTransaction entity and enums created
- [ ] CustomerResponse includes point fields
- [ ] Frontend Customer model updated
- [ ] Unit tests passing
