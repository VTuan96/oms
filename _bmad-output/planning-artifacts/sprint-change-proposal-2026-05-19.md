# Sprint Change Proposal — Loyalty Point Module

**Date:** 2026-05-19
**Author:** OB Team (via Correct Course workflow)
**Change Trigger:** New feature requirement — Loyalty Point System
**Change Scope:** Minor (additive — no existing work modified or removed)
**Status:** APPROVED — Artifacts updated

---

## 1. Issue Summary

**What triggered this change:** A new business requirement to add a Loyalty Point module to OMS-Web-v2. The module enables customers to earn points when orders are confirmed, have points reversed on returns, and allows administrators to manually adjust point balances. A full audit trail via PointTransaction records is required.

**Context:** All 13 existing epics are complete. The existing codebase provides all necessary integration points — `OrderService.updateStatus()` handles DRAFT→CONFIRMED and CONFIRMED→RETURNED transitions, the Customer entity is extendable, and the project's event/audit pattern is well-established.

---

## 2. Impact Analysis

### Epic Impact

| Existing Epic | Impact | Notes |
|---------------|--------|-------|
| Epic 1-13 | None | All existing epics completed, no changes required |
| Epic 14 (NEW) | Added | 6 stories covering schema, earning, reversal, history, adjustment, concurrency |

### Artifact Changes Applied

| Artifact | Change |
|----------|--------|
| `epics.md` | Added Epic 14 summary entry + 6 detailed stories |
| `prd.md` | Added FR55-FR61 |
| `architecture.md` | Added Loyalty Point System section |
| `sprint-status.yaml` | Added epic-14 with 6 stories (backlog) |

### Technical Impact

| Area | Impact |
|------|--------|
| Customer entity | +2 fields (currentPoint, lifetimePoint) |
| Order entity | +1 field (orderPointStatus) |
| OrderService | +2 integration calls in updateStatus() |
| New package | `com.oms.loyalty` (entity, enums, repo, service, DTOs, controller) |
| Database | V28 migration (ALTER customer, ALTER order, CREATE point_transaction) |

---

## 3. Approach: Direct Adjustment

The loyalty module is entirely additive. All 13 existing epics are complete and require no modification. Integration follows the existing `VoucherService.reverseApplicationsForOrder()` pattern in `OrderService.updateStatus()`.

**Point earning rate:** 1 point per currency unit of `order.totalPrice`.

---

## 4. Implementation Handoff

**Change Scope:** Minor — Direct implementation by Developer agent.

**Implementation Order:**
1. Enums: `PointTransactionType`, `PointTransactionStatus`, `OrderPointStatus`
2. Migration: `V28__create_point_tables.sql`
3. Entity mods: `Customer.java` (+currentPoint, +lifetimePoint), `Order.java` (+orderPointStatus)
4. New entity: `PointTransaction.java`
5. Repos: `PointTransactionRepository.java`, `CustomerRepository.java` (+findByIdForUpdate)
6. DTOs: `PointSummaryResponse`, `PointTransactionResponse`, `PointAdjustmentRequest`
7. DTO mod: `CustomerResponse.java` (+currentPoint, +lifetimePoint)
8. Service: `LoyaltyService.java`
9. Service mods: `OrderService.java` (+hooks), `CustomerService.java` (+populate point fields)
10. Controller: `PointController.java`
11. Tests: `LoyaltyServiceTest`, `OrderServiceIntegrationTest`
