# Release Notes & Command History — v1.1.0

---

## v1.1.0 — 2026-04-07

**Hibernate Column Mapping Fix**

Fixed JPA entity mapping conflicts in Order, Cart, and Basket entities that were causing Hibernate initialization errors.

### What's Fixed

**Entity Mapping Refactoring**
- Removed duplicate raw foreign key fields from Order, Cart, and Basket entities
- Refactored to use proper @ManyToOne relationship mappings with @JoinColumn annotations
- Updated service layer (OrderService, BasketService, ReportService) to access related entities through relationships
- All relationship functionality preserved with no breaking changes

**Database Migrations**
- V6: Add `status` column to `order` table

### Bug Details

Previously, entities had conflicting mappings where raw fields (e.g., `customerId`) without @Column annotations coexisted with @ManyToOne relationship mappings to the same physical column (e.g., `customer_id`). This caused Hibernate to raise MappingException: "Table [order] contains physical column name [customer_id] referred to by multiple logical column names: [customer_id], [customerId]".

The fix ensures each physical database column is mapped by exactly one logical column name, resolving the initialization error while preserving all relationship functionality.

---

## Command History

Hotfix applied directly after v1.0.0 — no dedicated spec phase. Entity mapping conflicts discovered during integration testing and resolved immediately.

**Files modified:**
- `Order.java`, `Cart.java`, `Basket.java` — removed duplicate raw FK fields, kept `@ManyToOne` mappings
- `OrderService.java`, `BasketService.java`, `ReportService.java` — updated to access related entities through relationships
- `V6__add_order_status.sql` — added `status` column to `order` table
