# Story 7.1: Order Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to generate order summary reports,  
So that I can analyze sales by date range and customer.

---

## Acceptance Criteria

### AC1: Generate Order Report
**Given** I am on the reports screen  
**When** I select the Orders tab  
**Then** I see order data with date range, customer, and total revenue

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/orders?from={date}&to={date}&statuses={list}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/report/ReportController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/reports/reports.component.ts`

---

## Definition of Done

- [ ] Order report endpoint
- [ ] Frontend report UI
- [ ] Unit tests passing
