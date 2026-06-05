# Story 12.1: Language Switching

**Epic:** 12 - Multi-Language Support  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to switch the UI language between English and Vietnamese,  
So that I can use the system in my preferred language.

---

## Acceptance Criteria

### AC1: Switch Language Without Reload
**Given** I am using the application  
**When** I click the language control and select a different language  
**Then** all UI text updates instantly  
**And** no page reload is required

### AC2: Persist Selection Across Sessions
**Given** I switch the language to English  
**When** I close the browser and reopen the application  
**Then** the UI is displayed in English (persisted via localStorage)

### AC3: Default Language Vietnamese
**Given** no language has been previously selected  
**When** the application loads for the first time  
**Then** the default language is Vietnamese (vi)

### AC4: HTML Lang Attribute Updated
**Given** I switch language  
**When** the language changes  
**Then** the `document.documentElement.lang` attribute is updated ("en" or "vi")

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- No backend changes required — language switching is entirely frontend
- Backend API responses are language-neutral (field names, enums)

### Frontend (Angular)

**Components:**
- `TranslationService` — manages current language, loads translations, provides `translate(key)` method
- Language stored in `localStorage` under key `'language'`
- Default: `'vi'`
- On language change: update localStorage, reload translation file, update HTML lang attribute
- All UI text wrapped with `translate` pipe or service method

**Key Files:**
- `TranslationService` in `core/services/` — language management, translation loading
- Uses Angular's `TranslateModule` or custom implementation with `TranslatePipe`

---

## Dependencies

### Preceded By
- 12-2-translation-files

### Followed By
- 12-3-navbar-language-control

---

## Definition of Done

- [ ] Language switching without page reload
- [ ] localStorage persistence
- [ ] Default language Vietnamese
- [ ] HTML lang attribute updated
- [ ] Unit tests passing
