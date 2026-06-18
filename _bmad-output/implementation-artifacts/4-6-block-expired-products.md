---
title: "Story 4.6 — Block expired products from basket"
epic: Epic 4: Basket System
story_id: 4.6
status: backlog
created: 2026-06-18
---

## User Story
As a CSR, I want the system to prevent adding expired products to the basket so expired items cannot be sold.

## Acceptance Criteria
- Attempts to add a product with `expiryStatus == EXPIRED` to basket are rejected with a clear error message.
- API returns `400 Bad Request` with `ApiError` specifying product id and expiry reason.
- Frontend displays error toast and prevents adding the item.

## Technical Notes
- Backend: `BasketService.addItem()` checks product expiry via `ProductService.getExpiryStatus()`.
- Frontend: basket add flow shows the error and disables add action for expired products.
- Tests: unit tests for `addItem()` rejection and frontend behavior.

## Dependencies
- Story 3.9 (expiry computation).
