# Story 8.3: Inventory Record List

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to view inventory records,  
So that I can see import/export history.

---

## Acceptance Criteria

### AC1: View Records
**Given** I am on the inventory screen  
**When** I view the list  
**Then** I see all inventory records with details

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/inventory`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/inventory/InventoryController.java`

### Frontend (Angular)

**Files:**
- `frontend/angular/src/app/features/inventory/inventory-list/inventory-list.component.ts`

---

## Definition of Done

- [ ] List inventory records
- [ ] Frontend list UI
- [ ] Unit tests passing
