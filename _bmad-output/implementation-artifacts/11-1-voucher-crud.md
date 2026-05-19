# Story 11.1: Voucher CRUD

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to create and manage vouchers,  
So that I can offer promotions to customers.

---

## Acceptance Criteria

### AC1: Create Voucher
**Given** I am on the voucher management screen  
**When** I create a voucher with unique code, type, and validity  
**Then** the voucher is saved

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/vouchers`
- `GET /api/v1/vouchers`
- `GET /api/v1/vouchers/{id}`
- `PUT /api/v1/vouchers/{id}`
- `DELETE /api/v1/vouchers/{id}`

**Files:**
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherController.java`

---

## Definition of Done

- [ ] Voucher CRUD endpoints
- [ ] Frontend voucher management UI
- [ ] Unit tests passing
