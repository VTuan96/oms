# Story 13.2: Inline Add Customer

**Epic:** 13 - Basket Customer Search Enhancement  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to create a new customer directly from the basket screen,  
So that I don't have to navigate away to the customer management page.

---

## Acceptance Criteria

### AC1: Add Customer Button
**Given** I am on the basket screen and the phone search returns no results  
**When** I see the "No customers found" message  
**Then** I see an "Add Customer" button

### AC2: Inline Modal
**Given** I click "Add Customer"  
**When** the modal opens  
**Then** I see a simplified customer form with: name, phone, email, address, type (PERSON/COMPANY)

### AC3: Auto-Select on Creation
**Given** I fill in the customer form and click "Create"  
**When** the customer is created successfully  
**Then** the modal closes  
**And** the newly created customer is automatically selected for the basket  
**And** I see the customer name displayed in the customer selection area

### AC4: Validation
**Given** I submit the form with missing required fields  
**When** the form is validated  
**Then** I see inline validation errors  
**And** the customer is not created

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Uses existing `POST /api/v1/customers` endpoint (from story 2.1)
- No new backend endpoints needed

### Frontend (Angular)

**Components:**
- `AddCustomerDialogComponent` — modal/dialog triggered from basket
- Simplified customer form (subset of full customer form fields)
- Calls existing `CustomerService.create()` on submit
- On success: closes dialog, emits selected customer to `BasketComponent`

**Key Files:**
- `AddCustomerDialogComponent` in `basket/add-customer-dialog/`
- `BasketComponent` — opens dialog, handles customer creation callback

---

## Dependencies

### Preceded By
- 13-1-phone-autocomplete-search, 2-1-add-new-customer

### Followed By
- 5-1-create-order-from-basket

---

## Definition of Done

- [ ] "Add Customer" button when search returns no results
- [ ] Inline modal with customer form
- [ ] Auto-select new customer after creation
- [ ] Form validation
- [ ] Unit tests passing
