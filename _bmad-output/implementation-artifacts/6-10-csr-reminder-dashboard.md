---
title: "Story 6.10 — CSR replacement reminder dashboard (API + UI)"
epic: Epic 6: Order Management
story_id: 6.10
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want a dashboard listing pending replacement reminders with search and status updates so I can manage outreach work.

## Acceptance Criteria
- `GET /api/v1/reminders` returns paginated reminders with filters: status, customerName, productId.
- `PATCH /api/v1/reminders/{id}/status` updates status (PENDING → CONTACTED → CONVERTED/DISMISSED).
- Frontend dashboard shows list, allows status updates, and links to customer and order details.

## Technical Notes
- Backend: `ReplacementReminderController` with specification-based filtering and pagination.
- Frontend: new reminders module and component in CSR area; moderate UI complexity.
- Tests: API and UI flows including status transitions.

## Dependencies
- Story 6.8 (schema/job) and Story 6.9 (supersede logic).
