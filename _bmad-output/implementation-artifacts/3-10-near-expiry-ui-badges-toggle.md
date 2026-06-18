---
title: "Story 3.10 — Near-expiry toggle and product list badges"
epic: Epic 3: Product Management
story_id: 3.10
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want a near-expiry toggle and visual badges on the product list so I can quickly identify products needing attention.

## Acceptance Criteria
- Product list has a `Near-expiry` toggle; when enabled it applies `?nearExpiry=true`.
- Products render badges: amber (NEAR_AMBER), red (NEAR_RED), grey (EXPIRED).
- Badges include tooltip text explaining the status and days to expiry.

## Technical Notes
- Frontend: product list component updates to include toggle and badges; use translations keys (Story 12.4).
- Backend: relies on `expiryStatus` from Story 3.9.
- Tests: visual check and accessibility for badges.

## Dependencies
- Stories 3.9 and 12.4.
