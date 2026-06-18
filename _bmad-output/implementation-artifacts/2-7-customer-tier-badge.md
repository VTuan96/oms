---
title: "Story 2.7 — Customer profile tier badge and progress"
epic: Epic 2: Customer Management
story_id: 2.7
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want to see a customer's loyalty tier badge and progress toward the next tier on the customer profile so I can understand their status and offer appropriate service.

## Acceptance Criteria
- Customer profile displays `peak_tier`, current tier multiplier, and progress text (e.g., "180,000 of 500,000 to GOLD").
- `GET /api/v1/customers/{id}/tier` returns current tier, multiplier, lifetime points, and points-to-next-tier.
- Tier display updates after point-earning events.

## Technical Notes
- Backend: expose tier info via controller (Story 14.11 implements computation logic).
- Frontend: update customer detail component to render tier badge and progress bar.
- Tests: UI snapshot test and API unit tests.

## Dependencies
- Sprint 4 (Tier computation service) for accurate values; UI can show placeholder until available.
