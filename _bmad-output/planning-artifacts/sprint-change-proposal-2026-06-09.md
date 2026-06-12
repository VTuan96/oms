# Sprint Change Proposal — OMS Phase 2

**Date:** 2026-06-09  
**Author:** HP (via Correct Course workflow)  
**Project:** oms-web-v2  
**Change Trigger:** Phase 2 Business Requirements Document — `docs/phase-2/business-requirements-document.md`  
**Change Scope:** Major — additive extension of completed Epics 1–14  
**Status:** PROPOSED — awaiting approval

---

## 1. Issue Summary

### What Triggered This Change

Phase 1 (Epics 1–14) is complete. Stakeholders have approved a Phase 2 BRD covering seven feature areas that extend the current system without redesign:

| ID | Feature | Type |
|----|---------|------|
| A1 | Order-Level Voucher Expansion | Functional enhancement |
| A2 | Loyalty Point Redemption | Functional enhancement |
| A3 | Customer Tiering System | Functional enhancement |
| B1 | Lens Usage & Shelf-life Tracking | New module |
| B2 | Product Near-Expiry Alert Filters | New module |
| B3 | Contact Lens Replacement Reminders | New module |
| B4 | System Settings Console | New module (cross-cutting) |

### Core Problem Statement

**Category:** New requirement emerged from stakeholders (post-MVP enhancement).

The current system supports item-level vouchers only, loyalty point earning (no redemption), no customer tiers, and no product expiry or replacement reminder capabilities. Marketing, warehouse, and CSR teams need these capabilities to run promotions, manage shelf-life compliance, and drive repeat contact-lens sales — without disrupting the working Phase 1 system.

### Evidence & Current State

| BRD Requirement | Current Implementation | Gap |
|-----------------|------------------------|-----|
| Order-level vouchers | Item-level only via `Basket.voucherApplicationId` per line | No order subtotal discount, no minimum order value |
| Point redemption | Earn/reverse only (`LoyaltyService`, V28 migration) | No reserve/finalize/refund at checkout |
| Customer tiers | `lifetimePoint` field exists, unused | No tier assignment, no multipliers |
| Usage duration + expiry | Not on `Product` entity | No mandatory classification, no sale block |
| Near-expiry filters | Not in `ProductSpecification` | No filter or visual indicators |
| Replacement reminders | No module | No CSR dashboard |
| System settings | Hardcoded earn rate (1 pt/VND) in `LoyaltyService` | No configurable parameters |

### Constraints (User-Mandated)

- Do **not** redesign or rewrite the existing system
- Only **extend** current functionality
- Keep **backward compatibility** — no breaking API or schema changes
- Prefer **additive** design (new fields, tables, modules)
- **No new roles** — settings console uses existing `ADMIN` role only (BRD B4 "Business Manager" access deferred)

---

## 2. Impact Analysis

### Epic Impact

| Existing Epic | Impact | Notes |
|---------------|--------|-------|
| Epic 1 (Auth) | Medium | +3 stories: settings access control (ADMIN only), settings API, settings console UI |
| Epic 2 (Customer) | Low | +1 story: tier display on customer profile |
| Epic 3 (Product) | High | +4 stories: usage duration, expiry validation, near-expiry filter + badges |
| Epic 4 (Basket) | High | +4 stories: expired-product guard, order voucher UI, checkout summary, point redemption UI |
| Epic 5 (Order Creation) | Medium | +1 story: extended total calculation at convert |
| Epic 6 (Order Management) | Medium | +4 stories: order discount display, replacement reminder module |
| Epic 8 (Inventory XLSX) | Medium | +1 story: import columns for usage duration + expiry |
| Epic 10 (Product Type) | Low | +1 story: usage duration lock after first order |
| Epic 11 (Voucher) | High | +3 stories: order-level applicability, hierarchy calc, proportional reversal |
| Epic 12 (i18n) | Low | +1 story: Phase 2 translation keys |
| Epic 14 (Loyalty) | High | +6 stories: redemption lifecycle, tier computation, multiplier on earn |
| Epics 7, 9, 13 | None | No changes required |

### Story Additions to Existing Epics (No New Epics)

Phase 2 work is decomposed into **29 new stories** appended to existing epics:

| Epic | New Stories | BRD Coverage |
|------|-------------|--------------|
| **Epic 1** | 1.4 – 1.6 (3) | B4 System Settings Console |
| **Epic 2** | 2.7 (1) | A3 Tier display on profile |
| **Epic 3** | 3.7 – 3.10 (4) | B1 Usage/expiry + B2 Near-expiry filters |
| **Epic 4** | 4.6 – 4.9 (4) | A1 Order voucher UI + A2 Redemption UI + checkout summary |
| **Epic 5** | 5.3 (1) | A1/A2 Extended convert-time total calculation |
| **Epic 6** | 6.7 – 6.10 (4) | A1/A2 Order detail + B3 Replacement reminders |
| **Epic 8** | 8.6 (1) | B1 Bulk import columns |
| **Epic 10** | 10.7 (1) | B1 Usage duration immutability after first order |
| **Epic 11** | 11.8 – 11.10 (3) | A1 Order-level voucher backend |
| **Epic 12** | 12.4 (1) | Phase 2 i18n |
| **Epic 14** | 14.7 – 14.12 (6) | A2 Redemption backend + A3 Tiering backend |

**Total:** 29 new stories across 11 existing epics. Epics 7, 9, 13 unchanged.

### Artifact Conflicts

| Artifact | Update Needed | Conflict? |
|----------|---------------|-----------|
| `prd.md` | Add FR62–FR85 (Phase 2 requirements) | No — additive post-MVP section |
| `epics.md` | Append stories to Epics 1, 2, 3, 4, 5, 6, 8, 10, 11, 12, 14 | No — extends existing epics in place |
| `architecture.md` | Add Phase 2 sections (settings, checkout pricing, expiry, reminders) | No — extends existing patterns |
| UX Design | Not found | N/A — derive UI from BRD + existing component patterns |
| `sprint-status.yaml` | Add new story entries under existing epics (backlog) | Pending approval |

### Technical Impact

| Area | Change Type |
|------|-------------|
| Database | Flyway V29–V33 (additive migrations) |
| Backend | 2 new packages (`settings`, `reminder`); extend 6 existing packages |
| Frontend | 2 new feature modules; extend 6 existing features |
| Security | No new roles — settings console restricted to existing `ADMIN` role via `@PreAuthorize` |
| CI/CD | No pipeline changes |
| Deployment | Standard migration on deploy; settings seeded via migration |

### Checklist Summary

| Section | Status |
|---------|--------|
| 1. Trigger & Context | [x] Done |
| 2. Epic Impact | [x] Done |
| 3. Artifact Conflicts | [x] Done |
| 4. Path Forward | [x] Done — Option 1: Direct Adjustment |
| 5. Proposal Components | [x] Done |
| 6. Final Review | [!] Action-needed — user approval pending |

---

## 3. Recommended Approach

### Selected Path: **Option 1 — Direct Adjustment**

Append new stories to existing epics within the current project structure. No new epics. No rollback of completed work. Phase 1 MVP scope is unchanged; Phase 2 is a distinct additive release.

| Option | Viable? | Rationale |
|--------|---------|-----------|
| Direct Adjustment | **Yes** | Strong extension points exist: `VoucherApplication` snapshots, `OrderService.updateStatus()` hooks, `LoyaltyService` locking, Flyway discipline |
| Potential Rollback | No | Nothing to revert; Phase 1 is stable |
| MVP Review | No | Phase 1 MVP is complete; Phase 2 is post-MVP by design |

### Effort & Risk

| Dimension | Assessment |
|-----------|------------|
| Effort | **High** — 29 stories across 11 existing epics, 5 migrations |
| Technical risk | **Medium** — pricing hierarchy and point reservation need careful ordering |
| Timeline impact | New sprint(s) after Phase 1; no Phase 1 rework |
| Rollout strategy | Phased: Settings → Checkout (voucher + redemption) → Loyalty tier → Inventory → CRM |

### Implementation Phases

```
Phase 2a (Foundation):  Epic 1 stories 1.4–1.6 — Settings + DB migrations V29–V33
Phase 2b (Checkout):      Epic 11 (11.8–11.10) + Epic 4 (4.6–4.9) + Epic 5 (5.3) — Order voucher + redemption UI
Phase 2c (Loyalty):       Epic 14 (14.7–14.12) + Epic 2 (2.7) — Redemption backend + tiering
Phase 2d (Inventory):     Epic 3 (3.7–3.10) + Epic 8 (8.6) + Epic 10 (10.7) — Expiry tracking + filters
Phase 2e (CRM):           Epic 6 (6.7–6.10) — Order detail + replacement reminders
Phase 2f (i18n):          Epic 12 (12.4) — Translation keys (can run in parallel)
```

---

## 4. Detailed Change Proposals

### 4.1 PRD Additions (FR62–FR85)

**Section:** Functional Requirements — append after FR61

**NEW requirements (summary):**

- **FR62–FR65:** Order-level voucher applicability, minimum order value, discount hierarchy, one order voucher per order, proportional refund on partial return
- **FR66–FR71:** Point redemption at checkout, exchange rate from settings, min/max caps, reserve/finalize/refund lifecycle, audit trail
- **FR72–FR75:** Customer tier from lifetime points, never-downgrade, tier multipliers on earn, configurable thresholds
- **FR76–FR79:** Mandatory usage duration, warehouse expiration date, block expired products, immutable usage duration after first order
- **FR80–FR82:** Near-expiry filter, amber/red/expired indicators, configurable warning window
- **FR83–FR85:** Replacement reminder generation, CSR dashboard, status workflow

**Rationale:** Phase 2 BRD requirements formalized as traceable FRs without modifying FR1–FR61.

---

### 4.2 Story Additions to Existing Epics

#### Epic 1: User Authentication — B4 System Settings

| Story | Title | BRD |
|-------|-------|-----|
| 1.4 | Settings API access control (`@PreAuthorize("hasRole('ADMIN')")`) | B4 |
| 1.5 | System settings schema, seed defaults, CRUD API, and audit log | B4 |
| 1.6 | Settings console UI (ADMIN only — navbar link hidden for non-admin users) | B4 |

#### Epic 2: Customer Management — A3 Tier Display

| Story | Title | BRD |
|-------|-------|-----|
| 2.7 | Customer profile tier badge, multiplier, and progress to next tier | A3 |

#### Epic 3: Product Management — B1 + B2

| Story | Title | BRD |
|-------|-------|-----|
| 3.7 | Usage duration and product batch schema | B1 |
| 3.8 | Product form validation (mandatory usage duration + expiry) | B1 |
| 3.9 | Near-expiry API filter and expiry status computation | B2 |
| 3.10 | Near-expiry toggle filter and amber/red/expired badges in product list | B2 |

#### Epic 4: Basket System — A1 + A2 Checkout UI

| Story | Title | BRD |
|-------|-------|-----|
| 4.6 | Block expired products from basket | B1 |
| 4.7 | Order-level voucher apply/remove at checkout | A1 |
| 4.8 | Checkout summary breakdown (discount hierarchy display) | A1, A2 |
| 4.9 | Point redemption panel at checkout | A2 |

#### Epic 5: Order Creation — Extended Convert

| Story | Title | BRD |
|-------|-------|-----|
| 5.3 | Extended order total calculation (order voucher + point redemption at convert) | A1, A2 |

#### Epic 6: Order Management — A1/A2 Display + B3 Reminders

| Story | Title | BRD |
|-------|-------|-----|
| 6.7 | Order detail — order-level discount and redeemed points display | A1, A2 |
| 6.8 | Replacement reminder schema and generation job | B3 |
| 6.9 | Reminder supersede on reorder | B3 |
| 6.10 | CSR replacement reminder dashboard (API + UI) | B3 |

#### Epic 8: Inventory XLSX Import/Export — B1 Import

| Story | Title | BRD |
|-------|-------|-----|
| 8.6 | XLSX import columns for usage_duration and warehouse_expiration_date | B1 |

#### Epic 10: Product Type Classification — B1 Immutability

| Story | Title | BRD |
|-------|-------|-----|
| 10.7 | Lock usage duration after product appears in a confirmed order | B1 |

#### Epic 11: Voucher System — A1 Order-Level Backend

| Story | Title | BRD |
|-------|-------|-----|
| 11.8 | Voucher applicability enum and minimum order value | A1 |
| 11.9 | Order voucher apply/remove and discount hierarchy calculation | A1 |
| 11.10 | Order-level voucher reversal and proportional refund | A1 |

#### Epic 12: Multi-Language Support

| Story | Title | BRD |
|-------|-------|-----|
| 12.4 | Phase 2 i18n translation keys (EN + VI) | All |

#### Epic 14: Loyalty Point System — A2 Redemption + A3 Tiering

| Story | Title | BRD |
|-------|-------|-----|
| 14.7 | Point redemption schema and transaction types (REDEEM, REFUND) | A2 |
| 14.8 | Reserve/finalize/refund service methods | A2 |
| 14.9 | Basket point redemption API | A2 |
| 14.10 | Proportional point refund on partial return | A2 |
| 14.11 | Tier computation service with settings-driven thresholds | A3 |
| 14.12 | Peak tier cache (never-downgrade) and tier multiplier on earn | A3 |

---

### 4.3 Architecture Additions

**Section to append:** Phase 2 Extension Architecture

**NEW content:**

- **Checkout Pricing Pipeline:** Single `CheckoutSummaryCalculator` enforcing fixed discount order (item → item voucher → subtotal → order voucher → point redemption)
- **Settings Module:** `system_setting` key-value store with in-memory cache; consumed by loyalty, voucher, product, reminder services
- **Basket Session State:** `basket_checkout_state` table keyed by `user_id` for order voucher + point redemption (basket rows remain per line item)
- **Product Batch Model:** `product_batch` table for multi-batch expiry; earliest batch drives near-expiry status
- **Reminder Engine:** Daily scheduled job + `onOrderCompleted` event hook; keyed on `customer_id + product_id`

**Rationale:** Documents extension patterns without altering Phase 1 architecture decisions.

---

## 5. Data Model Changes

All changes are **additive only**. No column drops, type changes, or renames.

### New Tables

| Table | Purpose |
|-------|---------|
| `system_setting` | Centralized config (key, value, category, description, validation_rule) |
| `setting_audit_log` | Who changed what setting and when |
| `basket_checkout_state` | Per-user checkout session: order voucher, points redeemed |
| `product_batch` | Warehouse batch expiry per product |
| `replacement_reminder` | CSR outreach queue |

### Extended Tables — New Columns Only

| Table | New Columns | Default |
|-------|-------------|---------|
| `voucher` | `applicability`, `minimum_order_value` | `ITEM`, `NULL` |
| `order` | `item_subtotal`, `order_voucher_discount`, `order_voucher_application_id`, `points_redeemed`, `point_discount_amount`, `base_points_earned`, `tier_multiplier` | `0` / `NULL` |
| `customer` | `peak_tier` | `BRONZE` |
| `product` | `usage_duration`, `usage_duration_locked` | `NULL`, `FALSE` |

### New Enums

- `VoucherApplicability`: `ITEM`, `ORDER`
- `UsageDuration`: `ONE_DAY`, `ONE_MONTH`, `SIX_MONTHS`
- `CustomerTier`: `BRONZE`, `SILVER`, `GOLD`, `PLATINUM`
- `ReminderStatus`: `PENDING`, `CONTACTED`, `CONVERTED`, `DISMISSED`
- `PointTransactionType`: add `REDEEM`, `REFUND`
- `OrderPointStatus`: add `RESERVED`, `REDEEMED`

### Flyway Migrations

| Migration | Content |
|-----------|---------|
| V29 | `system_setting`, `setting_audit_log`, seed defaults |
| V30 | Voucher columns, `basket_checkout_state`, order discount columns |
| V31 | Order redemption columns, `customer.peak_tier`, enum extensions |
| V32 | Product usage/expiry columns, `product_batch` |
| V33 | `replacement_reminder` |

**Note:** No role migration needed. BRD B4 references "Business Manager" role — **deferred**; access restricted to existing `ADMIN` only per project decision.

---

## 6. Business Logic Changes

### A1. Order-Level Voucher

- **Extend:** `VoucherService.applyToBasketItem()` — unchanged for `ITEM` vouchers
- **Add:** `VoucherService.applyOrderVoucher(userId, code)` — validates minimum order value against post-item-discount subtotal
- **Extend:** `BasketService.convertToOrder()` — apply order discount after item subtotal
- **Extend:** `VoucherService.reverseApplicationsForOrder()` — handle `basketItemId IS NULL` applications; proportional refund

### A2. Loyalty Point Redemption

- **Extend:** `LoyaltyService.earnPoints()` — settings-driven earn rate + tier multiplier
- **Add:** `reservePoints()`, `finalizeRedemption()`, `refundRedemption()`
- **Extend:** `OrderService.updateStatus()` — CONFIRMED: finalize then earn; CANCELLED/RETURNED: refund

### A3. Customer Tier

- **Add:** `TierService` — compute from `lifetimePoint`, enforce never-downgrade via `peak_tier`
- **Extend:** `LoyaltyService.earnPoints()` — apply multiplier, update tier after earn

### B1. Usage & Shelf-life

- **Extend:** `ProductService` — mandatory usage duration + batch expiry on create
- **Extend:** `BasketService.addItem()` — block expired products
- **Extend:** `XlsxParserService` — new import columns
- **Extend:** `OrderService.updateStatus(CONFIRMED)` — lock usage duration on products

### B2. Near-Expiry Filters

- **Extend:** `ProductSpecification` — optional `nearExpiry` filter
- **Extend:** Product response — `expiryStatus` (OK, NEAR_AMBER, NEAR_RED, EXPIRED)

### B3. Replacement Reminders

- **New:** `ReplacementReminderService` — daily job + order completion hook
- Supersede pending reminders on reorder; exclude 1-Day lenses

### B4. System Settings

- **New:** `SettingsService` with cache — consumed by all Phase 2 modules
- Changes take effect immediately on save
- **Access control:** `SettingsController` uses `@PreAuthorize("hasRole('ADMIN')")` — same pattern as `UserController` and `LoyaltyController` point adjustment. No new roles introduced.

---

## 7. API Changes

### New Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/api/v1/settings` | List settings by category (ADMIN only) |
| PUT | `/api/v1/settings` | Bulk save settings (ADMIN only) |
| GET | `/api/v1/settings/audit-log` | Settings change history (ADMIN only) |
| POST | `/api/v1/baskets/order-voucher` | Apply order-level voucher |
| DELETE | `/api/v1/baskets/order-voucher` | Remove order-level voucher |
| POST | `/api/v1/baskets/points/redeem` | Reserve points |
| DELETE | `/api/v1/baskets/points/redeem` | Clear redemption |
| GET | `/api/v1/baskets/checkout-summary` | Full pricing breakdown |
| GET | `/api/v1/reminders` | CSR reminder dashboard |
| PATCH | `/api/v1/reminders/{id}/status` | Update reminder status |
| GET | `/api/v1/customers/{id}/tier` | Tier info + progress |

### Extended Endpoints (Backward Compatible)

| Endpoint | Extension |
|----------|-----------|
| `POST/PUT /api/v1/vouchers` | Optional `applicability`, `minimumOrderValue` |
| `GET /api/v1/baskets` | Additive `checkoutSummary` object |
| `GET /api/v1/products` | Optional `?nearExpiry=true` |
| `GET /api/v1/products/{id}` | Additive `usageDuration`, `expiryStatus`, `batches[]` |
| `GET /api/v1/customers/{id}` | Additive tier fields |
| `GET /api/v1/orders/{id}` | Additive discount breakdown fields |

### Unchanged (No Breaking Changes)

- `POST /api/v1/baskets/{id}/voucher` — item-level apply
- All existing voucher CRUD, basket CRUD, order status transitions
- Existing `PointTransaction` history format

---

## 8. Frontend Changes

### Extend Existing Screens

| Screen | Changes |
|--------|---------|
| `basket.component` | Order voucher input, point redemption panel, checkout summary breakdown |
| `voucher-form` | Applicability radio, minimum order value field |
| `customer-detail` | Tier badge, multiplier, progress to next tier |
| `product-list` | Near-expiry toggle, expiry badges |
| `product-form` | Usage duration dropdown, expiration date/batch table |
| `order-detail` | Order-level discount line, points redeemed line |
| Inventory import | Updated template with 2 new columns |

### New Screens

| Route | Component | Access |
|-------|-----------|--------|
| `/settings` | System Settings Console | ADMIN only |
| `/reminders` | CSR Replacement Dashboard | Authenticated users |

### Shared Components

- `CheckoutSummaryComponent`, `TierBadgeComponent`, `ExpiryBadgeComponent`, `SettingsAuditLogComponent`

---

## 9. Risks & Edge Cases

| Risk | Mitigation |
|------|------------|
| Double-discount stacking | Single `CheckoutSummaryCalculator`; fixed calculation order |
| Order total goes negative | Cap discounts; reject over-redemption |
| Point reserve race condition | Reuse `findByIdForUpdate` + `@Retryable` from Epic 14 |
| Tier drops on threshold change | `peak_tier` cache — never downgrade |
| Grandfathered products without expiry | Allow until admin adds data; exclude from near-expiry filter |
| Mid-checkout settings change | New values apply on next user action (re-click Apply) |
| No partial return API today | Build proportional calc methods; full RETURNED uses proportion 1.0 |
| Duplicate reminders | Unique constraint on pending `(customer_id, product_id)` |

---

## 10. Task Breakdown

### Database (5 tasks)

1. V29 — Settings tables + seed
2. V30 — Order-level voucher schema
3. V31 — Redemption + tier schema
4. V32 — Product expiry schema
5. V33 — Replacement reminders

### Backend (29 tasks)

**Settings:** Service, controller, validation, cache, audit log, tests  
**Order voucher:** Applicability enum, calculator, apply/remove, convert integration, reversal, tests  
**Redemption:** Transaction types, reserve/finalize/refund, basket API, order hooks, tests  
**Tier:** TierService, earn multiplier, customer response, tests  
**Expiry:** UsageDuration enum, product batch, validation, basket guard, import, lock hook, near-expiry filter  
**Reminders:** Entity, job, supersede logic, controller, tests  
**Security:** Settings endpoints guarded with existing `ADMIN` role (no new roles)

### Frontend (21 tasks)

**Shared:** TierBadge, ExpiryBadge, CheckoutSummary, i18n keys  
**Settings:** Feature module, ADMIN route guard, navbar link (visible to ADMIN only)  
**Checkout:** Order voucher UI, redemption panel, order detail updates  
**Tier:** Customer profile tier block  
**Expiry:** Product form/list/detail updates, import template  
**Reminders:** Dashboard table, status actions, filters, navbar link

### Artifact Updates (on approval)

1. `prd.md` — append FR62–FR85
2. `epics.md` — append stories 1.4–1.6, 2.7, 3.7–3.10, 4.6–4.9, 5.3, 6.7–6.10, 8.6, 10.7, 11.8–11.10, 12.4, 14.7–14.12
3. `architecture.md` — append Phase 2 section
4. `sprint-status.yaml` — add new story entries under existing epics (backlog)

---

## 11. Implementation Handoff

### Change Scope Classification: **Major**

Requires backlog reorganization (PO) and phased implementation (Developer).

| Role | Responsibility |
|------|----------------|
| **Product Owner** | Approve proposal; update PRD, epics, sprint-status |
| **Developer** | Implement Phase 2 stories in phased order (see Section 3) |
| **Architect** | Review checkout pricing pipeline and settings cache design |

### Success Criteria

- [ ] All existing Phase 1 tests pass without modification
- [ ] Item-level voucher flow unchanged and regression-tested
- [ ] Order-level voucher follows BRD discount hierarchy
- [ ] Point redemption reserve/finalize/refund lifecycle complete
- [ ] Customer tier never decreases; multiplier applied on earn
- [ ] Expired products blocked from basket
- [ ] Settings changes take effect without restart
- [ ] All 14 BRD B4 parameters configurable via settings console
- [ ] Replacement reminders generated per BRD timing rules

### Handoff to Developer Agent

**Start with:** Epic 1 stories 1.4–1.6 (Settings) + V29 migration  
**Then:** Epic 11 + Epic 4 + Epic 14 checkout/loyalty stories in parallel after settings ship  
**Reference:** `docs/phase-2/business-requirements-document.md` for acceptance criteria

---

## Approval

**Review this proposal:** Continue [c] or Edit [e]?

**Approve for implementation?** (yes / no / revise)

On approval, artifact updates (PRD, epics, architecture, sprint-status) will be applied and implementation may begin.
