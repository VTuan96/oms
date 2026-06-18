---
title: "Story 14.11 — Tier computation service with settings-driven thresholds"
epic: Epic 14: Loyalty Point System
story_id: 14.11
status: backlog
created: 2026-06-18
---

## User Story
As a product owner, I want a `TierService` to compute customer tiers based on `lifetimePoint` using settings-driven thresholds so tiers can be updated without code changes.

## Acceptance Criteria
- `TierService.computeTier(lifetimePoint)` returns `BRONZE|SILVER|GOLD|PLATINUM` using thresholds loaded from settings.
- `GET /api/v1/customers/{id}/tier` returns tier info and progress to next tier.
- Changing thresholds in settings immediately affects future computations (not historical `peak_tier`).

## Technical Notes
- Backend: `TierService` reads thresholds from `SettingsService` cache and provides API.
- Tests: unit tests for boundary conditions and settings changes.

## Dependencies
- Story 1.5 (settings) and Story 14.12 (peak tier logic).
