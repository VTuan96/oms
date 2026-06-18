---
title: "Story 1.4 — Settings API access control"
epic: Epic 1: User Authentication
story_id: 1.4
status: backlog
created: 2026-06-18
---

## User Story
As an ADMIN user, I want the system settings API to be restricted to users with the `ADMIN` role so that only authorized administrators can change system-wide configuration.

## Acceptance Criteria
- `GET /api/v1/settings` and `PUT /api/v1/settings` endpoints are protected with `@PreAuthorize("hasRole('ADMIN')")`.
- Unauthorized requests receive `403 Forbidden` and are logged.
- Settings navbar link is hidden for non-admin users in the frontend.

## Technical Notes
- Backend: add security annotation to `SettingsController` methods.
- Frontend: conditionally render `/settings` nav link based on user's authorities.
- No DB migration required.
- Tests: unit tests for controller security; integration test verifying unauthorized access blocked.

## Dependencies
- Sprint 1 foundation (settings schema) — same sprint.
