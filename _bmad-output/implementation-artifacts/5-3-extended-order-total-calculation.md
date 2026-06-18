---
title: "Story 5.3 — Extended order total calculation at convert"
epic: Epic 5: Order Creation
story_id: 5.3
status: backlog
created: 2026-06-18
---

## User Story
As a system, when converting a basket to an order, I must include item vouchers, order voucher discounts, and point redemptions so the stored order reflects final pricing and audit fields.

## Acceptance Criteria
- `Order` entity stores `item_subtotal`, `order_voucher_discount`, `order_voucher_application_id`, `points_redeemed`, `point_discount_amount`, `base_points_earned`, and `tier_multiplier` on convert.
- Conversion process enforces discount calculation order and is atomic.
- Tests validate totals equal sum of applied calculations.

## Technical Notes
- Flyway V30/V31 will add order columns.
- `OrderService.convertBasket()` integrates `CheckoutSummaryCalculator` and finalizes point redemption (calls `finalizeRedemption()`).
- Ensure transactional boundaries and rollback on failure.

## Dependencies
- Sprint 2 (checkout pipeline), Sprint 3 (points), Sprint 4 (tier multiplier).
