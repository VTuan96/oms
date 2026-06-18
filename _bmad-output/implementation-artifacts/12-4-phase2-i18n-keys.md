---
title: "Story 12.4 — Phase 2 i18n translation keys (EN + VI)"
epic: Epic 12: Multi-Language Support
story_id: 12.4
status: backlog
created: 2026-06-18
---

## User Story
As a product owner, I want all Phase 2 UI strings added to EN and VI translation files so the UI is localized.

## Acceptance Criteria
- All new UI elements from Phase 2 (settings console, checkout summary rows, vouchers, redemption panel, reminders, product badges) have EN and VI keys added.
- Translation files added/updated under `src/assets/i18n/en.json` and `vi.json` and loaded by the app.

## Technical Notes
- Frontend: ensure `TranslateService` keys exist and fall back gracefully if missing.
- Work with product/PM for final copy; provide placeholders if copy pending.
- Tests: smoke test to load translation files and render sample components.

## Dependencies
- All UI stories in Sprints 1–6.
