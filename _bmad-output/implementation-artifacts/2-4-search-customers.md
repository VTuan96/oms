# Story 2.4: Search Customers

**Epic:** 2 - Customer Management  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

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
**And** results are sorted by name

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?name={term}&phone={term}`
- Response: `PagedResponse<CustomerResponse>`

**Implementation:**
- Fuzzy search on name, email, phone
- Pagination (default 20 per page)
- Sort by name ascending

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerRepository.java`

### Frontend (Angular)

**Components:**
- Search input field
- Real-time search with debouncing
- Results list with pagination

**Files:**
- `frontend/angular/src/app/features/customers/customer-list/customer-list.component.ts`

---

## Dependencies

- Preceded By: 2-1-add-new-customer
- Followed By: None

---

## Definition of Done

- [ ] Search endpoint with filters
- [ ] Frontend search UI
- [ ] Pagination
- [ ] Unit tests passing
