---
title: "Story 3.7 — Usage duration and product batch schema"
epic: Epic 3: Product Management
story_id: 3.7
status: backlog
created: 2026-06-18
---

## User Story
As a Product Admin, I want products to include `usage_duration` and `product_batch` records with `warehouse_expiration_date` so the system can compute expiry and enforce guards.

## Acceptance Criteria
- DB: `product` table has `usage_duration` enum (ONE_DAY, ONE_MONTH, SIX_MONTHS) and `usage_duration_locked` boolean.
- New `product_batch` table exists with `product_id`, `warehouse_expiration_date`, `quantity`.
- Product create API requires at least one batch for CONTACT_LENS products.

## Technical Notes
- Flyway V32 migration to add columns and create `product_batch`.
- Backend: `ProductBatch` entity and repository; product creation validation.
- Tests: migration, service-level validation tests.

## Dependencies
- Sprint 5 inventory work.
