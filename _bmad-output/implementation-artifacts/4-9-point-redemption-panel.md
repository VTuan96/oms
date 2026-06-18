---
title: "Story 4.9 — Point redemption panel at checkout"
epic: Epic 4: Basket System
story_id: 4.9
status: backlog
created: 2026-06-18
---

## User Story
As a shopper, I want to view and redeem my available loyalty points at checkout so I can reduce the final price.

## Acceptance Criteria
- Checkout shows customer's available `currentPoint` and an input to redeem points.
- Redeeming points calls `POST /api/v1/baskets/points/redeem` → updates checkout summary and reserves points.
- Clearing redemption calls `DELETE /api/v1/baskets/points/redeem` and releases reserved points.
- Validation against min/max caps and exchange rate from settings.

## Technical Notes
- Frontend: redemption UI + confirmation flow; show estimated discount before finalizing.
- Backend: Story 14.8/14.9 implement reserve/finalize/refund flows.
- Tests: flow tests for reserve and release behavior.

## Dependencies
- Sprint 3 (point redemption backend) and Sprint 1 (settings for exchange rates).
