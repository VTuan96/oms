---
title: "Story 14.8 — Reserve/finalize/refund service methods"
epic: Epic 14: Loyalty Point System
story_id: 14.8
status: backlog
created: 2026-06-18
---

## User Story
As a shopper, when I redeem points at checkout the system should reserve points, finalize them on order confirmation, and refund them on cancellation/return.

## Acceptance Criteria
- `LoyaltyService.reservePoints(userId, points)` stores a `PointTransaction` with status `PENDING` and marks `orderPointStatus=RESERVED` in basket_checkout_state.
- `finalizeRedemption()` marks transactions `REDEEMED` and applies discount at order convert time.
- `refundRedemption()` reverses reserved or redeemed transactions proportionally on returns.

## Technical Notes
- Backend: implement service methods with pessimistic locking on customer row (SELECT FOR UPDATE) per PRD (FR61).
- Ensure retries on `CannotAcquireLockException` (3 retries, 50ms backoff).
- Tests: concurrency tests for reserve/finalize under contention.

## Dependencies
- Sprint 1 (settings), Sprint 3 (redemption endpoints), Sprint 5 (order convert flows).
