# Release Notes & Command History — v1.2.0

---

## v1.2.0 — 2026-04-07

**Navigation & Auth Response Improvements**

Enhanced frontend navigation and fixed authentication response handling.

### What's New

**Navigation Bar Redesign**
- Added comprehensive module navigation: Basket, Customers, Products, Orders, Reports
- Active route highlighting with underline indicator
- Responsive design with hamburger menu for mobile/tablet (≤768px)
- User name display on desktop, hidden on small screens
- Improved Material Design implementation

**Authentication Response Handling**
- Fixed AuthService login function to handle nested `data` field in backend response
- Properly extracts token and user information from response structure
- Maintains backward compatibility with token storage and user state management

### Tech Updates

- Added Material Divider module for mobile menu
- Enhanced responsive breakpoints for better mobile experience
- Improved navbar styling with SCSS for maintainability

---

## Command History

Incremental improvement applied after v1.1.0 — no dedicated spec phase. Navigation and auth response fixes applied directly.

**Files modified:**
- `navbar.component.ts/html/scss` — full redesign with module links, active route highlighting, responsive hamburger menu
- `auth.service.ts` — fixed nested `data` field extraction from login response
