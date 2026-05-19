# Story 14.4: Point Transaction History

Status: ready-for-dev

## Story

As a user,
I want to view a customer's point transaction history,
so that I can audit all point changes.

## Acceptance Criteria

1. **Given** a customer has point transactions, **When** I query `GET /api/v1/customers/{id}/points/transactions` with pagination, **Then** I receive a paginated list of transactions sorted by most recent first, each with `id`, `type`, `pointChange`, `balanceAfter`, `description`, `status`, `createdAt`, `orderId` (if applicable), `createdBy` (if applicable).
2. Frontend displays a "Points" tab or section on the customer detail page showing `currentPoint` and `lifetimePoint` summary at top.
3. Frontend displays a paginated transaction table below the summary showing the transaction history.
4. Transaction table columns: Date, Type (badge/pill), Amount (with +/- prefix and color), Balance After, Description, Status.

## Tasks / Subtasks

- [ ] Task 1: Create backend endpoint (AC: #1)
  - [ ] 1.1 Create `LoyaltyController` in `com.oms.loyalty` package with `@RestController @RequestMapping("/api/v1")`
  - [ ] 1.2 Add `GET /api/v1/customers/{customerId}/points/transactions` endpoint
  - [ ] 1.3 Accept `@PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC, size = 20)` as param
  - [ ] 1.4 Validate customer exists via `CustomerRepository.existsById()` — return `404` with `ApiError` if not
  - [ ] 1.5 Delegate to `LoyaltyService.getTransactionHistory(customerId, pageable)` returning `PagedResponse<PointTransactionResponse>`
- [ ] Task 2: Implement service method (AC: #1)
  - [ ] 2.1 Add `getTransactionHistory(customerId, pageable)` to `LoyaltyService`
  - [ ] 2.2 Query `PointTransactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, pageable)`
  - [ ] 2.3 Map entities to `PointTransactionResponse` DTO
  - [ ] 2.4 Wrap in `PagedResponse.of(data, page, size, total)`
- [ ] Task 3: Create DTO (AC: #1)
  - [ ] 3.1 Create `PointTransactionResponse.java` in `com.oms.loyalty.dto` — fields: `id`, `customerId`, `orderId` (nullable), `type` (String), `pointChange`, `balanceAfter`, `description` (nullable), `status` (String), `createdAt` (String ISO), `createdBy` (nullable)
  - [ ] 3.2 Use `@Builder` + `@Data` pattern (consistent with `CustomerResponse`, `CartItemResponse`)
- [ ] Task 4: Frontend — customer detail points display (AC: #2)
  - [ ] 4.1 Add `currentPoint`/`lifetimePoint` summary display to customer detail component (card/section at top)
  - [ ] 4.2 Display as labeled values: "Current Points: 1,500" / "Lifetime Points: 3,200"
- [ ] Task 5: Frontend — transaction history table (AC: #3, #4)
  - [ ] 5.1 Create `PointTransaction` interface in `loyalty/loyalty.model.ts`: `id`, `customerId`, `orderId?`, `type: PointTransactionType`, `pointChange: number`, `balanceAfter: number`, `description?`, `status: PointTransactionStatus`, `createdAt: string`, `createdBy?`
  - [ ] 5.2 Create `PointTransactionType` type: `'EARN' | 'DEDUCT' | 'ADJUST' | 'REVERSE'`
  - [ ] 5.3 Create `PointTransactionStatus` type: `'SUCCESS' | 'FAILED' | 'REVERSED'`
  - [ ] 5.4 Create `loyalty.service.ts` with `getTransactionHistory(customerId, page, size)` method calling the new endpoint
  - [ ] 5.5 Display transaction table with pagination (Angular Material table + paginator)
  - [ ] 5.6 Color-code amounts: green for positive, red for negative
  - [ ] 5.7 Show type as Material chip/badge: EARN=green, DEDUCT=orange, ADJUST=blue, REVERSE=red

## Dev Notes

### Endpoint Design

```
GET /api/v1/customers/{customerId}/points/transactions?page=0&size=20
```

Response format:
```json
{
  "data": [
    {
      "id": "uuid",
      "customerId": "uuid",
      "orderId": "uuid",
      "type": "EARN",
      "pointChange": 1500,
      "balanceAfter": 2500,
      "description": "Order #abc confirmed",
      "status": "SUCCESS",
      "createdAt": "2026-05-19T10:30:00",
      "createdBy": null
    }
  ],
  "page": 0,
  "size": 20,
  "total": 5
}
```

### Controller Convention

Follow `CustomerController` pattern exactly:
- `@RestController` + `@RequestMapping`
- Constructor injection (no `@Autowired` on fields)
- `ResponseEntity<ApiResponse<T>>` for single, `ResponseEntity<PagedResponse<T>>` for lists
- `@PageableDefault` for pagination params
- Call `customerRepository.existsById()` for referential check before delegating

### Frontend — Loyalty Module Structure

```
frontend/angular/src/app/features/
├── loyalty/
│   ├── loyalty.service.ts
│   ├── loyalty.model.ts
│   └── transaction-history/
│       ├── transaction-history.component.ts
│       └── transaction-history.component.html
```

The transaction history component should be embedded in `customer-detail` component as a section below the customer info card.

### Architecture Compliance

- No `@ManyToOne`/`@OneToMany` — all FK fields are plain `String`
- No FK constraints in DB — application-layer integrity
- `PagedResponse<T>` for all paginated endpoints
- `ApiResponse<T>` for single-resource endpoints
- ISO 8601 timestamps in responses
- Integer arithmetic only

### Files Being Created

| File | Location |
|------|----------|
| `LoyaltyController.java` | `backend/.../loyalty/` |
| `PointTransactionResponse.java` | `backend/.../loyalty/dto/` |
| `loyalty.service.ts` | `frontend/.../features/loyalty/` |
| `loyalty.model.ts` | `frontend/.../features/loyalty/` |
| `transaction-history.component.ts` | `frontend/.../features/loyalty/transaction-history/` |
| `transaction-history.component.html` | `frontend/.../features/loyalty/transaction-history/` |

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../loyalty/LoyaltyService.java` | ADD `getTransactionHistory()` |
| `frontend/.../customers/customer-detail/` | ADD points summary + embed transaction history component |

### References

- [Source: _bmad-output/planning-artifacts/epics.md#FR60]
- [Source: backend/.../customer/CustomerController.java] — controller pattern template
- [Source: backend/.../order/OrderService.java#getStatusHistory()] — similar paginated history endpoint pattern
- [Source: frontend/.../features/customers/customer.service.ts] — service pattern template

## Dev Agent Record

### Agent Model Used

{{agent_model_name_version}}

### Debug Log References

### Completion Notes List

### File List
