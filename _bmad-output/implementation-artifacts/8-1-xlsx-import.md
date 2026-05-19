# Story 8.1: XLSX Import

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to import inventory from XLSX files,  
So that I can update stock levels in bulk.

---

## Acceptance Criteria

### AC1: Import XLSX
**Given** I upload an XLSX file  
**When** the import processes  
**Then** products and variants are created or updated  
**And** stock quantities are incremented (delta-based)

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `POST /api/v1/inventory` (multipart/form-data)
- Request: metadata JSON + XLSX file
- Column mapping: col 2=product_code, col 3=product_name, col 6=type, col 7=price, col 10=cost_price

**Files:**
- `backend/spring-boot/src/main/java/com/oms/inventory/InventoryController.java`
- `backend/spring-boot/src/main/java/com/oms/inventory/InventoryService.java`

---

## Definition of Done

- [ ] XLSX import endpoint
- [ ] Delta-based quantity updates
- [ ] Unit tests passing
