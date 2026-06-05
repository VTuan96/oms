# Story 8.4: XLSX Template Download

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to download an XLSX template,  
So that I can prepare import files with the correct column structure.

---

## Acceptance Criteria

### AC1: Download Template
**Given** I am on the inventory screen  
**When** I click "Download Template"  
**Then** an XLSX file is downloaded with the correct column headers matching the import format

### AC2: Template Column Headers
**Given** I open the downloaded template in Excel  
**When** I look at the headers  
**Then** I see: (A) row number, (B) product_code, (C) product_name, (D) power, (E) quantity, (F) type, (G) price, (H-I) empty, (J) cost_price

---

## Technical Requirements

### Frontend (Angular)

**Implementation:**
- Static XLSX template file stored in `src/assets/` or generated dynamically
- "Download Template" button on inventory screen
- Triggers file download via `HttpClient` with `responseType: 'blob'`

**Alternative (Backend):**
- `GET /api/v1/inventory/template` — generates template XLSX on the fly
- Returns XLSX with header row matching import column mapping

---

## Dependencies

### Preceded By
- 8-1-xlsx-import

### Followed By
- None

---

## Definition of Done

- [ ] Template download button on inventory screen
- [ ] XLSX template with correct column headers
- [ ] Frontend download triggers browser save
- [ ] Unit tests passing
