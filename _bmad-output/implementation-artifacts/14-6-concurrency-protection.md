# Story 14.6: Concurrency Protection for Point Updates

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a system,  
I want pessimistic locking on customer rows during point mutations,  
So that concurrent operations don't corrupt point balances.

---

## Acceptance Criteria

### AC1: Pessimistic Locking on Point Mutations
**Given** multiple concurrent point operations target the same customer  
**When** operations execute simultaneously  
**Then** only one writer at a time modifies the customer row  
**And** point balances remain consistent (no race conditions)

### AC2: SELECT FOR UPDATE
**Given** a point mutation occurs (earn, reverse, adjust)  
**When** the customer is loaded  
**Then** the query uses `SELECT ... FOR UPDATE` (pessimistic write lock)

### AC3: Retry on Lock Contention
**Given** a point operation fails due to lock contention (`CannotAcquireLockException`)  
**When** the retry logic triggers  
**Then** the operation retries up to 3 times with 50ms backoff delay

### AC4: @Retryable on All Mutating Methods
**Given** `LoyaltyService` has point-mutating methods  
**When** any of `earnPoints()`, `reversePoints()`, or `adjustPoints()` is called  
**Then** each is annotated with `@Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = @Backoff(delay = 50))`

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- `CustomerRepository.findByIdForUpdate()`:
  ```java
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT c FROM Customer c WHERE c.id = :id")
  Optional<Customer> findByIdForUpdate(@Param("id") String id);
  ```
- All `LoyaltyService` mutating methods use `findByIdForUpdate()` instead of `findById()`
- `@Retryable` on `earnPoints()`, `reversePoints()`, `adjustPoints()`
- `@EnableRetry` on application class (verify or add)

**Locking Strategy:**
- `PESSIMISTIC_WRITE` = `SELECT ... FOR UPDATE` in MySQL
- Lock held for duration of transaction
- Prevents concurrent modification of the same customer row
- `CannotAcquireLockException` thrown if lock wait timeout exceeded

**Key Files:**
- `CustomerRepository.java` — add `findByIdForUpdate()` with `@Lock(PESSIMISTIC_WRITE)`
- `LoyaltyService.java` — change all `findById()` → `findByIdForUpdate()`, add `@Retryable` annotations
- `OmsApplication.java` — verify/add `@EnableRetry`
- `pom.xml` — verify `spring-retry` dependency exists

---

## Dependencies

### Preceded By
- 14-2-earn-points-on-confirmation, 14-3-reverse-points-on-return

### Followed By
- 14-5-manual-point-adjustment

---

## Definition of Done

- [ ] `CustomerRepository.findByIdForUpdate()` with PESSIMISTIC_WRITE
- [ ] All LoyaltyService mutating methods use pessimistic lock
- [ ] @Retryable on earnPoints, reversePoints, adjustPoints
- [ ] @EnableRetry on application class
- [ ] spring-retry dependency in pom.xml
- [ ] Unit tests passing
