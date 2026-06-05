# Story 2.1: Add New Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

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
**Then** the customer is added to the database with UUID id  
**And** I see a success message

### AC2: Validation Errors
**Given** I enter invalid data (missing name, missing phone, invalid email format)  
**When** I try to save  
**Then** I see validation errors and the customer is not saved

### AC3: Duplicate Phone Prevention
**Given** a customer with phone "0123456789" already exists  
**When** I try to create another customer with the same phone  
**Then** I see an error and the customer is not created

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/customers`
- Request: `{ "name": "string", "phone": "string", "email": "string", "address": "string", "type": "PERSON|COMPANY" }`
- Response: `ApiResponse<CustomerResponse>` wrapping `CustomerResponse`

**Entities:**
- `Customer` — id (CHAR(36) UUID, @PrePersist generator), name, phone (unique), email, address, type (enum `CustomerType`: PERSON, COMPANY), currentPoint (int, default 0), lifetimePoint (int, default 0), createdAt

**Implementation:**
- Bean Validation: `@NotBlank` on name and phone, `@Email` on email
- `CustomerSpecification` for JPA query building
- Response wrapped in `ApiResponse<T>` with `{ "data": { ... } }` format

**Key Files:**
- `CustomerController` — REST endpoints
- `CustomerService` — business logic, `toResponse()` mapping
- `CustomerRepository` — extends `JpaRepository<Customer, String>`
- `CustomerRequest` / `CustomerResponse` DTOs in `dto/` subpackage

### Frontend (Angular)

**Components:**
- `CustomerFormComponent` — reactive form with name, phone, email, address fields, type selector (PERSON/COMPANY dropdown)
- `CustomerListComponent` — table view with add button

**Model:**
- `customer.model.ts` — `Customer` interface with `currentPoint: number`, `lifetimePoint: number`

---

## Dependencies

### Preceded By
- 1-1-user-login

### Followed By
- 2-2-update-customer, 2-3-delete-customer, 2-6-view-customer-order-history

---

## Definition of Done

- [ ] `POST /api/v1/customers` endpoint with validation
- [ ] Phone uniqueness check
- [ ] Frontend form with reactive validation
- [ ] Unit tests passing
