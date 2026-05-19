# Story 7.6: Order Status Filters

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to filter orders by status,  
So that I can view specific order states.

---

## Acceptance Criteria

### AC1: Status Filter
**Given** I am on the Orders report tab  
**When** I select status chips (Confirmed, Cancelled, Returned)  
**Then** only orders with matching statuses are displayed

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/orders?statuses={list}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/report/ReportController.java`

### Frontend (Angular)

**Components:**
- Multi-select status filter chips

---

## Definition of Done

- [ ] Status filter endpoint
- [ ] Frontend status chips
- [ ] Unit tests passing
