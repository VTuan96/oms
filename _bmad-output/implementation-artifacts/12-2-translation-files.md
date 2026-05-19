# Story 12.2: Translation Files

**Epic:** 12 - Multi-Language Support  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a developer,  
I want UI text externalized in JSON files,  
So that translations can be maintained separately.

---

## Acceptance Criteria

### AC1: Translation Files
**Given** the application needs to display text  
**When** it loads translations  
**Then** text is loaded from src/assets/i18n/ (en.json, vi.json)

---

## Technical Requirements

### Frontend (Angular)

**Files:**
- `frontend/angular/src/assets/i18n/en.json`
- `frontend/angular/src/assets/i18n/vi.json`

---

## Definition of Done

- [ ] English translation file
- [ ] Vietnamese translation file
- [ ] All UI text externalized
