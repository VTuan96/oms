---
title: "Story 1.5 — System settings schema, seed defaults, CRUD API, and audit log"
epic: Epic 1: User Authentication
story_id: 1.5
status: backlog
created: 2026-06-18
---

## User Story
As an ADMIN, I want a persistent, auditable system settings store so that Phase 2 behavior (earn rate, expiry windows, thresholds) can be configured without code changes.

## Acceptance Criteria
- `system_setting` table exists with columns: `key`, `value`, `category`, `description`, `validation_rule`, `created_at`, `updated_at`.
- `setting_audit_log` table exists and records user, key, old_value, new_value, timestamp.
- `GET /api/v1/settings?category=X` returns settings grouped by category.
- `PUT /api/v1/settings` accepts bulk saves, validates values against `validation_rule`, writes audit log entries, and invalidates in-memory cache.

## Technical Notes
- DB Migration: Flyway V29 to create `system_setting` and `setting_audit_log` and seed defaults.
- Backend: `SettingsService` with ConcurrentHashMap cache, validation logic, and audit logging.
- Frontend: settings console will consume these endpoints (Story 1.6).
- Tests: migration smoke test, service unit tests, controller integration tests.

## Dependencies
- None (Sprint 1 primary work).
