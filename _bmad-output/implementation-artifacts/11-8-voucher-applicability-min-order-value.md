---
title: "Story 11.8 — Voucher applicability enum and minimum_order_value"
epic: Epic 11: Voucher System
story_id: 11.8
status: backlog
created: 2026-06-18
---

## User Story
As a promotions manager, I want vouchers to support `applicability` (ITEM or ORDER) and an optional `minimum_order_value` so order-level promotions can be enforced.

## Acceptance Criteria
- `voucher` entity has `applicability` enum and nullable `minimum_order_value` column.
- Admin create/update voucher APIs accept and persist these fields.
- Default applicability is `ITEM` when not specified.

## Technical Notes
- Flyway V30 migration to add columns.
- Backend: update `Voucher` entity, repository, service, and controller DTOs.
- Tests: API tests for both ITEM and ORDER applicability and min order value enforcement.

## Dependencies
- Sprint 2 (checkout pipeline) and Story 11.9/11.10.
