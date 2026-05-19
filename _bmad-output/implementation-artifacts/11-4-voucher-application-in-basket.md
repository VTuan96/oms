# Story 11.4: Voucher Application in Basket

**Epic:** 11 - Voucher System  
**Status:** ready-for-dev  
**Created:** 2026-05-19  
**Last Updated:** 2026-05-19

---

## Story Statement

As a user,  
I want to apply vouchers to individual basket items,  
So that discounts apply to specific products.

---

## Acceptance Criteria

### AC1: Apply Voucher to Basket Item
**Given** I have items in my basket  
**When** I apply a voucher to one item  
**Then** only that item is discounted  
**And** the discount amount is calculated based on voucher type (FIXED or PERCENTAGE)

### AC2: Remove Applied Voucher
**Given** I have a voucher applied to a basket item  
**When** I remove the voucher  
**Then** the discount is removed  
**And** the item price returns to original

### AC3: Voucher Application Snapshot
**Given** I apply a voucher to a basket item  
**When** the voucher is applied  
**Then** an immutable VoucherApplication snapshot is created  
**And** it stores: voucherCode, voucherType, discountAmount, originalPrice

### AC4: Stock Validation for FREE_PRODUCT Vouchers
**Given** I apply a FREE_PRODUCT voucher  
**When** the application is processed  
**Then** stock is validated for the free product  
**And** stock is decremented upon successful application

---

## Technical Requirements

### Backend (Spring Boot)

**API Endpoints:**
- `POST /api/v1/baskets/{basketId}/items/{itemId}/vouchers` - Apply voucher to basket item
  - Request: `{ "voucherCode": "string" }`
  - Response: `BasketItemResponse` with applied voucher details
  
- `DELETE /api/v1/baskets/{basketId}/items/{itemId}/vouchers/{voucherApplicationId}` - Remove voucher from basket item
  - Response: `204 No Content`

**Entities:**

**VoucherApplication.java** (NEW)
```java
@Entity
public class VoucherApplication {
    @Id
    private String id;  // UUID
    
    private String voucherCode;
    private VoucherType voucherType;  // DISCOUNT, FREE_PRODUCT
    private DiscountType discountType;  // FIXED, PERCENTAGE (for DISCOUNT vouchers)
    private Integer discountAmount;  // Fixed amount or percentage value
    private Integer originalPrice;  // Price before discount
    
    // For FREE_PRODUCT vouchers
    private String freeProductId;
    private String freeVariantId;
    private Integer freeProductQuantity;
    
    // Relationships
    private String basketItemId;  // FK to basket item
    private String voucherId;  // FK to voucher
    
    private LocalDateTime appliedAt;
}
```

**Voucher.java** (UPDATE)
- Add status field: ACTIVE, USED, EXPIRED
- Add validation date range
- Add type-specific fields for DISCOUNT and FREE_PRODUCT

**BasketItem.java** (UPDATE)
- Add relationship to VoucherApplication
- Add calculated field: discountedPrice

**Files to Create/Update:**
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherApplication.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherApplicationRepository.java` (NEW)
- `backend/spring-boot/src/main/java/com/oms/voucher/Voucher.java` (UPDATE - add status, validity dates)
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherService.java` (UPDATE - apply/remove logic)
- `backend/spring-boot/src/main/java/com/oms/voucher/VoucherController.java` (UPDATE - new endpoints)
- `backend/spring-boot/src/main/java/com/oms/basket/BasketItem.java` (UPDATE - add voucher relationship)
- `backend/spring-boot/src/main/java/com/oms/basket/BasketService.java` (UPDATE - calculate totals with vouchers)
- `backend/spring-boot/src/main/java/com/oms/product/ProductStockEvent.java` (UPDATE - add VOUCHER_DEDUCTION source)

**Business Logic:**

1. **Apply Voucher:**
   - Validate voucher exists and is ACTIVE
   - Validate voucher not expired
   - For DISCOUNT vouchers:
     - Calculate discount based on type (FIXED or PERCENTAGE)
     - Ensure discount doesn't exceed item price
   - For FREE_PRODUCT vouchers:
     - Validate free product exists and has stock
     - Decrement stock for free product
     - Create ProductStockEvent with VOUCHER_DEDUCTION source
   - Create VoucherApplication snapshot
   - Update voucher status to USED
   - Update basket item with discounted price

2. **Remove Voucher:**
   - Validate VoucherApplication exists
   - For FREE_PRODUCT vouchers:
     - Restore stock for free product
     - Create ProductStockEvent with VOUCHER_REVERSAL source
   - Delete VoucherApplication
   - Reset voucher status to ACTIVE
   - Recalculate basket item price

3. **Basket Totals Calculation:**
   - Sum of all item prices after discounts
   - Display original price with strikethrough in UI

### Frontend (Angular)

**Component Updates:**
- `frontend/angular/src/app/features/basket/basket/basket.component.ts` (UPDATE)
- `frontend/angular/src/app/features/basket/basket/basket.component.html` (UPDATE)

**New Components:**
- `frontend/angular/src/app/features/basket/voucher-application/` (NEW)
  - Voucher input field with autocomplete
  - Apply/Remove voucher buttons
  - Display applied voucher with discount details

**Service Updates:**
- `frontend/angular/src/app/features/basket/basket.service.ts` (UPDATE)
  - `applyVoucher(basketId, itemId, voucherCode)`
  - `removeVoucher(basketId, itemId, voucherApplicationId)`

**UI Requirements:**
- Show voucher input field per basket item
- Display applied voucher code and discount amount
- Show original price with strikethrough when voucher applied
- Show discounted price prominently
- Allow removing applied voucher
- Validate voucher code before applying
- Show loading state during API calls
- Display error messages for invalid/expired vouchers

**Files to Create/Update:**
- `frontend/angular/src/app/features/basket/basket.service.ts` (UPDATE)
- `frontend/angular/src/app/features/basket/basket/basket.component.ts` (UPDATE)
- `frontend/angular/src/app/features/basket/basket/basket.component.html` (UPDATE)
- `frontend/angular/src/app/features/vouchers/voucher.model.ts` (UPDATE - add VoucherApplication interface)
- `frontend/angular/src/app/features/basket/basket.model.ts` (UPDATE - add voucherApplication field)

---

## Architecture Compliance

### Security Requirements
- All endpoints require valid JWT token
- Users can only modify their own basket vouchers

### API Patterns
- REST endpoints: `POST /api/v1/baskets/{id}/items/{id}/vouchers`
- Error format: `ApiError {status, message, timestamp, errors[]}`
- Response includes updated basket item with voucher details

### Data Formats
- Prices: Integer (cents/smallest unit)
- UUIDs: String format
- Dates: ISO 8601 string
- Enums: Serialized as strings (DISCOUNT, FREE_PRODUCT, FIXED, PERCENTAGE)

### Database Schema
- New table: `voucher_application` (id, voucher_code, voucher_type, discount_type, discount_amount, original_price, free_product_id, free_variant_id, free_product_quantity, basket_item_id, voucher_id, applied_at)
- Update table: `voucher` (add status, valid_from, valid_until, discount_type, discount_value, free_product_id, free_variant_id, free_product_quantity)
- Flyway migration required: `V20__add_voucher_application.sql`

---

## Testing Requirements

### Backend Tests
- Unit tests for VoucherService.applyVoucher()
- Unit tests for VoucherService.removeVoucher()
- Test DISCOUNT voucher calculation (FIXED and PERCENTAGE)
- Test FREE_PRODUCT voucher stock deduction
- Test voucher reversal on removal
- Test validation: expired vouchers, already used vouchers
- Test concurrent voucher applications (race conditions)

### Frontend Tests
- Unit tests for BasketService voucher methods
- Test voucher input validation
- Test UI state changes when voucher applied/removed
- Test error handling for invalid vouchers
- E2E tests for complete voucher application flow

### Integration Tests
- End-to-end voucher application and removal
- Verify stock changes for FREE_PRODUCT vouchers
- Verify VoucherApplication snapshots are immutable
- Verify basket totals calculation with multiple vouchers

---

## Dependencies

### Preceded By
- 4-1-add-product-to-basket (Basket system must exist)
- 4-2-view-basket-contents (Basket UI must exist)
- 11-1-voucher-crud (Voucher management must exist)
- 11-2-discount-vouchers (DISCOUNT voucher type must exist)
- 11-3-free-product-vouchers (FREE_PRODUCT voucher type must exist)

### Followed By
- 11-5-deferred-gift-selection (Builds on voucher application)
- 11-6-voucher-carry-through-to-orders (Voucher applications carry to orders)
- 11-7-voucher-reversal-on-cancellation (Reversal logic)

---

## Implementation Notes

### Backend Implementation
1. Create VoucherApplication entity with immutable snapshot fields
2. Update Voucher entity with status and type-specific fields
3. Implement VoucherService.applyVoucher() with validation logic
4. Implement VoucherService.removeVoucher() with reversal logic
5. Update BasketService to calculate totals with voucher discounts
6. Add ProductStockEvent creation for FREE_PRODUCT vouchers
7. Create Flyway migration for new table and columns

### Frontend Implementation
1. Update Basket model to include voucherApplication field
2. Add voucher input field to each basket item row
3. Implement voucher application UI with validation
4. Show discounted prices with original price strikethrough
5. Implement voucher removal functionality
6. Update basket total calculation display

### Key Considerations
- VoucherApplication is immutable - never update after creation
- Always store original price snapshot for reference
- Handle race conditions when multiple users try to use same voucher
- FREE_PRODUCT vouchers require stock validation and tracking
- Stock events must be created for audit trail
- Consider performance: calculate basket totals efficiently

### Edge Cases
- Voucher expires between application and order creation
- Product price changes after voucher application
- Insufficient stock for FREE_PRODUCT voucher
- Multiple vouchers on same item (should be prevented)
- Voucher removal after order creation (handled in Story 11.7)

---

## Definition of Done

- [ ] VoucherApplication entity and repository created
- [ ] Apply voucher endpoint implemented with validation
- [ ] Remove voucher endpoint implemented with reversal logic
- [ ] DISCOUNT voucher calculation working (FIXED and PERCENTAGE)
- [ ] FREE_PRODUCT voucher stock handling working
- [ ] ProductStockEvent created for voucher operations
- [ ] Frontend UI for voucher application implemented
- [ ] Frontend UI for voucher removal implemented
- [ ] Basket totals calculation updated for discounts
- [ ] Unit tests passing (70%+ coverage)
- [ ] Integration tests passing
- [ ] Code review approved
- [ ] Story status updated to "done" in sprint-status.yaml
