---
title: "Story 10.7 — Lock usage_duration after first confirmed order"
epic: Epic 10: Product Type Classification & Variants
story_id: 10.7
status: backlog
created: 2026-06-18
---

## User Story
As a product admin, I want `usage_duration` to become immutable after the product appears in a confirmed order to preserve historical correctness.

## Acceptance Criteria
- Once an order containing a product is `CONFIRMED`, the product's `usage_duration_locked` is set to true and attempts to change `usage_duration` are rejected.
- Admin UI disallows changing `usage_duration` when locked and shows tooltip explaining reason.

## Technical Notes
- Backend: `OrderService.updateStatus(CONFIRMED)` triggers `ProductService.lockUsageDuration(productId)` for products in the order.
- Database: `usage_duration_locked` boolean column (Story 3.7 migration).
- Tests: integration test showing lock after order confirm and rejection on update.

## Dependencies
- Stories 3.7 and 5.3 (order confirmation hooks).
