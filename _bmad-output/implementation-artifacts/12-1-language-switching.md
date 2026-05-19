# Story 12.1: Language Switching

**Epic:** 12 - Multi-Language Support  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to switch the UI language,  
So that I can use the system in my preferred language.

---

## Acceptance Criteria

### AC1: Switch Language
**Given** I am using the application  
**When** I click the language control in the navbar  
**Then** the UI switches to the selected language  
**And** no page reload is required

---

## Technical Requirements

### Frontend (Angular)

**Implementation:**
- TranslationService
- localStorage persistence
- HTML lang attribute update

**Files:**
- `frontend/angular/src/app/core/services/translation.service.ts`

---

## Definition of Done

- [ ] Language switching
- [ ] localStorage persistence
- [ ] Unit tests passing
