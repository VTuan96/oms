---
title: "OMS-Web-v2 — Phase 2 Sprint Plan"
generated: 2026-06-18
source_artifacts:
  - _bmad-output/planning-artifacts/epics.md
  - _bmad-output/planning-artifacts/prd.md
  - _bmad-output/planning-artifacts/architecture.md
  - _bmad-output/planning-artifacts/sprint-change-proposal-2026-06-09.md
---

# Phase 2 Sprint Plan — OMS-Web-v2

Summary
- Objective: Deliver Phase 2 BRD features incrementally and shippably.
- Constraints: additive DB changes only, preserve backward compatibility, minimize intra-sprint dependencies.

Sprints

- **Sprint 1 — Foundation & Config (shippable)**
  - Goals: Provide system-wide configuration and admin UI; apply additive DB migrations.
  - Deliverables:
    - `system_setting`, `setting_audit_log` (Flyway V29) and seed defaults
    - `SettingsService` + `SettingsController` (ADMIN-only)
    - Settings console UI (admin settings page)
  - Dependencies: none

- **Sprint 2 — Checkout Pricing & Order-Level Voucher (shippable)**
  - Goals: Implement order-level voucher backend and checkout pricing pipeline.
  - Deliverables:
    - Voucher applicability + `minimum_order_value` (Flyway V30)
    - `CheckoutSummaryCalculator` and `/api/v1/baskets/checkout-summary`
    - `POST/DELETE /api/v1/baskets/order-voucher`
    - Frontend: checkout summary UI + order-voucher control
  - Dependencies: Sprint 1

- **Sprint 3 — Point Redemption (shippable)**
  - Goals: Reserve/finalize/refund redemption lifecycle at checkout.
  - Deliverables:
    - Point redemption APIs (`POST/DELETE /api/v1/baskets/points/redeem`) (Flyway V31)
    - `LoyaltyService.reservePoints()/finalizeRedemption()/refundRedemption()`
    - Checkout integration for redemption in pricing pipeline
    - Frontend: point redemption panel
  - Dependencies: Sprints 1 & 2

- **Sprint 4 — Loyalty Tiering & Earn Logic (shippable)**
  - Goals: Compute customer tiers, apply multipliers on earn, persist `peak_tier`.
  - Deliverables:
    - `TierService`, tier computation + APIs (`GET /api/v1/customers/{id}/tier`) (Flyway V31)
    - Apply multipliers in `LoyaltyService.earnPoints()`
    - Frontend: customer profile tier badge
  - Dependencies: Sprint 1 (settings), Sprint 3 recommended

- **Sprint 5 — Inventory: Usage Duration, Expiry & Import (shippable)**
  - Goals: Add usage duration, product batches, expired-product guard, XLSX import support.
  - Deliverables:
    - `product.usage_duration`, `product_batch`, `usage_duration_locked` (Flyway V32)
    - Block expired products in basket
    - `expiryStatus` in product API and near-expiry filter + UI badges
    - XLSX import columns for usage_duration and warehouse_expiration_date
  - Dependencies: Sprint 1

- **Sprint 6 — Replacement Reminders & Order Detail Enhancements (shippable)**
  - Goals: Implement replacement reminder engine and order UI display updates.
  - Deliverables:
    - `replacement_reminder` table + daily job (Flyway V33)
    - `ReplacementReminderService` and CSR dashboard endpoints
    - Order detail: display order-level discount and redeemed points
  - Dependencies: Sprint 5

- **Sprint 7 — Polish, i18n, cleanup & release**
  - Goals: Translate Phase 2 keys, finalize acceptance tests, documentation and release candidate.
  - Deliverables: EN/VI translation keys, API docs, smoke tests, remaining small stories.

Prioritization (summary)
- 1: Settings & Foundation (Sprint 1)
- 2: Checkout / Order-Level Voucher (Sprint 2)
- 3: Point Redemption (Sprint 3)
- 4: Loyalty Tiering & Earn (Sprint 4)
- 5: Inventory Usage & Expiry (Sprint 5)
- 6: Replacement Reminders & Order UI (Sprint 6)
- 7: i18n & polish (Sprint 7)

Notes & Next Steps
- All DB changes are additive (V29–V33). Run Flyway migrations at controlled release points.
- Create sprint backlog tickets mapping the 29 Phase 2 stories into the sprints above.
- Recommended immediate actions: approve sprint sequence, create sprint tickets, seed settings default via migration in Sprint 1.

Files referenced
- Epics: [planning-artifacts/epics.md](planning-artifacts/epics.md)
- PRD: [planning-artifacts/prd.md](planning-artifacts/prd.md)
- Architecture: [planning-artifacts/architecture.md](planning-artifacts/architecture.md)
- Change proposal: [planning-artifacts/sprint-change-proposal-2026-06-09.md](planning-artifacts/sprint-change-proposal-2026-06-09.md)
