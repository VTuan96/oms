# Story 11.8: Voucher Search & Status Filter

**Epic:** 11 - Voucher System
**Status:** ready-for-dev
**Created:** 2026-05-29
**Last Updated:** 2026-05-29

---

## Story Statement

As a user,
I want to search vouchers by code and filter by status,
So that I can quickly find active vouchers without scrolling through all entries.

---

## Acceptance Criteria

### AC1: Search by Voucher Code
**Given** I am on the voucher list screen
**When** I type a voucher code in the search input
**Then** matching vouchers are displayed (case-insensitive partial match)
**And** results update automatically as I type with a debounce delay

### AC2: Filter by Status
**Given** I am on the voucher list screen
**When** I click the "Active" status chip
**Then** only active vouchers are displayed and the chip is visually highlighted

**Given** "Active" is selected by default
**When** the voucher list loads
**Then** only ACTIVE vouchers are shown

**Given** I click the currently active status chip again
**When** I toggle it off
**Then** all vouchers regardless of status are displayed

### AC3: Combined Search and Filter
**Given** I have a status filter active and type in the search bar
**When** search triggers
**Then** results are filtered by both code search AND status

---

## Technical Requirements

### Backend (Spring Boot)

**Files Changed:**
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherRepository.java` — Added `JpaSpecificationExecutor<Voucher>`
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherSpecification.java` — **New file** — `code` case-insensitive LIKE + `status` exact match
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherService.java` — `findAll(String code, VoucherStatus status)` using Specification
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherController.java` — New query params: `code` (String), `status` (VoucherStatus)

**API Endpoint Updated:**
- `GET /api/v1/vouchers` — New optional params: `?code={code}&status={status}`

### Frontend (Angular)

**Files Changed:**
- `frontend/angular/src/app/features/vouchers/voucher.service.ts` — `getAll(code?, status?, giftCategory?)`
- `frontend/angular/src/app/features/vouchers/voucher-list/voucher-list.component.ts` — Search `FormControl` + `statusFilter` signal (default `'ACTIVE'`), debounced search, chip toggle
- `frontend/angular/src/app/features/vouchers/voucher-list/voucher-list.component.html` — Search input + status filter chips
- `frontend/angular/src/app/features/vouchers/voucher-list/voucher-list.component.scss` — Filter layout and chip styles
- `frontend/angular/src/assets/i18n/en/vouchers.json` — Added `search_code`, `code_placeholder`
- `frontend/angular/src/assets/i18n/vi/vouchers.json` — Added `search_code`, `code_placeholder`

---

## Edge Cases

- User types invalid/nonexistent code → table shows empty state (no results)
- Status chip clicked when already selected → toggles off, shows all vouchers
- Both search and status filter active simultaneously → AND logic applied at DB layer
- Deactivating a voucher → list reloads with current filter state preserved

---

## Definition of Done

- [ ] `GET /api/v1/vouchers` supports `code` and `status` query params with DB-level filtering
- [ ] Voucher list shows search bar with debounced code search
- [ ] Voucher list shows ACTIVE/USED/EXPIRED status chips, default ACTIVE selected
- [ ] Search and status filter combine correctly (AND logic)
- [ ] Backend compiles clean (`mvn compile`)
- [ ] Frontend builds clean (`ng build`)
