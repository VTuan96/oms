# Story 14.5: Manual Point Adjustment

Status: ready-for-dev

## Story

As an administrator,
I want to manually adjust a customer's points,
so that I can correct errors or grant bonus points.

## Acceptance Criteria

1. **Given** an administrator submits a positive amount with a description, **When** `POST /api/v1/customers/{id}/points/adjust` is called, **Then** `currentPoint` increases, `lifetimePoint` increases, and a `PointTransaction` (type=ADJUST, status=SUCCESS) is recorded with the description.
2. **Given** an administrator submits a negative amount, **When** the adjustment endpoint is called, **Then** `currentPoint` decreases, `lifetimePoint` remains unchanged, and a `PointTransaction` (type=DEDUCT, status=SUCCESS) is recorded.
3. **Given** the negative adjustment would cause `currentPoint` to go below 0, **When** the adjustment is submitted, **Then** the adjustment is rejected with a `400 Bad Request` error "Insufficient points".
4. The endpoint requires ADMIN role (`@PreAuthorize("hasRole('ADMIN')")`).
5. The `createdBy` field on the `PointTransaction` is set to the authenticated user's email.
6. A backend request DTO `AdjustPointsRequest` with fields: `amount` (int, non-zero) and `description` (String, required/not-blank) is used.
7. The adjustment method in `LoyaltyService` uses `@Transactional`.

## Tasks / Subtasks

- [ ] Task 1: Create request DTO (AC: #6)
  - [ ] 1.1 Create `AdjustPointsRequest.java` in `com.oms.loyalty.dto` with `@Data`, `@Builder`
  - [ ] 1.2 Fields: `@NotNull int amount` (non-zero validated in service), `@NotBlank String description`
  - [ ] 1.3 No-args + all-args constructor via Lombok
- [ ] Task 2: Add endpoint to LoyaltyController (AC: #1, #2, #4)
  - [ ] 2.1 Add `POST /api/v1/customers/{customerId}/points/adjust`
  - [ ] 2.2 Annotate with `@PreAuthorize("hasRole('ADMIN')")`
  - [ ] 2.3 Accept `@Valid @RequestBody AdjustPointsRequest`
  - [ ] 2.4 Return `ResponseEntity<ApiResponse<PointTransactionResponse>>`
  - [ ] 2.5 Call `LoyaltyService.adjustPoints(customerId, request, authUserEmail)`
- [ ] Task 3: Implement LoyaltyService.adjustPoints (AC: #1, #2, #3, #5, #7)
  - [ ] 3.1 Validate `amount != 0` → throw `IllegalArgumentException`
  - [ ] 3.2 Load customer via `CustomerRepository.findByIdForUpdate()` (uses pessimistic lock — see story 14.6)
  - [ ] 3.3 If amount < 0 and `customer.getCurrentPoint() + amount < 0` → throw `IllegalStateException("Insufficient points")`
  - [ ] 3.4 Update `currentPoint += amount`
  - [ ] 3.5 If amount > 0: update `lifetimePoint += amount`
  - [ ] 3.6 Save customer
  - [ ] 3.7 Create `PointTransaction`:
    - `type` = amount > 0 ? `ADJUST` : `DEDUCT`
    - `pointChange = amount`
    - `balanceAfter = customer.currentPoint (after update)`
    - `description = request.description`
    - `status = SUCCESS`
    - `createdBy = authUserEmail`
  - [ ] 3.8 Save PointTransaction and return `PointTransactionResponse`
- [ ] Task 4: Get authenticated user (AC: #5)
  - [ ] 4.1 In LoyaltyController, extract username from `SecurityContextHolder.getContext().getAuthentication().getName()`
  - [ ] 4.2 Pass to `LoyaltyService.adjustPoints()` as `authUserEmail` parameter
  - [ ] 4.3 Store in `PointTransaction.createdBy`
- [ ] Task 5: Frontend — admin adjustment form (AC: #1, #2, #3)
  - [ ] 5.1 Add an "Adjust Points" button visible on customer detail page for ADMIN users
  - [ ] 5.2 Create adjustment dialog/modal with: amount input (number), description textarea, Submit/Cancel buttons
  - [ ] 5.3 Call `POST /api/v1/customers/{customerId}/points/adjust` from `loyalty.service.ts`
  - [ ] 5.4 Show error toast on negative balance rejection
  - [ ] 5.5 Refresh points display and transaction history on success
  - [ ] 5.6 Guard: only show adjustment button if current user has ADMIN role (inject `AuthService` and check role)

## Dev Notes

### Endpoint Design

```
POST /api/v1/customers/{customerId}/points/adjust
Authorization: Bearer <admin-token>
Content-Type: application/json

{
  "amount": 500,
  "description": "Bonus for promotion"
}
```

Response (200):
```json
{
  "data": {
    "id": "uuid",
    "customerId": "uuid",
    "orderId": null,
    "type": "ADJUST",
    "pointChange": 500,
    "balanceAfter": 1500,
    "description": "Bonus for promotion",
    "status": "SUCCESS",
    "createdAt": "2026-05-19T10:30:00",
    "createdBy": "admin@example.com"
  }
}
```

### Positive vs Negative Adjustment Logic

- **amount > 0**: ADJUST type, increases both `currentPoint` AND `lifetimePoint`
- **amount < 0**: DEDUCT type, decreases ONLY `currentPoint` (lifetimePoint unchanged per FR57)
- **amount = 0**: Rejected — `IllegalArgumentException`

### Admin Role Check

- Class-level `@PreAuthorize` on the endpoint (or method-level if controller has mixed roles)
- Frontend: use `AuthService` to check user role before showing the adjustment button
- The `User.role` field holds `"USER"` or `"ADMIN"`

### Architecture Compliance

- `@Valid` on request body — Bean Validation
- `@PreAuthorize("hasRole('ADMIN')")` for admin-only endpoint
- Constructor injection in controller (no `@Autowired`)
- `ResponseEntity<ApiResponse<T>>` response format
- `PointTransaction.createdBy` stores authenticated user email

### Files Being Created

| File | Location |
|------|----------|
| `AdjustPointsRequest.java` | `backend/.../loyalty/dto/` |
| `adjust-points-dialog/` component | `frontend/.../loyalty/` |

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../loyalty/LoyaltyController.java` | ADD `POST /{customerId}/points/adjust` |
| `backend/.../loyalty/LoyaltyService.java` | ADD `adjustPoints()` method |
| `backend/.../loyalty/PointTransactionRepository.java` | May not need new queries — just `save()` |
| `frontend/.../loyalty/loyalty.service.ts` | ADD `adjustPoints()` method |
| `frontend/.../customers/customer-detail/` | ADD adjustment button + dialog trigger |

### References

- [Source: _bmad-output/planning-artifacts/epics.md#FR59]
- [Source: backend/.../user/UserController.java] — `@PreAuthorize("hasRole('ADMIN')")` pattern
- [Source: backend/.../customer/CustomerController.java] — controller pattern
- [Source: Story 14.6] — `findByIdForUpdate()` pessimistic lock method (needed for safe adjustment)

## Dev Agent Record

### Agent Model Used

{{agent_model_name_version}}

### Debug Log References

### Completion Notes List

### File List
