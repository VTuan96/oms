# Story 7.2: Inventory Reports

**Epic:** 7 - Reporting & Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to generate inventory reports,  
So that I can see stock levels and product data.

---

## Acceptance Criteria

### AC1: Generate Inventory Report
**Given** I am on the reports screen  
**When** I select the Inventory tab  
**Then** I see stock levels for all products

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/reports/inventory`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/report/ReportController.java`

---

## Definition of Done

- [ ] Inventory report endpoint
- [ ] Frontend report UI
- [ ] Unit tests passing
