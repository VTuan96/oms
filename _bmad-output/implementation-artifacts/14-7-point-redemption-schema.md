---
title: "Story 14.7 — Point redemption schema and transaction types"
epic: Epic 14: Loyalty Point System
story_id: 14.7
status: backlog
created: 2026-06-18
---

## User Story
As a system operator, I want a point redemption schema and transaction types to record redeemed points and refunds with an audit trail.

## Acceptance Criteria
- Add `PointTransactionType` values `REDEEM` and `REFUND` to existing enum and ensure `PointTransaction` entries record redemptions and refunds.
- `Order` gets `points_redeemed`, `point_discount_amount`, and `orderPointStatus` fields (RESERVED, REDEEMED).
- Transactions are idempotent and record references to order and basket operations.

## Technical Notes
- Flyway V31 migration to add columns and enum extensions.
- Backend: extend `PointTransaction` entity, repository, and service.
- Tests: transaction records and idempotency checks.

## Dependencies
- Sprint 3 (redemption flows) and Sprint 4 (earn/finalize logic).
