---
title: "Story 11.9 — Order voucher apply/remove and discount hierarchy calculation"
epic: Epic 11: Voucher System
story_id: 11.9
status: backlog
created: 2026-06-18
---

## User Story
As a promotions engine, I want order-level vouchers applied after item vouchers and before point redemption so discounts are applied in a consistent, auditable order.

## Acceptance Criteria
- `CheckoutSummaryCalculator` applies discounts in order: item vouchers → subtotal → order voucher → point redemption.
- `POST /api/v1/baskets/order-voucher` validates minimum_order_value and attaches an order-level voucher application.
- Recalculation occurs when items, item vouchers, or order voucher change.

## Technical Notes
- Backend: implement `OrderVoucherService` and integrate with checkout calculator.
- Ensure integer-only arithmetic and deterministic rounding applied consistently.
- Tests: unit tests for ordering and sample scenarios including item and order vouchers.

## Dependencies
- Stories 1.5 (settings), 11.8, and Sprint 2.
