# Story 2.3: Delete Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to delete a customer,  
So that I can remove obsolete records.

---

## Acceptance Criteria

### AC1: Delete Customer Without Orders
**Given** I select a customer with no associated orders  
**When** I delete the customer  
**Then** the customer is removed from the database  
**And** I see a success message

### AC2: Prevent Deletion With Orders
**Given** I try to delete a customer who has orders  
**When** I attempt deletion  
**Then** I see an error "Cannot delete customer with existing orders"  
**And** the customer is not deleted

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/customers/{id}` — returns 204 No Content

**Implementation:**
- Check for associated orders via order count query before deletion
- Return 409 Conflict if orders exist

**Key Files:**
- `CustomerController` — DELETE endpoint
- `CustomerService` — deletion logic with order existence check

### Frontend (Angular)

**Implementation:**
- Delete confirmation dialog before calling API
- Error handling for customers with orders

---

## Dependencies

### Preceded By
- 2-1-add-new-customer

### Followed By
- None

---

## Definition of Done

- [ ] `DELETE /api/v1/customers/{id}` endpoint
- [ ] Order existence check prevents deletion
- [ ] Confirmation dialog in frontend
- [ ] Unit tests passing
