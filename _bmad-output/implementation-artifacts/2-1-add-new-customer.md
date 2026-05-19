# Story 2.1: Add New Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to add a new customer,  
So that I can store customer information for future orders.

---

## Acceptance Criteria

### AC1: Create Customer with Valid Data
**Given** I am on the customer management screen  
**When** I enter valid customer details (name, phone, email, address, type) and save  
**Then** the customer is added to the database  
**And** I see a success message

### AC2: Validation Errors
**Given** I enter invalid data (missing required fields or invalid email)  
**When** I try to save  
**Then** I see validation errors and customer is not saved

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/customers`
- Request: `{ "name": "string", "phone": "string", "email": "string", "address": "string", "type": "PERSON|COMPANY" }`
- Response: `CustomerResponse`

**Implementation:**
- Customer entity with UUID id
- Bean validation (@NotBlank, @Email)
- Email uniqueness check
- Enum type: PERSON, COMPANY

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/Customer.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerService.java`

### Frontend (Angular)

**Components:**
- Customer form with reactive forms
- Validation: required fields, email format
- Type selector (PERSON/COMPANY)

**Files:**
- `frontend/angular/src/app/features/customers/customer-form/customer-form.component.ts`

---

## Dependencies

- Preceded By: 1-1-user-login
- Followed By: 2-2-update-customer, 2-3-delete-customer

---

## Definition of Done

- [ ] Create customer endpoint
- [ ] Frontend form with validation
- [ ] Email uniqueness check
- [ ] Unit tests passing
