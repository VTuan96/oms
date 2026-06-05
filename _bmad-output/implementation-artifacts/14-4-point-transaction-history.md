# Story 14.4: Point Transaction History

**Epic:** 14 - Loyalty Point System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-06-05

---

## Story Statement

As a user,  
I want to view a customer's point transaction history,  
So that I can audit all point changes and understand their balance.

---

## Acceptance Criteria

### AC1: View Transaction History
**Given** I select a customer and click "View Points History"  
**When** the history loads  
**Then** I see all point transactions with: type (EARN/DEDUCT/ADJUST/REVERSE), point change (+/-), balance after, description, status, timestamp

### AC2: Paginated Results
**Given** a customer has many transactions  
**When** I view the history  
**Then** results are paginated (default 20 per page) and sorted by most recent first

### AC3: Modal Display
**Given** I am on the customer detail screen  
**When** I click "View Points History"  
**Then** a modal opens showing the transaction table

### AC4: Transaction Type Display
**Given** the transaction history is displayed  
**When** I look at the type column  
**Then** EARN shows green, DEDUCT/REVERSE shows red, ADJUST shows blue

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoint:**
- `GET /api/v1/customers/{customerId}/points/history?page={n}&size={n}`
- Response: `PagedResponse<PointTransactionResponse>`

**DTOs:**
- `PointTransactionResponse` — id, customerId, orderId (nullable), type, pointChange, balanceAfter, description, status, createdAt, createdBy

**Implementation:**
- `LoyaltyController` — paginated endpoint for point transaction history
- `PointTransactionRepository.findByCustomerIdOrderByCreatedAtDesc()` with pagination

**Key Files:**
- `LoyaltyController` — GET history endpoint
- `LoyaltyService` — `getTransactionHistory()` method
- `PointTransactionRepository` — paginated query

### Frontend (Angular)

**Components:**
- `PointTransactionHistoryComponent` — modal triggered from customer detail
- Table with columns: type (colored badge), point change (+/-), balance after, description, date
- Pagination controls within modal

---

## Dependencies

### Preceded By
- 14-1-customer-point-fields-db

### Followed By
- None

---

## Definition of Done

- [ ] `GET /api/v1/customers/{id}/points/history` with pagination
- [ ] Sorted by date descending
- [ ] Transaction type colored badges
- [ ] Frontend points history modal
- [ ] Unit tests passing
