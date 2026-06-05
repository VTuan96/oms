# Story 4.5: Basket Persistence

**Epic:** 4 - Basket System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want my basket to persist during my session,  
So that I don't lose my selections when I navigate away.

---

## Acceptance Criteria

### AC1: Persist Across Navigation
**Given** I add items to my basket  
**When** I navigate to another screen (products, orders, etc.) and return  
**Then** my basket contents are preserved with all items intact

### AC2: Persist Across Browser Sessions
**Given** I have items in my basket  
**When** I close the browser and reopen the application  
**Then** my basket contents are restored from the database

### AC3: Clear on Order Creation
**Given** I have items in my basket  
**When** I create an order from the basket  
**Then** all basket items are cleared after successful order creation

### AC4: Per-Customer Basket
**Given** the system supports one basket per customer  
**When** I switch customer context  
**Then** the basket shows items for the currently selected customer

---

## Technical Requirements

### Backend (Spring Boot)

**Implementation:**
- Basket stored in database (`basket` table), not in session or localStorage
- `BasketService` loads basket by customer ID on each request
- One basket per customer — `BasketRepository.findByCustomerId()`
- Basket cleared after successful order creation in `BasketService.convertToOrder()`

**Key Files:**
- `BasketService` — `findByCustomerId()`, basket creation on first item
- `BasketRepository` — `findByCustomerId(String customerId)` query method

### Frontend (Angular)

**Implementation:**
- Basket loaded from backend on app initialization (not localStorage)
- `AuthService` triggers basket load after login
- Basket cleared in frontend after successful order creation response
- No localStorage/sessionStorage for basket data — server-side persistence only

**Key Files:**
- `BasketService` (frontend) — `loadBasket()` called on login, `clearBasket()` called after order creation

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket

### Followed By
- 5-1-create-order-from-basket

---

## Definition of Done

- [ ] Basket persisted in database per customer
- [ ] Survives navigation and browser restart
- [ ] Cleared after successful order creation
- [ ] Frontend loads basket from backend on login
- [ ] Unit tests passing
