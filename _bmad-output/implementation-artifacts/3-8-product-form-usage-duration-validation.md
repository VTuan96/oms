---
title: "Story 3.8 — Product form validation (mandatory usage duration + expiry)"
epic: Epic 3: Product Management
story_id: 3.8
status: backlog
created: 2026-06-18
---

## User Story
As a Product Admin, I want product creation and edit forms to validate `usage_duration` and batch expiry so incorrect products cannot be created.

## Acceptance Criteria
- Product create/edit UI requires `usage_duration` field; shows validation errors if missing for new products.
- Backend validates `usage_duration` presence and at least one `product_batch` for CONTACT_LENS.
- On update, if `usage_duration_locked` is true, attempts to change `usage_duration` are rejected.

## Technical Notes
- Frontend: reactive form validations and error messages.
- Backend: DTO validations and service-level checks; throw 400 with `ApiError` on invalid changes.
- Tests: UI form tests and controller validation tests.

## Dependencies
- Story 3.7 (schema) and Story 10.7 (usage_duration lock behavior).
