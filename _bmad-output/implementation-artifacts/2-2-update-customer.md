# Story 2.2: Update Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to update customer information,  
So that I can keep customer records current.

---

## Acceptance Criteria

### AC1: Update Customer
**Given** I select a customer to edit  
**When** I modify details and save  
**Then** the customer information is updated  
**And** I see a success message

### AC2: Prevent Duplicate Phone
**Given** I try to update a customer's phone to one that already exists  
**When** I save  
**Then** I see an error and changes are not saved

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PUT /api/v1/customers/{id}`
- Request: `CustomerRequest` (name, phone, email, address, type)
- Response: `ApiResponse<CustomerResponse>`

**Key Files:**
- `CustomerController` — PUT endpoint
- `CustomerService` — update logic, phone uniqueness check, `toResponse()` mapping

### Frontend (Angular)

**Components:**
- `CustomerFormComponent` — reused for edit mode, pre-populates form with existing data via route param `id`

---

## Dependencies

### Preceded By
- 2-1-add-new-customer

### Followed By
- None

---

## Definition of Done

- [ ] `PUT /api/v1/customers/{id}` endpoint with validation
- [ ] Phone uniqueness check on update
- [ ] Frontend form pre-population for edit mode
- [ ] Unit tests passing
