---
title: "Story 14.9 — Basket point redemption API"
epic: Epic 14: Loyalty Point System
story_id: 14.9
status: backlog
created: 2026-06-18
---

## User Story
As a shopper, I want to reserve points at checkout via API so the system holds points until order confirmation.

## Acceptance Criteria
- `POST /api/v1/baskets/points/redeem` reserves requested points and returns estimated discount.
- `DELETE /api/v1/baskets/points/redeem` clears reserved points and returns updated checkout summary.
- Endpoint validates min/max caps and returns meaningful errors.

## Technical Notes
- Backend: controller endpoints call `LoyaltyService.reservePoints()` and `LoyaltyService.clearReservation()`.
- Store reservation in `basket_checkout_state` table.
- Tests: API contract tests and error path coverage.

## Dependencies
- Stories 1.5 (settings) and 14.8 (service methods).
