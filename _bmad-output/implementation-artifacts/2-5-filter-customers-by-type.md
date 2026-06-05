# Story 2.5: Filter Customers by Type

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to filter customers by type (PERSON or COMPANY),  
So that I can view specific customer segments.

---

## Acceptance Criteria

### AC1: Filter by Type
**Given** I select a customer type filter (PERSON or COMPANY)  
**When** I apply the filter  
**Then** only customers of that type are displayed

### AC2: Combined with Search
**Given** I have a search term and a type filter active  
**When** I view results  
**Then** results match both the search term and the type filter

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?type=PERSON|COMPANY` — combined with search params
- Response: `PagedResponse<CustomerResponse>`

**Implementation:**
- `CustomerSpecification` adds type predicate when `type` query param is present
- Enum `CustomerType` serialized as string: `PERSON`, `COMPANY`

### Frontend (Angular)

**Components:**
- Type filter dropdown in `CustomerListComponent`
- Combined with search input

---

## Dependencies

### Preceded By
- 2-1-add-new-customer

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/customers?type=` filter parameter
- [ ] Frontend type filter dropdown
- [ ] Combined search + filter
- [ ] Unit tests passing
