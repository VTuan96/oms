---
title: "Story 14.12 — Peak tier cache (never-downgrade) and tier multiplier on earn"
epic: Epic 14: Loyalty Point System
story_id: 14.12
status: backlog
created: 2026-06-18
---

## User Story
As a system, I must maintain a customer's `peak_tier` that never downgrades and apply tier multipliers when computing earned points so loyalty behavior is preserved.

## Acceptance Criteria
- `customer.peak_tier` defaults to BRONZE and is updated only when a new computed tier is higher than current `peak_tier`.
- `LoyaltyService.earnPoints()` applies tier multiplier from settings to base points and increments `lifetimePoint` and `currentPoint` appropriately.
- `peak_tier` change creates audit log entry.

## Technical Notes
- Backend: update customer entity and `LoyaltyService` to apply multiplier and update `peak_tier` safely under pessimistic lock.
- Tests: verify never-downgrade behavior and multiplier application.

## Dependencies
- Stories 14.11 (tier computation) and 1.5 (settings for multipliers).
