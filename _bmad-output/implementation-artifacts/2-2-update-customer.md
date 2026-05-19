# Story 2.2: Update Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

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

### AC2: Prevent Duplicate Email
**Given** I try to update to a duplicate email  
**When** I save  
**Then** I see an error and changes are not saved

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `PUT /api/v1/customers/{id}`
- Request: `CustomerRequest`
- Response: `CustomerResponse`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerService.java`

### Frontend (Angular)

**Components:**
- Reuse customer form component for edit mode
- Pre-populate form with existing data

**Files:**
- `frontend/angular/src/app/features/customers/customer-form/customer-form.component.ts`

---

## Dependencies

- Preceded By: 2-1-add-new-customer
- Followed By: None

---

## Definition of Done

- [ ] Update customer endpoint
- [ ] Edit form pre-population
- [ ] Unit tests passing
