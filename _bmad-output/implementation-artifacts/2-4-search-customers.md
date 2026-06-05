# Story 2.4: Search Customers

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to search customers by name, email, or phone,  
So that I can quickly find specific customers.

---

## Acceptance Criteria

### AC1: Search by Name, Email, or Phone
**Given** I enter a search term  
**When** I search  
**Then** matching customers are displayed  
**And** results are sorted by name ascending

### AC2: Pagination
**Given** there are more than 20 matching customers  
**When** I view results  
**Then** results are paginated (default 20 per page)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?name={term}&phone={term}&page={n}&size={n}`
- Response: `PagedResponse<CustomerResponse>`

**Implementation:**
- `CustomerSpecification` builds JPA criteria queries for name, email, phone fuzzy search
- Pagination with default page size 20
- Sort by name ascending

**Key Files:**
- `CustomerController` — GET list endpoint with query params
- `CustomerSpecification` — JPA Specification for dynamic filtering
- `CustomerRepository` — extends `JpaRepository<Customer, String>` + `JpaSpecificationExecutor<Customer>`

### Frontend (Angular)

**Components:**
- `CustomerListComponent` — search input, results table with pagination

---

## Dependencies

### Preceded By
- 2-1-add-new-customer

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/customers` with name/phone search params
- [ ] Pagination (default 20/page)
- [ ] Frontend search input with debouncing
- [ ] Unit tests passing
