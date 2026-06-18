---
title: "Story 6.7 — Order detail: order-level discount and redeemed points display"
epic: Epic 6: Order Management
story_id: 6.7
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want order details to display order-level discounts and redeemed points so I can understand final pricing and applied benefits.

## Acceptance Criteria
- Order detail API returns `order_voucher_discount`, `points_redeemed`, and `point_discount_amount` fields.
- Frontend order detail displays these values and breakdown rows in order summary.
- Values match order conversion records.

## Technical Notes
- Backend: ensure `OrderController` and DTOs include new fields (Story 5.3 adds storage).
- Frontend: update order detail component to show discount rows.
- Tests: API and UI verification.

## Dependencies
- Story 5.3 (order storage of discount fields).
