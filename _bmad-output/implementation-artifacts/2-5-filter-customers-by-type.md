# Story 2.5: Filter Customers by Type

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to filter customers by type (PERSON or COMPANY),  
So that I can view specific customer segments.

---

## Acceptance Criteria

### AC1: Filter by Type
**Given** I select a customer type filter  
**When** I apply the filter  
**Then** only customers of that type are displayed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?type=PERSON|COMPANY`
- Response: `PagedResponse<CustomerResponse>`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`

### Frontend (Angular)

**Components:**
- Type filter dropdown
- Combined with search

---

## Dependencies

- Preceded By: 2-1-add-new-customer
- Followed By: None

---

## Definition of Done

- [ ] Type filter parameter
- [ ] Frontend filter UI
- [ ] Unit tests passing
