---
title: "Story 8.6 — XLSX import columns for usage_duration and warehouse_expiration_date"
epic: Epic 8: Inventory XLSX Import/Export
story_id: 8.6
status: backlog
created: 2026-06-18
---

## User Story
As an inventory manager, I want the XLSX import to include usage_duration and warehouse_expiration_date columns so bulk imports populate product batch and expiry data.

## Acceptance Criteria
- XLSX import parser accepts columns for usage_duration and warehouse_expiration_date and creates/updates `product_batch` rows accordingly.
- Validation for date format and valid usage_duration values; invalid rows reported back to user.

## Technical Notes
- Backend: extend `XlsxParserService` to map columns and snapshot `InventoryRow` entries.
- Tests: import sample XLSX and assert `product_batch` records created.

## Dependencies
- Story 3.7 (product_batch schema).
