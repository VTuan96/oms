# Story 14.6: Concurrency Protection for Point Updates

Status: ready-for-dev

## Story

As a system,
I want pessimistic locking on customer point updates,
so that concurrent operations don't corrupt balances.

## Acceptance Criteria

1. **Given** multiple concurrent point operations on the same customer, **When** operations execute simultaneously, **Then** point balances remain consistent with no race conditions — only one writer at a time.
2. `CustomerRepository.findByIdForUpdate()` uses `@Lock(LockModeType.PESSIMISTIC_WRITE)` with native query `SELECT ... FOR UPDATE`.
3. All `LoyaltyService` point-mutating methods (`earnPoints`, `reversePoints`, `adjustPoints`) use `findByIdForUpdate()` instead of plain `findById()`.
4. Contended lock failures are handled with `@Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))`.
5. The `@Retryable` annotation is placed on `earnPoints()`, `reversePoints()`, and `adjustPoints()` in `LoyaltyService`.
6. `@EnableRetry` is confirmed active in the application configuration.

## Tasks / Subtasks

- [ ] Task 1: Add `findByIdForUpdate()` to CustomerRepository (AC: #2)
  - [ ] 1.1 Add method using `@Lock(LockModeType.PESSIMISTIC_WRITE)` + `@Query("SELECT c FROM Customer c WHERE c.id = :id")`
  - [ ] 1.2 Method signature: `Optional<Customer> findByIdForUpdate(@Param("id") String id)`
  - [ ] 1.3 Follow exact `ProductVariantRepository.findByIdForUpdate()` pattern
- [ ] Task 2: Update LoyaltyService to use locked reads (AC: #3)
  - [ ] 2.1 Change `earnPoints()`: replace `customerRepository.findById()` with `customerRepository.findByIdForUpdate()`
  - [ ] 2.2 Change `reversePoints()`: same replacement
  - [ ] 2.3 Change `adjustPoints()`: same replacement
- [ ] Task 3: Add @Retryable annotations (AC: #4, #5)
  - [ ] 3.1 Add `@Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))` to `earnPoints()`
  - [ ] 3.2 Same annotation on `reversePoints()`
  - [ ] 3.3 Same annotation on `adjustPoints()`
  - [ ] 3.4 Ensure `@Transactional` is also present on each method (it should already be)
  - [ ] 3.5 Import `org.springframework.dao.CannotAcquireLockException`, `org.springframework.retry.annotation.Backoff`, `org.springframework.retry.annotation.Retryable`
- [ ] Task 4: Verify @EnableRetry (AC: #6)
  - [ ] 4.1 Check `OmsApplication.java` for `@EnableRetry` annotation
  - [ ] 4.2 If missing, add `@EnableRetry` to `OmsApplication.java`
  - [ ] 4.3 Confirm `spring-retry` dependency is in `pom.xml` (should already be present — used by `OrderService.decrementVariantQuantity()`)

## Dev Notes

### Why Pessimistic Locking

Pessimistic locking (`SELECT FOR UPDATE`) is the correct approach here because:
1. Point mutations are relatively infrequent (order confirmation and return events)
2. The critical section is short (read customer, compute new balance, write customer + transaction)
3. We need strong consistency guarantees for financial-like data (points = monetary equivalent)
4. This avoids the complexity of optimistic locking retry loops at the application level

### Existing Pattern Reference

`ProductVariantRepository.findByIdForUpdate()` is the exact pattern to replicate:

```java
// In ProductVariantRepository.java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT v FROM ProductVariant v WHERE v.id = :id")
Optional<ProductVariant> findByIdForUpdate(@Param("id") String id);
```

And the retry pattern in `OrderService.decrementVariantQuantity()`:

```java
@Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))
@Transactional
public void decrementVariantQuantity(String variantId, int requestedQty) {
    ProductVariant variant = variantRepository.findByIdForUpdate(variantId)
        .orElseThrow(() -> new EntityNotFoundException("Variant not found: " + variantId));
    // ... mutation logic
}
```

### Locking Details

- `PESSIMISTIC_WRITE` translates to `SELECT ... FOR UPDATE` in MySQL
- The lock is held for the duration of the transaction
- If another transaction tries to `SELECT FOR UPDATE` on the same row, it blocks until the first transaction commits/rolls back
- `CannotAcquireLockException` is thrown if the lock wait timeout is exceeded (MySQL default: 50 seconds, but can be overridden)
- With `@Retryable(maxAttempts = 3, backoff = @Backoff(delay = 50))`, Spring retries 3 times with 50ms delay between attempts

### Transaction Ordering — Critical for Deadlock Prevention

All point operations follow the same access order to prevent deadlocks:
1. Lock customer row (via `findByIdForUpdate`)
2. Read/modify/write PointTransaction

No circular lock acquisition patterns exist because:
- `earnPoints()` locks customer, then writes PointTransaction
- `reversePoints()` locks customer, then reads/writes PointTransaction(s)
- `adjustPoints()` locks customer, then writes PointTransaction
- No operation ever locks two different customers simultaneously

### Files Being Modified

| File | Change |
|------|--------|
| `backend/.../customer/CustomerRepository.java` | ADD `findByIdForUpdate()` with `@Lock(PESSIMISTIC_WRITE)` |
| `backend/.../loyalty/LoyaltyService.java` | CHANGE `findById()` → `findByIdForUpdate()` in all mutating methods; ADD `@Retryable` annotations |
| `backend/.../OmsApplication.java` | VERIFY/ADD `@EnableRetry` if missing |

### References

- [Source: _bmad-output/planning-artifacts/epics.md#FR61]
- [Source: _bmad-output/planning-artifacts/architecture.md#Loyalty Point System] — specifies `@Retryable` and `findByIdForUpdate()`
- [Source: backend/.../product/ProductVariantRepository.java#findByIdForUpdate()] — exact pattern to replicate
- [Source: backend/.../order/OrderService.java#decrementVariantQuantity()] — retry + pessimistic lock usage pattern

## Dev Agent Record

### Agent Model Used

{{agent_model_name_version}}

### Debug Log References

### Completion Notes List

### File List
