---
title: "Story 6.8 — Replacement reminder schema and daily generation job"
epic: Epic 6: Order Management
story_id: 6.8
status: backlog
created: 2026-06-18
---

## User Story
As an operations manager, I want daily replacement reminders generated for contact lens orders so CSR can proactively contact customers.

## Acceptance Criteria
- New `replacement_reminder` table with fields: `id`, `customer_id`, `product_id`, `order_id`, `status`, `created_at`, `scheduled_at`, `attempts`.
- Daily scheduled job creates reminders for eligible customers (exclude ONE_DAY lenses) based on `usage_duration` and last order date.
- Job is idempotent: duplicate reminders not created for same customer+product when `PENDING` exists.

## Technical Notes
- Flyway V33 migration to create table.
- `ReplacementReminderService` with scheduled method and database locking to avoid duplicates.
- Tests: scheduled job unit tests and integration test for idempotency.

## Dependencies
- Story 3.7 (usage_duration and product_batch) and Story 1.5 (settings for scheduling window).
