# Story 12.3: Navbar Language Control

**Epic:** 12 - Multi-Language Support  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want a visible language switcher in the navbar,  
So that I can easily switch languages from any screen.

---

## Acceptance Criteria

### AC1: Language Switcher in Navbar
**Given** I am on any screen  
**When** I look at the navbar  
**Then** I see a language switcher control (dropdown or toggle) showing the current language

### AC2: Switch Language from Navbar
**Given** I click the language switcher  
**When** I select a different language  
**Then** all UI text updates immediately without page reload

### AC3: Current Language Indicated
**Given** the current language is English  
**When** I look at the language switcher  
**Then** it shows "EN" or "English" as the active selection

### AC4: Persistent Across Sessions
**Given** I switch language via navbar  
**When** I reload the page or return later  
**Then** the selected language is remembered (via localStorage)

---

## Technical Requirements

### Frontend (Angular)

**Components:**
- `LanguageSwitcherComponent` in navbar layout
- Dropdown or toggle showing available languages: Vietnamese (VI), English (EN)
- Current language highlighted/selected
- On selection: calls `TranslationService.setLanguage()`

**Key Files:**
- `LanguageSwitcherComponent` in `layout/navbar/` or `shared/components/`
- Integrated into main navbar layout component

---

## Dependencies

### Preceded By
- 12-1-language-switching, 12-2-translation-files

### Followed By
- None

---

## Definition of Done

- [ ] Language switcher in navbar visible on all screens
- [ ] Dropdown/toggle with VI and EN options
- [ ] Instant language update on selection
- [ ] Current language displayed
- [ ] Persistence via localStorage
- [ ] Unit tests passing
