# Story 8.2: XLSX Export

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to export inventory to XLSX,  
So that I can share inventory data externally.

---

## Acceptance Criteria

### AC1: Export XLSX
**Given** I request an export  
**When** the export processes  
**Then** an XLSX file is generated  
**And** stock is deducted on export

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/inventory` with type=EXPORT

**Files:**
- `backend/spring-boot/src/main/java/com/oms/inventory/InventoryController.java`

---

## Definition of Done

- [ ] XLSX export endpoint
- [ ] Export deduction logic
- [ ] Unit tests passing
