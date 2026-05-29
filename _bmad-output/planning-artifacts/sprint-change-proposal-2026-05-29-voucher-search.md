# Sprint Change Proposal — Voucher Search & Status Filter (2026-05-29)

**Author:** OB Team
**Project:** OMS-Web-v2
**Scope:** Minor — feature enhancement to completed Epic 11 (Voucher System)

---

## 1. Issue Summary

The voucher list page loads all vouchers unfiltered with no way to search by code or filter by status. Users need the ability to find vouchers quickly, especially as the voucher count grows. The default view should show only ACTIVE vouchers.

---

## 2. Impact Analysis

| Aspect | Detail |
|---|---|
| **Epic** | 11 (Voucher System) |
| **Story** | 11.1 (Voucher CRUD) — enhanced with search + filter |
| **PRD** | FR-8.1 already requires "listing" vouchers — no change needed |
| **Architecture** | Same Specification pattern already used by Order module — no change needed |

---

## 3. Recommended Approach: Direct Adjustment

Added code-based search and status filter across the full stack:

**Backend (4 files):**
- `VoucherRepository` — added `JpaSpecificationExecutor<Voucher>`
- `VoucherSpecification.java` (new) — `code` LIKE + `status` = filter
- `VoucherService.findAll()` — now accepts `code` + `status` params using Specification
- `VoucherController.findAll()` — new `code` and `status` query params

**Frontend (5 files):**
- `voucher.service.ts` — new `code` + `status` params in `getAll()`
- `voucher-list.component.ts` — search input with debounce, status chip toggle, default ACTIVE
- `voucher-list.component.html` — search bar + ACTIVE/USED/EXPIRED filter chips
- `voucher-list.component.scss` — filter layout and chip styles
- `en/vouchers.json` + `vi/vouchers.json` — added translation keys

---

## 4. Files Changed

| File | Change |
|---|---|
| `backend/.../voucher/VoucherRepository.java` | Added `JpaSpecificationExecutor` |
| `backend/.../voucher/VoucherSpecification.java` | **New** — code LIKE, status = filter |
| `backend/.../voucher/VoucherService.java` | `findAll(String code, VoucherStatus status)` |
| `backend/.../voucher/VoucherController.java` | Added `code` + `status` query params |
| `frontend/.../vouchers/voucher.service.ts` | Added `code` + `status` params |
| `frontend/.../voucher-list/voucher-list.component.ts` | Search + filter state, default ACTIVE |
| `frontend/.../voucher-list/voucher-list.component.html` | Search bar + status chips |
| `frontend/.../voucher-list/voucher-list.component.scss` | Filter styles |
| `frontend/.../i18n/en/vouchers.json` | Added search_code, code_placeholder |
| `frontend/.../i18n/vi/vouchers.json` | Added search_code, code_placeholder |

---

## 5. Implementation Handoff

**Scope:** Minor — complete.

Backend compiles clean. Manual verification:
- Voucher list loads with ACTIVE filter by default
- Type in search bar → debounced code search
- Click status chip → toggles filter (click again to clear)
- Click deactivate → voucher updates, list refreshes
