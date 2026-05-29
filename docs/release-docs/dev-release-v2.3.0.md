# Release Notes & Command History — v2.3.0

---

## v2.3.0 — 2026-04-23

**Token Expiration Handling, Multi-Language Support & i18n Loading Fix**

Three improvements to authentication reliability and internationalization: automatic JWT token refresh on expiry, full English/Vietnamese language switching across all UI modules, and a fix for translation files failing to load due to HTTP 304 responses.

### What's Fixed

**Token Expiration Handling**
- Expired JWT tokens were being sent to the API instead of being intercepted — API returned 401 and the user was not automatically refreshed or redirected
- New `AuthInterceptor` intercepts every authenticated request, checks token expiry before sending, and triggers a refresh flow if expired
- Concurrent requests with an expired token are queued; all are retried with the new token after a single refresh completes
- 401 responses from the API also trigger a refresh attempt and request retry
- If refresh fails (401/400 from refresh endpoint), full session cleanup is performed and user is redirected to login
- Exponential backoff on network errors during refresh (1s, 2s, 4s — max 3 attempts)

**i18n Loading — HTTP 304 Response Handling**
- `TranslationService.loadModule()` was treating 304 (Not Modified) responses as failures because `response.ok` is `false` for 304 — translation objects were silently set to empty, causing raw keys (e.g. `dashboard.title`) to appear in the UI
- `loadModule()` now detects 304 and retries with a cache-busting query parameter (`?v={timestamp}`)
- `getNestedValue()` now checks flat keys first (matching the flattened storage format) before falling back to nested navigation

### What's New

**Multi-Language Support — English & Vietnamese**
- Language switcher in the navbar — dropdown with English / Tiếng Việt options, persists selection to localStorage
- All UI modules translated: dashboard, products, customers, orders, basket, reports, auth, and common elements (buttons, messages, validation, dialogs)
- Translation files: 16 JSON files across `en/` and `vi/` for 8 modules each
- `TranslationService` — BehaviorSubject language state, `initialize()`, `translate()` with parameter interpolation, `setLanguage()`, localStorage persistence, flat+nested key lookup
- `TranslatePipe` — standalone pipe with caching and language change subscription
- `LocalePipe` — date/number/currency formatting with locale support (vi-VN / en-US)
- HTML `lang` attribute updated on language change via `AppComponent`
- Navbar headers and report filter labels now use translation keys
- Language switcher active option: white text on blue (`#1976d2`) background

### Frontend Updates

**New Files**
- `token.service.ts`, `auth.interceptor.ts` (updated), `language-switcher.component.ts/html/scss`
- `translate.pipe.ts`, `locale.pipe.ts`
- `src/assets/i18n/en/` — common, dashboard, products, customers, orders, basket, reports, auth JSON files
- `src/assets/i18n/vi/` — common, dashboard, products, customers, orders, basket, reports, auth JSON files

**Modified Files**
- `auth.service.ts` — `refreshAccessToken()` with exponential backoff, `logout()` with full session cleanup
- `app.config.ts` — `AuthInterceptor` registered in `HTTP_INTERCEPTORS`
- `app.component.ts` — `TranslationService.initialize()` called on startup
- `translation.service.ts` — 304 retry logic, flat key lookup fix
- `navbar.component.ts/html` — all nav links and logout use translation keys
- `date-range-filter.component.ts/html` — all labels translated
- All feature components — `TranslatePipe` applied to all hardcoded text

### Testing

- Translation service: 44/44 tests passing (4 bug condition + 18 preservation + 22 others)
- Token service: unit tests for all expiry/decode methods
- Auth interceptor: unit tests for interception, queuing, 401 handling, and error scenarios
- No TypeScript diagnostics errors

---

## Command History

### Phase 9 — v2.3.0 Implementation

#### Spec Creation — i18n Loading Fix (Bugfix)

**Feature:** `i18n-loading-fix`
**Workflow:** Bugfix (Requirements → Design → Tasks)

**Root Cause Analysis:**
- `TranslationService.loadModule()` used `fetch()` which returns 304 where `response.ok` is `false` — translation objects silently set to empty
- `getNestedValue()` only performed nested navigation, not flat key lookup

**Output:**
- `.kiro/specs/i18n-loading-fix/bugfix.md` — Bug condition (1.1–1.6), expected behavior (2.1–2.6), preservation requirements (3.1–3.6)
- `.kiro/specs/i18n-loading-fix/design.md` — Fix design, 304 retry strategy
- `.kiro/specs/i18n-loading-fix/tasks.md` — 4 phases

**Implementation:** `loadModule()` detects 304 and retries with `?v={timestamp}`; `getNestedValue()` checks flat keys first

**Tests:** 44/44 translation service tests passing

---

#### Spec Creation — Multi-Language Support Feature

**Feature:** `multi-language-support`
**Workflow:** Requirements-First (Requirements → Design → Tasks)

**Output:**
- `.kiro/specs/multi-language-support/requirements.md` — 25 requirements
- `.kiro/specs/multi-language-support/design.md` — 11 correctness properties
- `.kiro/specs/multi-language-support/tasks.md` — 25 top-level tasks (18 required)

**Implementation Summary (Tasks 1–18):**
- `TranslationService`, `TranslatePipe`, `LocalePipe`, `LanguageSwitcherComponent`
- 16 JSON translation files (8 modules × 2 languages)
- All feature components updated to use `TranslatePipe`

---

#### Spec Creation — Token Expiration Handling Fix (Bugfix)

**Feature:** `token-expiration-handling-fix`
**Workflow:** Bugfix (Requirements → Design → Tasks)

**Implementation Summary:**
- `TokenService` — `isTokenExpired()`, `shouldRefreshToken()`, `decodeToken()`
- `AuthInterceptor` — request interception, token validation, request queuing, 401 retry
- `AuthService` — `refreshAccessToken()` with exponential backoff, `logout()` with full session cleanup
- `app.config.ts` — interceptor registered

---

## Final Sprint Status (v2.3.0)

| Feature | Spec Status | Implementation Status |
|---|---|---|
| i18n Loading Fix | ✅ Complete (Bugfix + Design + Tasks) | ✅ Implemented & tested |
| Multi-Language Support | ✅ Complete (Req + Design + Tasks) | ✅ Implemented |
| Token Expiration Handling Fix | ✅ Complete (Bugfix + Design + Tasks) | ✅ Implemented |

**Total specs created:** 9 features (cumulative)
**New services:** `TranslationService`, `TokenService`, `LanguageSwitcherComponent`
**New pipes:** `TranslatePipe`, `LocalePipe`
**Translation files:** 16 JSON files (8 modules × 2 languages)
**Frontend tests:** 44/44 translation service tests passing
