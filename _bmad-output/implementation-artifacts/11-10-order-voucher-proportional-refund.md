---
title: "Story 11.10 — Order-level voucher reversal and proportional refund"
epic: Epic 11: Voucher System
story_id: 11.10
status: backlog
created: 2026-06-18
---

## User Story
As a finance operator, I want order-level voucher discounts to be proportionally refunded on partial returns so accounting remains correct.

## Acceptance Criteria
- On full order cancellation, order-level voucher is reversed and voucher status reset to `ACTIVE` where appropriate.
- On partial returns, order-level voucher discount refunded proportionally to returned items' share of taxable subtotal.
- VoucherApplication and Order records updated accordingly; stock and voucher states repaired as needed.

## Technical Notes
- Backend: implement `VoucherService.reverseApplicationsForOrder()` extension to handle order-level applications and proportional refunds.
- Ensure idempotency for repeated reversal attempts.
- Tests: unit and integration tests for full and partial return scenarios.

## Dependencies
- Stories 5.3 (order totals storage) and 11.9.
