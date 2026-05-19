# Story 13.1: Phone Autocomplete Search

**Epic:** 13 - Basket Customer Search Enhancement  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to search customers by phone number,  
So that I can quickly find and select a customer for the basket.

---

## Acceptance Criteria

### AC1: Phone Search
**Given** I am on the basket screen  
**When** I start typing a phone number  
**Then** autocomplete suggestions appear  
**And** the input is debounced

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers?phone={term}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/customer/CustomerController.java`

### Frontend (Angular)

**Components:**
- Autocomplete input with debouncing

**Files:**
- `frontend/angular/src/app/features/basket/basket.component.ts`

---

## Definition of Done

- [ ] Phone search endpoint
- [ ] Autocomplete UI
- [ ] Debouncing
- [ ] Unit tests passing
