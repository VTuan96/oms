# Story 12.2: Translation Files

**Epic:** 12 - Multi-Language Support  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a developer,  
I want all UI text externalized in JSON translation files,  
So that translations can be maintained and extended separately from code.

---

## Acceptance Criteria

### AC1: Translation File Structure
**Given** the application needs to display text  
**When** translations are loaded  
**Then** text is loaded from `src/assets/i18n/en.json` (English) and `src/assets/i18n/vi.json` (Vietnamese)

### AC2: Feature-Based Organization
**Given** the translation files exist  
**When** I examine their structure  
**Then** keys are organized by feature: `auth.*`, `customers.*`, `products.*`, `orders.*`, `basket.*`, `reports.*`, `inventory.*`, `vouchers.*`, `loyalty.*`, `common.*`

### AC3: Default Vietnamese
**Given** no language is selected  
**When** the app loads  
**Then** `vi.json` is the default translation source

### AC4: All UI Text Externalized
**Given** any component displays text to the user  
**When** the component template is examined  
**Then** no hardcoded strings exist — all text uses translation keys

---

## Technical Requirements

### Frontend (Angular)

**Files:**
- `src/assets/i18n/en.json` — English translations
- `src/assets/i18n/vi.json` — Vietnamese translations (default)

**Structure example:**
```json
{
  "auth": {
    "login": "Đăng nhập",
    "email": "Email",
    "password": "Mật khẩu"
  },
  "customers": {
    "title": "Khách hàng",
    "add": "Thêm khách hàng",
    "search": "Tìm kiếm khách hàng"
  }
}
```

**Implementation:**
- Translation files loaded via `HttpClient` at app initialization
- `TranslationService` caches loaded translations
- Angular `TranslateModule` or custom `TranslatePipe` for template usage
- Keys use dot notation: `{{ 'auth.login' | translate }}`

---

## Dependencies

### Preceded By
- None

### Followed By
- 12-1-language-switching, 12-3-navbar-language-control

---

## Definition of Done

- [ ] `en.json` and `vi.json` translation files created
- [ ] Feature-based key organization
- [ ] All UI text externalized (no hardcoded strings)
- [ ] Translation loading via service
- [ ] Unit tests passing
