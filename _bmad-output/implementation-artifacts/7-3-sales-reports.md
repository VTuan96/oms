# Story 7.3: Sales Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to generate sales reports,  
So that I can identify top-selling products.

---

## Acceptance Criteria

### AC1: Generate Sales Report
**Given** I am on the reports screen  
**When** I select the Sales tab  
**Then** I see product name, code, and totalSold

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/sales?from={date}&to={date}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/report/ReportController.java`

---

## Definition of Done

- [ ] Sales report endpoint
- [ ] Frontend report UI
- [ ] Unit tests passing
