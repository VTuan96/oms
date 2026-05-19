# Story 13.2: Inline Add Customer

**Epic:** 13 - Basket Customer Search Enhancement  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to create a new customer from the basket,  
So that I don't have to navigate away to add a customer.

---

## Acceptance Criteria

### AC1: Inline Add Customer
**Given** I am on the basket screen and search returns no results  
**When** I click "Add Customer"  
**Then** an inline modal appears for creating a new customer  
**And** on success, the new customer is automatically selected

---

## Technical Requirements

### Frontend (Angular)

**Components:**
- Add Customer dialog/modal in basket

**Files:**
- `frontend/angular/src/app/features/basket/add-customer-dialog/add-customer-dialog.component.ts`

---

## Definition of Done

- [ ] Inline add customer modal
- [ ] Auto-select on creation
- [ ] Unit tests passing
