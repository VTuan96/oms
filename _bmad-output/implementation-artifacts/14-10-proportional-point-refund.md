---
title: "Story 14.10 — Proportional point refund on partial return"
epic: Epic 14: Loyalty Point System
story_id: 14.10
status: backlog
created: 2026-06-18
---

## User Story
As a finance operator, I want points to be refunded proportionally for partial order returns so customers receive correct point adjustments.

## Acceptance Criteria
- On partial return, refund points proportional to returned item value relative to order subtotal.
- Create `PointTransaction` entries of type `REFUND` and adjust `currentPoint` accordingly (never reduce `lifetimePoint`).
- Idempotent: repeated processing of same return should not duplicate refunds.

## Technical Notes
- Backend: implement proportional calculation in `LoyaltyService.refundRedemption()` and create refund transactions.
- Update order return flow to call refund logic with idempotency safeguards.
- Tests: scenarios for partial/full returns and idempotency.

## Dependencies
- Stories 5.3 (order totals), 14.8 (service methods).
