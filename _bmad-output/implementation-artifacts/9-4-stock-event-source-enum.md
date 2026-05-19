# Story 9.4: Stock Event Source Enum

**Epic:** 9 - History Tracking  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a system,  
I want to categorize stock events,  
So that users understand why stock changed.

---

## Acceptance Criteria

### AC1: Event Source Tracking
**Given** a stock change occurs  
**When** the event is recorded  
**Then** it is tagged with a source  
**And** the source is visible in history

---

## Technical Requirements

### Backend (Spring Boot)

**Enum:**
```java
public enum StockEventSource {
    INVENTORY_IMPORT,
    INVENTORY_EXPORT,
    ORDER_DEDUCTION,
    ORDER_CANCELLATION,
    VOUCHER_DEDUCTION,
    VOUCHER_REVERSAL
}
```

**Files:**
- `backend/spring-boot/src/main/java/com/oms/product/StockEventSource.java`

---

## Definition of Done

- [ ] StockEventSource enum
- [ ] Event creation on all stock changes
- [ ] Unit tests passing
