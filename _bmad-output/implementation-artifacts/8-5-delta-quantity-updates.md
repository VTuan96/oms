# Story 8.5: Delta Quantity Updates

**Epic:** 8 - Inventory XLSX Import/Export  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want imports to add to existing stock,  
So that I can process multiple import files over time.

---

## Acceptance Criteria

### AC1: Delta Updates
**Given** a product has existing stock  
**When** I import a file with that product  
**Then** the stock quantity is incremented  
**And** the change is logged as an inventory event

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Add import quantity to existing stock
- Create InventoryRow snapshot
- Log stock change event

**Files:**
- `backend/spring-boot/src/main/java/com/oms/inventory/InventoryService.java`

---

## Definition of Done

- [ ] Delta update logic
- [ ] InventoryRow snapshots
- [ ] Unit tests passing
