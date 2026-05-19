# Story 2.3: Delete Customer

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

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

### AC2: Prevent Deletion With Orders
**Given** I try to delete a customer with orders  
**When** I attempt deletion  
**Then** I see an error and deletion is prevented

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `DELETE /api/v1/customers/{id}`
- Returns: 204 No Content

**Implementation:**
- Check for associated orders before deletion
- Return error if orders exist

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerService.java`

### Frontend (Angular)

**Components:**
- Delete confirmation dialog
- Error handling for customers with orders

---

## Dependencies

- Preceded By: 2-1-add-new-customer
- Followed By: None

---

## Definition of Done

- [ ] Delete customer endpoint
- [ ] Order existence check
- [ ] Confirmation dialog
- [ ] Unit tests passing
