---
title: "Story 4.7 — Order-level voucher apply/remove at checkout (UI)"
epic: Epic 4: Basket System
story_id: 4.7
status: backlog
created: 2026-06-18
---

## User Story
As a shopper, I want to apply or remove an order-level voucher at checkout so that discounts that apply to the whole order can be used.

## Acceptance Criteria
- Checkout UI exposes an Order Voucher input and Apply/Remove actions.
- Applying an order voucher calls `POST /api/v1/baskets/order-voucher` and updates checkout summary.
- Removing calls `DELETE /api/v1/baskets/order-voucher` and recalculates totals.
- Appropriate error messages shown when minimum order value not met.

## Technical Notes
- Frontend: add component to checkout form; handle success/failure states and disable while request in flight.
- Backend: Story 11.8–11.10 implement voucher validation and calculation.
- Tests: e2e flows for apply/remove and boundary conditions.

## Dependencies
- Sprint 2 (checkout and voucher backend).
