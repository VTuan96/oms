---
title: "Story 6.9 — Reminder supersede on reorder"
epic: Epic 6: Order Management
story_id: 6.9
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want pending replacement reminders to be superseded when the customer reorders the same product so we avoid contacting customers who already reordered.

## Acceptance Criteria
- When an order for the same `customer_id` and `product_id` is confirmed, any `PENDING` reminders are marked `CONVERTED` or removed.
- Supersede happens atomically within order confirmation flow.

## Technical Notes
- `OrderService.updateStatus(CONFIRMED)` triggers `ReplacementReminderService.supersedeReminders(customerId, productId)`.
- Ensure transactional integrity and idempotency.
- Tests: integration test for order confirm → reminder supersede.

## Dependencies
- Story 6.8 and order confirmation hooks implemented in existing code.
