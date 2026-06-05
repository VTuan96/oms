# Story 13.1: Phone Autocomplete Search

**Epic:** 13 - Basket Customer Search Enhancement  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to search for customers by phone number with autocomplete,  
So that I can quickly find and select a customer when creating an order from the basket.

---

## Acceptance Criteria

### AC1: Phone Number Search Input
**Given** I am on the basket screen  
**When** I look at the customer selection area  
**Then** I see a phone number input field with autocomplete behavior

### AC2: Debounced API Search
**Given** I type a phone number in the search field  
**When** I pause typing (300ms debounce)  
**Then** an API call is made to `GET /api/v1/customers?phone={term}`  
**And** matching customers appear in a dropdown below the input

### AC3: Select Customer from Results
**Given** autocomplete results are shown  
**When** I click on a customer in the dropdown  
**Then** that customer is selected for the basket  
**And** the dropdown closes and the customer name is displayed

### AC4: No Results State
**Given** the search returns no matching customers  
**When** the dropdown shows  
**Then** I see a "No customers found" message  
**And** an "Add Customer" button appears (for inline creation — story 13.2)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?phone={term}` — already exists from story 2.4
- Returns `PagedResponse<CustomerResponse>` filtered by phone partial match
- Frontend limits results to first 10 for autocomplete performance

**Key Files:**
- `CustomerController` — existing phone filter param on GET list
- `CustomerSpecification` — existing phone predicate

### Frontend (Angular)

**Components:**
- Phone autocomplete input in `BasketComponent` customer selection area
- Debounce operator (300ms) on input changes
- Dropdown list with customer name, phone, type
- Click to select, Escape to close
- Loading indicator during API call

**Key Files:**
- `BasketComponent` — customer search integration
- Custom autocomplete or Angular Material Autocomplete component

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket

### Followed By
- 13-2-inline-add-customer, 5-1-create-order-from-basket

---

## Definition of Done

- [ ] Phone autocomplete input on basket screen
- [ ] Debounced API call (300ms)
- [ ] Customer selection from dropdown
- [ ] No results state with "Add Customer" button
- [ ] Unit tests passing
