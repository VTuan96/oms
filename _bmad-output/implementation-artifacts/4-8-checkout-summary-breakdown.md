---
title: "Story 4.8 — Checkout summary breakdown (discount hierarchy)"
epic: Epic 4: Basket System
story_id: 4.8
status: backlog
created: 2026-06-18
---

## User Story
As a shopper, I want the checkout summary to show item subtotal, item voucher discounts, order voucher discount, point redemption, and final total so I understand pricing.

## Acceptance Criteria
- `GET /api/v1/baskets/checkout-summary` returns structured breakdown in defined order: item subtotal → item vouchers → subtotal after items → order voucher → point redemption → final total.
- Frontend displays the breakdown clearly with currency formatting and labels.
- Calculations match backend results for sample baskets and vouchers.

## Technical Notes
- Backend: `CheckoutSummaryCalculator` enforces discount ordering and returns detailed breakdown.
- Frontend: checkout summary component consumes API and renders rows with translations (Story 12.4).
- Tests: arithmetic unit tests verifying ordering and rounding (integer-only prices).

## Dependencies
- Sprint 2 (checkout pipeline), Sprint 3 (points integration).
