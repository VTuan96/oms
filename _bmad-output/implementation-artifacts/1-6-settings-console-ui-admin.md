---
title: "Story 1.6 — Settings console UI (ADMIN only)"
epic: Epic 1: User Authentication
story_id: 1.6
status: backlog
created: 2026-06-18
---

## User Story
As an ADMIN, I want a settings console UI at `/settings` to view and edit system settings grouped by category so I can tune Phase 2 behavior without deploying code.

## Acceptance Criteria
- `/settings` route accessible only to `ADMIN` users; non-admins do not see the nav link.
- Settings are shown grouped by category with editable fields, validation messages, and Save/Cancel.
- Changes persisted via `PUT /api/v1/settings` and success/failure feedback shown.

## Technical Notes
- Frontend: new Angular settings module, lazy-loaded route `/settings`, forms grouped by category, use reactive forms and validation rules from server when available.
- Backend: uses `SettingsService` endpoints from Story 1.5.
- Tests: component unit tests, e2e test to verify admin-only access.

## Dependencies
- Stories 1.4 and 1.5.
