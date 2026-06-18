---
title: "Story 3.9 — Near-expiry API filter and expiry status computation"
epic: Epic 3: Product Management
story_id: 3.9
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want an API-level `nearExpiry` filter and an `expiryStatus` field so the UI can highlight products approaching expiry.

## Acceptance Criteria
- `GET /api/v1/products` supports `?nearExpiry=true` and returns only products with expiryStatus != OK when requested.
- Each product response includes `expiryStatus` with values: `OK`, `NEAR_AMBER`, `NEAR_RED`, `EXPIRED`.
- Warning windows are configurable via settings.

## Technical Notes
- Backend: add `ProductSpecification` filter for near-expiry computed from earliest non-expired `product_batch` and `usage_duration` thresholds.
- Use settings for amber/red thresholds (Story 1.5 provides settings storage).
- Tests: unit tests for expiry computation edge cases.

## Dependencies
- Story 3.7 (product_batch) and Sprint 1 (settings).
