# Story 14.5: Manual Point Adjustment

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As an administrator,  
I want to manually adjust a customer's points,  
So that I can correct errors or grant bonus points.

---

## Acceptance Criteria

### AC1: Positive Adjustment
**Given** an admin submits a positive amount with description  
**When** `POST /api/v1/customers/{id}/points/adjust` is called  
**Then** `currentPoint` increases by the amount  
**And** `lifetimePoint` increases by the amount  
**And** a `PointTransaction` (type=ADJUST, status=SUCCESS) is recorded with the description

### AC2: Negative Adjustment
**Given** an admin submits a negative amount with description  
**When** the adjustment is processed  
**Then** `currentPoint` decreases by the absolute amount  
**And** `lifetimePoint` remains unchanged  
**And** a `PointTransaction` (type=DEDUCT, status=SUCCESS) is recorded

### AC3: Insufficient Points Prevention
**Given** a customer has currentPoint=100  
**When** an admin tries to deduct 200 points  
**Then** the adjustment is rejected with 400 Bad Request "Insufficient points"

### AC4: Admin-Only Endpoint
**Given** a non-admin user tries to call the adjust endpoint  
**When** the request is processed  
**Then** it is rejected with 403 Forbidden

### AC5: Audit Trail
**Given** any adjustment is made  
**When** the PointTransaction is saved  
**Then** `createdBy` is set to the authenticated admin's email

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/customers/{customerId}/points/adjust`
- Request: `{ "amount": int, "description": "string" }` — amount must be non-zero, description required
- Response: `ApiResponse<PointTransactionResponse>`

**Implementation:**
- `@PreAuthorize("hasRole('ADMIN')")` on endpoint
- `LoyaltyService.adjustPoints(customerId, request, adminEmail)` — `@Transactional`:
  1. Validate amount != 0
  2. Load customer via `findByIdForUpdate()` (pessimistic lock)
  3. If amount < 0 and `currentPoint + amount < 0` → throw "Insufficient points"
  4. `currentPoint += amount`
  5. If amount > 0: `lifetimePoint += amount`
  6. Save customer
  7. Create PointTransaction: type=ADJUST (positive) or DEDUCT (negative), createdBy=adminEmail
  8. Save and return

**Key Files:**
- `LoyaltyController` — POST adjust endpoint with `@PreAuthorize`
- `LoyaltyService` — `adjustPoints()` method
- `AdjustPointsRequest` DTO — amount, description (with `@NotNull`, `@NotBlank`)

### Frontend (Angular)

**Components:**
- "Adjust Points" button on customer detail (visible to ADMIN users only)
- Adjustment dialog: amount input (number), description textarea, Submit/Cancel
- Error toast on insufficient points
- Refresh points display and transaction history on success

---

## Dependencies

### Preceded By
- 14-1-customer-point-fields-db, 14-4-point-transaction-history, 14-6-concurrency-protection

### Followed By
- None

---

## Definition of Done

- [ ] `POST /api/v1/customers/{id}/points/adjust` endpoint
- [ ] Admin-only access via `@PreAuthorize`
- [ ] Positive: ADJUST type, increases currentPoint + lifetimePoint
- [ ] Negative: DEDUCT type, decreases currentPoint only
- [ ] Insufficient points validation (400 error)
- [ ] createdBy set to admin email
- [ ] Frontend adjustment dialog with role check
- [ ] Unit tests passing
