---
stepsCompleted: ["step-01-validate-prerequisites", "step-02-design-epics", "step-03-create-stories", "step-04-implementation-complete"]
inputDocuments: ["prd.md", "architecture.md"]
implementationStatus: "COMPLETE"
totalEpics: 14
completedEpics: 14 (Phase 2 stories appended)
lastUpdated: "2026-06-17"
---

# OMS-Web-v2 - Epic Breakdown

## Overview

This document provides the complete epic and story breakdown for OMS-Web-v2, decomposing the requirements from the PRD, UX Design if it exists, and Architecture requirements into implementable stories.

## Requirements Inventory

### Functional Requirements

FR1: System SHALL authenticate users via email and password, validate credentials against the User table, return JWT token on successful authentication, reject invalid credentials with descriptive error message, enforce password hashing using BCrypt with minimum 10 rounds.

FR2: System SHALL maintain JWT tokens with 24-hour expiration, support token refresh without re-authentication, invalidate tokens on logout, prevent access to protected resources without valid token.

FR3: System SHALL allow administrators to create new user accounts, allow users to update their own profile information, prevent duplicate email addresses, support user deactivation (soft delete).

FR4: System SHALL support creating new customer records with name, phone, email, address, and type (PERSON/COMPANY), support reading/viewing customer details, support updating customer information, support deleting customer records (with cascade handling for related orders), validate email format and required fields.

FR5: System SHALL search customers by name, email, or phone number, filter customers by type (PERSON or COMPANY), support pagination for large result sets (default 20 per page), return results sorted by name (ascending).

FR6: System SHALL display all orders associated with a customer, show order totals and dates, allow drilling down to order details and line items.

FR7: System SHALL support creating new products with name, code, price (integer), and stock quantity, support reading/viewing product details, support updating product information including price and stock, support deleting products (with validation for orders containing product), enforce unique product codes.

FR8: System SHALL search products by name or code, filter products by stock availability (in stock / low stock / out of stock), support pagination for large product catalogs, return results sorted by name (ascending).

FR9: System SHALL display current stock levels for all products, track stock changes when orders are created, prevent orders for out-of-stock products, support stock adjustment operations.

FR10: System SHALL allow creating new orders for a selected customer, support adding multiple line items (products) to an order, calculate order totals (totalPrice, totalQuantity) automatically, validate that products are in stock before adding to order, store order with date (current date) and optional note field, persist order and associated line items atomically.

FR11: System SHALL display all orders with customer name, date, total price, and status, search orders by order ID or customer name, filter orders by date range, support pagination for large order lists, display order details including all line items with product names and prices.

FR12: System SHALL display all line items for a given order, show product name, quantity, price per unit, and line total, support updating line item quantity (with stock validation), support removing line items from order, recalculate order totals when line items change.

FR13: System SHALL prevent modification of finalized orders, support order status tracking (draft / confirmed / shipped / completed), generate order confirmation with all details.

FR14: System SHALL allow users to add products to a temporary basket, display basket contents with product details, support clearing the entire basket, support removing individual items from basket, allow converting basket contents to a formal order.

FR15: System SHALL persist basket state per user session, clear basket on logout, support basket recovery if session is interrupted.

FR16: System SHALL validate all user inputs before persistence, enforce required fields (name, email, product code, etc.), validate email format using standard regex, validate phone number format, validate numeric fields (price, quantity, stock) are non-negative integers.

FR17: System SHALL prevent duplicate customer emails, prevent duplicate product codes, prevent orders with zero line items, prevent negative prices or quantities, enforce stock availability before order confirmation.

FR18: System SHALL maintain referential integrity (no orphaned orders/line items), ensure order totals match sum of line items, prevent concurrent modification conflicts.

FR19: System SHALL generate order summary report (date range, customer, total revenue), export order data to CSV format, support filtering reports by date range and customer.

FR20: System SHALL generate inventory report showing stock levels, generate sales report showing top-selling products, export product data to CSV format.

FR21: System SHALL support creating vouchers with a unique code, type (DISCOUNT / FREE_PRODUCT), status (ACTIVE / USED / EXPIRED), validity date range, and type-specific fields (discountType: FIXED/PERCENTAGE, discountValue, freeProductId, freeVariantId, freeProductQuantity), support listing, viewing, and updating vouchers, enforce unique voucher codes.

FR22: System SHALL allow applying a voucher to an individual basket item, DISCOUNT vouchers reduce the item price by the configured fixed or percentage amount, FREE_PRODUCT vouchers add a zero-price basket item and decrement stock, store an immutable benefit snapshot (VoucherApplication) at application time, support removing an applied voucher from a basket item.

FR23: System SHALL support deferred gift selection for FREE_PRODUCT vouchers (no freeProductId set) with a gift category (CONTACT_LENS or ACCESSORIES), allow selecting the specific product (and variant for CONTACT_LENS) at basket application time, store the selected product snapshot in VoucherApplication.

FR24: System SHALL carry voucher applications through to the created order and make them visible in order details, reverse voucher effects on order cancellation: stock restored, VoucherApplication removed, voucher status reset, return voucherApplication data per cart item (voucherCode, voucherType, discountAmount, originalPrice) in order detail API.

FR25: System SHALL support importing inventory records from XLSX files using delta-based quantity updates, read product metadata from fixed columns: col 2=product_code, col 3=product_name, col 6=type, col 7=price, col 10=cost_price, create or update products and variants as needed, snapshot each import row as an InventoryRow (price, cost_price, type at import time).

FR26: System SHALL support exporting inventory records to XLSX with column layout: col 2=product_code, col 4=power, col 5=quantity, col 6=type, subtract stock on export (export deduction), calculate total_value as sum of column 11 Ã— 1000.

FR27: System SHALL list inventory records with detail view, provide a downloadable XLSX template, default type=IMPORT and date=today when not provided, accept an optional date (LocalDateTime, defaults to now) in CreateOrderRequest.

FR28: System SHALL support English and Vietnamese languages, allow switching language via a navbar control without page reload, persist selected language across sessions via localStorage, update HTML lang attribute dynamically on language change.

FR29: System SHALL externalize all UI text into per-feature JSON translation files, default to Vietnamese, locate files at src/assets/i18n/ (en.json, vi.json).

FR30: System SHALL provide GET /api/customers/{id}/orders returning all orders for a customer, display a customer order history modal.

FR31: System SHALL record status change events in an OrderStatusEvent entity, provide GET /api/orders/{id}/history returning the status event log, display an order status history modal, allow navigating to order details from history entries.

FR32: System SHALL record stock change events in a ProductStockEvent entity with StockEventSource enum (INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL), provide GET /api/products/{id}/history returning the stock event log, display a product inventory history modal.

FR33: Products SHALL have a type field: CONTACT_LENS or ACCESSORIES, CONTACT_LENS products use per-power variants (ProductVariant entity) with power values 0â€“8 in 0.5 increments, ACCESSORIES products use a direct total_quantity field, UI forms adapt displayed fields based on product type.

FR34: Products SHALL support attributes JSON map and metadata JSON map, packaging_color metadata stores a hex color value with color picker in product form, CONTACT_LENS products support dia, gdia, and gdia_type fields with validation, CRUD, XLSX, and filter support.

FR35: Basket SHALL support selecting a specific power variant for CONTACT_LENS products, Orders store the selected variant.

FR36: Reports SHALL include a Sales tab with GET /api/v1/reports/sales and CSV export (GET /api/v1/reports/sales/export), Sales table shows product name, code, and totalSold.

FR37: Orders and Sales report tabs SHALL provide predefined date range buttons: This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date, Custom Year, auto-trigger report on selection, highlight active filter.

FR38: Orders report tab SHALL provide multi-select status filter chips: Confirmed, Cancelled, Returned, backend GET /api/v1/reports/orders accepts repeatable statuses query parameter, CSV export respects filter, Orders tab supports display mode toggle: Customers view vs. Orders view (flat individual order rows).

FR39: Basket customer selection SHALL use a phone-number autocomplete search input instead of a dropdown, call GET /api/v1/customers?phone={term} with debouncing, display results in autocomplete dropdown.

FR40: Basket SHALL provide an inline "Add Customer" modal accessible from the search input, automatically select new customer on successful creation.


FR55: System SHALL add currentPoint (INT, DEFAULT 0) and lifetimePoint (INT, DEFAULT 0) fields to the Customer entity for tracking point balances.

FR56: System SHALL earn points when an order transitions from DRAFT to CONFIRMED. Points earned = order.totalPrice. Both currentPoint and lifetimePoint increase. A PointTransaction (type=EARN) is created. Idempotency enforced via order.orderPointStatus (PENDING - System SHALL ensure lifetimePoint never decreases. Only currentPoint is reduced during point reversal or deduction.

FR58: System SHALL reverse earned points when a confirmed order transitions to RETURNED. Points deducted from currentPoint only. PointTransaction (type=REVERSE) created. Original EARN marked REVERSED. Idempotency via orderPointStatus (EARNED - System SHALL allow administrators to manually adjust customer points (positive/negative) with required description. PointTransaction recorded. Negative balance prevented. Positive adjustments affect both currentPoint and lifetimePoint; negative adjustments affect currentPoint only.

FR60: System SHALL provide paginated point transaction history per customer, sorted by most recent first, with type, amount, balance after, description, status, and timestamp.

FR61: System SHALL use pessimistic locking (SELECT FOR UPDATE) on customer rows during point mutations, with @Retryable on CannotAcquireLockException (3 retries, 50ms backoff).

FR1.4: System SHALL restrict settings API endpoints to ADMIN role via @PreAuthorize("hasRole('ADMIN')"). Non-admin users receive 403 Forbidden. Settings navbar link hidden for non-admin users.

FR1.5: System settings SHALL be stored in a system_setting key-value table with category, description, and validation_rule. Settings cached in-memory, invalidated on save. GET /api/v1/settings?category=X lists by category. PUT /api/v1/settings bulk-saves. A setting_audit_log tracks who changed what when.

FR1.6: An ADMIN-only settings console SHALL be accessible at /settings with settings grouped by category. Settings changes take effect immediately without server restart. Audit log viewable from console.

FR2.4: Customer profile SHALL display a loyalty tier badge with current tier multiplier and progress toward the next tier. peak_tier visible on customer detail page.

FR3.4: Products SHALL support a mandatory usage_duration field: ONE_DAY, ONE_MONTH, SIX_MONTHS. Products without usage_duration grandfathered but excluded from near-expiry filters.

FR3.5: Products SHALL support warehouse_expiration_date via product_batch table (product_id, warehouse_expiration_date, quantity). Earliest non-expired batch drives product expiry status. CONTACT_LENS products require at least one product_batch on creation.

FR3.6: Product listing API SHALL support an optional ?nearExpiry=true query parameter. Each product response includes expiryStatus field: OK, NEAR_AMBER, NEAR_RED, EXPIRED. Warning thresholds configurable via system settings.

FR3.7: Product list SHALL provide a near-expiry toggle filter. Products display colored badges: amber (warning), red (critical), grey (expired).

FR4.5: Order entity SHALL record item_subtotal, order_voucher_discount, order_voucher_application_id, points_redeemed, point_discount_amount, base_points_earned, tier_multiplier. Populated at basket-to-order convert time.

FR4.6: Order total calculation at convert time SHALL include order voucher discount and point redemption. basket_checkout_state cleared after conversion. Reserved points transition from RESERVED to REDEEMED.

FR5.3: Expired products (earliest batch past expiry date) SHALL be blocked from being added to the basket.

FR5.4: Basket SHALL display an order-level voucher input at checkout. POST /api/v1/baskets/order-voucher applies order voucher (validating minimum order value). DELETE removes it.

FR5.5: GET /api/v1/baskets/checkout-summary SHALL return full pricing breakdown: item subtotal, item voucher discounts, subtotal after items, order voucher discount, point redemption discount, final total. Fixed discount hierarchy enforced.

FR5.6: Basket SHALL display a point redemption panel. POST /api/v1/baskets/points/redeem reserves points with exchange rate from settings. DELETE clears redemption.

FR8.5: Vouchers SHALL support an applicability enum: ITEM (default) or ORDER. ORDER vouchers support minimum_order_value field (INT, nullable). Voucher form includes applicability radio and minimum order value field.

FR8.6: A single ORDER voucher applicable per checkout session. Discount calculated on post-item-voucher subtotal. Fixed calculation order: item price to item voucher to item subtotal to order voucher to point redemption. Rejected if subtotal below minimum_order_value.

FR8.7: Order voucher application reversed on full order cancellation or return. On partial returns, discount refunded in proportion to returned item value. Reversal resets voucher status to ACTIVE.

FR9.4: XLSX import SHALL support usage_duration and warehouse_expiration_date columns. Import creates product_batch records per row. Downloadable template updated.

FR12.4: usage_duration SHALL become immutable (locked) after a product appears in a confirmed order. usage_duration_locked field (BOOLEAN, DEFAULT FALSE) enforces the lock.

FR15.8: PointTransactionType enum SHALL include REDEEM and REFUND. OrderPointStatus enum includes RESERVED and REDEEMED. basket_checkout_state stores applied_order_voucher_id and points_redeemed.

FR15.9: Points SHALL be reserved at checkout (POST /api/v1/baskets/points/redeem), finalized (REDEEMED) on order confirmation, and refunded on cancellation or return. Exchange rate, min/max caps from settings. Full audit trail.

FR15.10: Partial order returns SHALL refund points in proportion to the returned item value. If 30% of an order is returned, 30% of the redeemed points are refunded.

FR15.11: Customer tier SHALL be computed from lifetimePoint against configurable thresholds stored in system settings. Tier levels: BRONZE (default), SILVER, GOLD, PLATINUM. Recalculated after every point-earning event.

FR15.12: Customer entity SHALL include a peak_tier field caching the highest tier ever achieved. Effective tier SHALL never decrease, even if thresholds are raised. peak_tier defaults to BRONZE.

FR15.13: An earn-rate multiplier SHALL be associated with each tier (configurable via settings). Points earned on order confirmation multiplied by the tier multiplier. Order records base_points_earned and tier_multiplier for audit.

FR16.1: A daily scheduled job SHALL generate replacement reminders for contact lens orders based on usage_duration. Reminders keyed on customer_id + product_id with unique constraint on PENDING status. ONE_DAY lenses excluded.

FR16.2: System SHALL provide a replacement reminder dashboard at /reminders. Status workflow: PENDING to CONTACTED to CONVERTED / DISMISSED. Filtering by status. PATCH /api/v1/reminders/{id}/status updates status.

### NonFunctional Requirements

NFR1: API endpoints SHALL respond within 200ms for 95th percentile requests, search queries complete within 500ms for datasets up to 100,000 records, page load time not exceed 2 seconds for initial page load, subsequent page navigation complete within 500ms.

NFR2: System SHALL support minimum 50 concurrent users, handle 100 requests per second sustained load, database queries use appropriate indexes for common search patterns.

NFR3: Backend SHALL be stateless to enable horizontal scaling, system support load balancing across multiple instances, database connection pooling support 100+ concurrent connections.

NFR4: All API endpoints (except login) SHALL require valid JWT token, JWT tokens expire after 24 hours, passwords hashed using BCrypt with minimum 10 rounds, system prevent brute-force attacks (rate limiting on login endpoint).

NFR5: All database credentials stored in environment variables or secure vaults, sensitive data (passwords, tokens) never logged, API responses not expose sensitive information (password hashes, internal IDs), HTTPS enforced for all API communication.

NFR6: All database queries use parameterized statements, no string concatenation in SQL queries, input validation performed on all user inputs.

NFR7: CORS configured to allow only authorized frontend domains, API rate limiting implemented (100 requests per minute per user), API versioning supported for backward compatibility.

NFR8: System maintain 99.5% uptime (excluding planned maintenance), planned maintenance windows scheduled during off-peak hours, system support graceful degradation during partial outages.

NFR9: All errors logged with timestamp, user, and context, system return meaningful error messages to users, system implement retry logic for transient failures, database connection failures trigger automatic reconnection.

NFR10: Database backed up daily, backup retention policy maintain 30 days of backups, recovery time objective 1 hour, recovery point objective 1 hour.

NFR11: UI comply with WCAG 2.1 Level AA standards, all form inputs have associated labels, color not only means of conveying information, keyboard navigation fully supported.

NFR12: UI responsive and work on desktop, tablet, and mobile devices, minimum viewport width 320px (mobile), touch targets minimum 44x44 pixels.

NFR13: UI text externalized for future localization, date and number formatting respect locale settings, system support UTF-8 character encoding.

NFR14: Code follow Java/TypeScript style guides, test coverage minimum 70% for business logic, code documented with inline comments for complex logic, API documentation generated from code annotations.

NFR15: System containerized using Docker, deployment automated via CI/CD pipeline, configuration externalized (environment variables, config files), database migrations version-controlled and automated.

NFR16: All API requests logged with method, endpoint, status, and duration, application errors logged with stack traces, system metrics (CPU, memory, database connections) monitored, logs retained minimum 30 days.

### Additional Requirements

- Project initialization using Spring Boot starter and Angular CLI commands
- Docker containerization for backend and frontend with separate Dockerfiles
- Local development orchestration using docker-compose.yml (backend + frontend + MySQL)
- Flyway database migrations for version-controlled schema changes
- JWT authentication with Spring Security and jjwt library
- BCrypt password hashing replacing plain-text passwords
- REST API with /api/v1/ versioning prefix
- Consistent ApiError response format for all errors
- OpenAPI 3 documentation with SpringDoc
- CORS configuration for Angular frontend access
- Angular Material UI components for consistent design
- Reactive forms mirroring Swing validation patterns
- HttpInterceptor for automatic JWT token injection and 401 handling
- Global ErrorHandler for consistent error UX
- Spring Boot Actuator for monitoring and health endpoints
- SLF4J + Logback for logging
- GitHub Actions for CI/CD pipeline
- Externalized configuration with application.properties and environment variable overrides
- HikariCP connection pooling
- Jackson JSON serialization with JavaTimeModule for LocalDate
- Bean Validation with @Valid annotations
- Lombok for boilerplate reduction
- Angular Signals for state management
- Lazy-loaded routes for performance
- Form validation on submit and blur
- Loading states with signals and spinners
- Enum serialization as strings (PERSON/COMPANY)
- Integer-only arithmetic for prices and quantities
- SQL keyword escaping for 'order' table in native queries
- Audit logging for compliance
- Multi-language support with i18n JSON files

### UX Design Requirements

None (UX Design document not found)

### FR Coverage Map

FR1: Epic 1 - User authentication with JWT
FR2: Epic 1 - JWT token management
FR3: Epic 1 - User account management
FR4: Epic 2 - Customer CRUD operations
FR5: Epic 2 - Customer search and filtering
FR6: Epic 2 - Customer order history
FR7: Epic 3 - Product CRUD operations
FR8: Epic 3 - Product search and filtering
FR9: Epic 3 - Inventory management
FR10: Epic 5 - Order creation
FR11: Epic 6 - Order viewing and search
FR12: Epic 6 - Order line item management
FR13: Epic 6 - Order finalization and status
FR14: Epic 4 - Basket operations
FR15: Epic 4 - Basket persistence
FR19-20: Epic 7 - Reporting & Export
FR21-24: Epic 11 - Voucher System
FR25-27: Epic 8 - Inventory XLSX Import/Export
FR28-29: Epic 12 - Multi-Language Support
FR30-32: Epic 9 - History Tracking
FR33-35: Epic 10 - Product Type Classification & Variants
FR36-38: Epic 7 - Reporting Enhancements
FR39-40: Epic 13 - Basket Customer Search
FR55-61: Epic 14 - Loyalty Point System (Phase 1)
FR1.4-1.6: Epic 1 - System Settings (Phase 2 B4)
FR2.4: Epic 2 - Customer Tier Display (Phase 2 A3)
FR3.4-3.7: Epic 3 - Usage Duration, Batch Expiry, Near-Expiry (Phase 2 B1/B2)
FR4.5-4.6: Epic 5 - Extended Order Discount/Totals (Phase 2 A1/A2)
FR5.3-5.6: Epic 4 - Expired Guard, Order Voucher, Checkout Summary, Redemption UI (Phase 2 A1/A2)
FR8.5-8.7: Epic 11 - Order-Level Voucher Backend (Phase 2 A1)
FR9.4: Epic 8 - XLSX Import for Usage/Expiry (Phase 2 B1)
FR12.4: Epic 10 - Usage Duration Lock (Phase 2 B1)
FR15.8-15.13: Epic 14 - Redemption Lifecycle & Tiering (Phase 2 A2/A3)
FR16.1-16.2: Epic 6 - Replacement Reminders (Phase 2 B3)

**Phase 2 Additions (2026-06-17):** 29 new stories appended to Epics 1, 2, 3, 4, 5, 6, 8, 10, 11, 12, 14 per sprint-change-proposal-2026-06-09.md.

## Epic List

### Epic 1: User Authentication
Users can securely log in and manage accounts.
**FRs covered:** FR1, FR2, FR3, FR1.4, FR1.5, FR1.6.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 2: Customer Management
Users can add, update, delete, search, and filter customers.
**FRs covered:** FR4, FR5, FR6, FR2.4.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 3: Product Management
Users can add, update, delete, search, filter products, and track stock.
**FRs covered:** FR7, FR8, FR9, FR3.4, FR3.5, FR3.6, FR3.7.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 4: Basket System
Users can add products to a basket before placing orders.
**FRs covered:** FR14, FR15, FR5.3, FR5.4, FR5.5, FR5.6.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 5: Order Creation
Users can place orders for customers using selected products from basket.
**FRs covered:** FR10, FR4.5, FR4.6.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 6: Order Management
Users can view and manage existing orders.
**FRs covered:** FR11, FR12, FR13, FR16.1, FR16.2.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 7: Reporting & Export
Generate order reports, inventory reports, and sales reports with CSV export.
**FRs covered:** FR19, FR20, FR36, FR37, FR38.
**Status:** âœ… DONE

### Epic 8: Inventory XLSX Import/Export
Import inventory records from XLSX files with delta-based updates. Export inventory records to XLSX format.
**FRs covered:** FR25, FR26, FR27, FR9.4.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 9: History Tracking
Record and display order status history and product stock history.
**FRs covered:** FR30, FR31, FR32.
**Status:** âœ… DONE

### Epic 10: Product Type Classification & Variants
Products have types (CONTACT_LENS/ACCESSORIES) with variants for powers. Support for attributes and metadata.
**FRs covered:** FR33, FR34, FR35, FR10.7.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 11: Voucher System
Create and manage vouchers (DISCOUNT/FREE_PRODUCT). Apply vouchers to basket items with deferred gift selection.
**FRs covered:** FR21, FR22, FR23, FR24, FR8.5, FR8.6, FR8.7.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 12: Multi-Language Support
Support English and Vietnamese languages with i18n JSON files.
**FRs covered:** FR28, FR29, FR12.4.
**Status:** âœ… DONE — EXTENDED (Phase 2)

### Epic 13: Basket Customer Search Enhancement
Phone-number autocomplete for customer selection in basket. Inline customer creation from basket.
**FRs covered:** FR39, FR40.
**Status:** âœ… DONE


### Epic 14: Loyalty Point System
Customers earn points when orders are confirmed. Points reversed on returns with audit trail.
**FRs covered:** FR55, FR56, FR57, FR58, FR59, FR60, FR61, FR15.8, FR15.9, FR15.10, FR15.11, FR15.12, FR15.13.
**Status:** ✅ DONE — EXTENDED (Phase 2)


<!-- Repeat for each epic in epics_list (N = 1, 2, 3...) -->

## Epic 1: User Authentication

Users can securely log in and manage accounts.

### Story 1.1: User Login

As a user,
I want to log in with my email and password,
So that I can access the system.

**Acceptance Criteria:**

**Given** I am on the login screen
**When** I enter valid email and password and submit
**Then** I am authenticated and receive a JWT token
**And** I am redirected to the main application
**Given** I enter invalid credentials
**When** I submit
**Then** I see an error message and remain on login screen

### Story 1.2: JWT Session Management

As a logged-in user,
I want my session to be managed securely,
So that I stay authenticated without re-entering credentials.

**Acceptance Criteria:**

**Given** I am logged in with a valid JWT
**When** I access protected resources
**Then** my requests are authorized
**Given** my JWT expires after 24 hours
**When** I try to access protected resources
**Then** I am prompted to log in again
**Given** I log out
**When** I try to access protected resources
**Then** I am denied access

### Story 1.3: User Account Management

As an administrator,
I want to manage user accounts,
So that I can control who has access to the system.

**Acceptance Criteria:**

**Given** I am an administrator
**When** I create a new user account with unique email
**Then** the account is created with hashed password
**Given** I try to create an account with existing email
**When** I submit
**Then** I see an error and account is not created
**Given** I update a user's profile
**When** I save changes
**Then** the user's information is updated
**Given** I deactivate a user account
**When** I confirm deactivation
**Then** the user can no longer log in


### Story 1.4: Settings API Access Control

As a system,
I want settings endpoints restricted to ADMIN role only,
So that only authorized users can modify system configuration.

**Acceptance Criteria:**

**Given** a user without ADMIN role
**When** they access any /api/v1/settings endpoint
**Then** they receive 403 Forbidden
**And** the navbar settings link is hidden for non-admin users

### Story 1.5: System Settings Schema, CRUD, and Audit

As an administrator,
I want to manage system settings via API,
So that I can configure loyalty rates, expiry thresholds, and other parameters.

**Acceptance Criteria:**

**Given** the system_setting table exists with key, value, category, description, validation_rule
**When** an ADMIN gets /api/v1/settings?category=LOYALTY
**Then** all loyalty settings are returned with current values
**When** an ADMIN bulk-saves settings via PUT /api/v1/settings
**Then** all provided settings are updated, cache invalidated
**And** a setting_audit_log entry is created for each changed key

### Story 1.6: Settings Console UI

As an administrator,
I want a settings console page,
So that I can view and edit system configuration in one place.

**Acceptance Criteria:**

**Given** I am an ADMIN user
**When** I navigate to /settings
**Then** I see settings grouped by category (Loyalty, Voucher, Expiry, Reminder)
**And** I can edit and save values with inline validation
**And** I can view the audit log showing who changed what and when

## Epic 2: Customer Management

Users can add, update, delete, search, and filter customers.

### Story 2.1: Add New Customer

As a user,
I want to add a new customer,
So that I can store customer information for future orders.

**Acceptance Criteria:**

**Given** I am on the customer management screen
**When** I enter valid customer details (name, phone, email, address, type) and save
**Then** the customer is added to the database
**And** I see a success message
**Given** I enter invalid data (missing required fields or invalid email)
**When** I try to save
**Then** I see validation errors and customer is not saved

### Story 2.2: Update Customer

As a user,
I want to update customer information,
So that I can keep customer records current.

**Acceptance Criteria:**

**Given** I select a customer to edit
**When** I modify details and save
**Then** the customer information is updated
**And** I see a success message
**Given** I try to update to a duplicate email
**When** I save
**Then** I see an error and changes are not saved

### Story 2.3: Delete Customer

As a user,
I want to delete a customer,
So that I can remove obsolete records.

**Acceptance Criteria:**

**Given** I select a customer with no associated orders
**When** I delete the customer
**Then** the customer is removed from the database
**Given** I try to delete a customer with orders
**When** I attempt deletion
**Then** I see an error and deletion is prevented

### Story 2.4: Search Customers

As a user,
I want to search customers by name, email, or phone,
So that I can quickly find specific customers.

**Acceptance Criteria:**

**Given** I enter a search term
**When** I search
**Then** matching customers are displayed
**And** results are sorted by name

### Story 2.5: Filter Customers by Type

As a user,
I want to filter customers by type (PERSON or COMPANY),
So that I can view specific customer segments.

**Acceptance Criteria:**

**Given** I select a customer type filter
**When** I apply the filter
**Then** only customers of that type are displayed

### Story 2.6: View Customer Order History

As a user,
I want to view a customer's order history,
So that I can see their past purchases.

**Acceptance Criteria:**

**Given** I select a customer
**When** I view their details
**Then** I see a list of their orders with dates and totals


### Story 2.7: Customer Profile Tier Display

As a user,
I want to see a customer's loyalty tier on their profile,
So that I understand their membership level and benefits.

**Acceptance Criteria:**

**Given** a customer with SILVER tier
**When** I view the customer detail page
**Then** I see a tier badge (SILVER) with the current multiplier
**And** I see progress toward the next tier (e.g., "180,000 / 500,000 to GOLD")

## Epic 3: Product Management

Users can add, update, delete, search, filter products, and track stock.

### Story 3.1: Add New Product

As a user,
I want to add a new product,
So that I can offer it for sale.

**Acceptance Criteria:**

**Given** I am on the product management screen
**When** I enter valid product details (name, code, price, stock) and save
**Then** the product is added to the database
**And** I see a success message
**Given** I enter a duplicate product code
**When** I save
**Then** I see an error and product is not saved

### Story 3.2: Update Product

As a user,
I want to update product information,
So that I can change prices or stock levels.

**Acceptance Criteria:**

**Given** I select a product to edit
**When** I modify details and save
**Then** the product information is updated
**And** I see a success message

### Story 3.3: Delete Product

As a user,
I want to delete a product,
So that I can remove discontinued items.

**Acceptance Criteria:**

**Given** I select a product with no associated orders
**When** I delete the product
**Then** the product is removed from the database
**Given** I try to delete a product with orders
**When** I attempt deletion
**Then** I see an error and deletion is prevented

### Story 3.4: Search Products

As a user,
I want to search products by name or code,
So that I can quickly find specific products.

**Acceptance Criteria:**

**Given** I enter a search term
**When** I search
**Then** matching products are displayed
**And** results are sorted by name

### Story 3.5: Filter Products by Stock Status

As a user,
I want to filter products by stock availability,
So that I can identify low stock or out of stock items.

**Acceptance Criteria:**

**Given** I select a stock filter (in stock, low stock, out of stock)
**When** I apply the filter
**Then** only products matching the criteria are displayed

### Story 3.6: Track Product Stock

As a user,
I want to see current stock levels,
So that I can manage inventory.

**Acceptance Criteria:**

**Given** I view the product list
**When** I look at stock columns
**Then** I see accurate current stock quantities


### Story 3.7: Usage Duration and Product Batch Schema

As a system,
I want the schema to support usage duration and batch expiry tracking,
So that shelf-life can be managed per product.

**Acceptance Criteria:**

**Given** the Flyway migration V32 runs
**When** the schema is updated
**Then** product table has usage_duration (enum: ONE_DAY, ONE_MONTH, SIX_MONTHS) and usage_duration_locked (BOOLEAN)
**And** product_batch table exists with product_id, warehouse_expiration_date, quantity

### Story 3.8: Product Form Validation for Usage and Expiry

As a user,
I want mandatory usage duration and batch expiry on products,
So that shelf-life data is complete before products can be sold.

**Acceptance Criteria:**

**Given** I create a new product
**When** I save without usage_duration
**Then** I see a validation error
**And** CONTACT_LENS products require at least one product_batch with expiration_date

### Story 3.9: Near-Expiry API Filter

As a user,
I want to filter products by near-expiry status,
So that I can identify stock that needs urgent action.

**Acceptance Criteria:**

**Given** products with varying expiry dates
**When** I call GET /api/v1/products?nearExpiry=true
**Then** only products with NEAR_AMBER, NEAR_RED, or EXPIRED status are returned
**And** each product response includes expiryStatus field
**And** warning windows are read from system settings

### Story 3.10: Near-Expiry UI Toggle and Badges

As a user,
I want to toggle a near-expiry filter and see expiry badges,
So that I can visually identify at-risk stock.

**Acceptance Criteria:**

**Given** I am on the product list
**When** I toggle the near-expiry filter
**Then** only products with expiry warnings are shown
**And** each product row shows a colored badge: amber (warning), red (critical), grey (expired)

## Epic 4: Basket System

Users can add products to a basket before placing orders.

### Story 4.1: Add Product to Basket

As a user,
I want to add products to a basket,
So that I can prepare an order.

**Acceptance Criteria:**

**Given** I select a product
**When** I add it to the basket
**Then** the product appears in my basket
**And** quantity is tracked

### Story 4.2: View Basket Contents

As a user,
I want to view my basket,
So that I can see selected products and totals.

**Acceptance Criteria:**

**Given** I have items in my basket
**When** I view the basket
**Then** I see all products with quantities and prices
**And** I see the total amount

### Story 4.3: Clear Basket

As a user,
I want to clear my basket,
So that I can start over.

**Acceptance Criteria:**

**Given** I have items in my basket
**When** I clear the basket
**Then** all items are removed

### Story 4.4: Remove Item from Basket

As a user,
I want to remove individual items from my basket,
So that I can adjust my selection.

**Acceptance Criteria:**

**Given** I have multiple items in my basket
**When** I remove one item
**Then** that item is removed and totals update

### Story 4.5: Basket Persistence

As a user,
I want my basket to persist during my session,
So that I don't lose my selections.

**Acceptance Criteria:**

**Given** I add items to my basket
**When** I navigate away and return
**Then** my basket contents are preserved
**Given** I log out
**When** I log back in
**Then** my basket is cleared


### Story 4.6: Block Expired Products from Basket

As a system,
I want to prevent adding expired products to the basket,
So that customers don't order unusable stock.

**Acceptance Criteria:**

**Given** a product whose earliest batch has expired
**When** a user tries to add it to the basket
**Then** the operation is rejected with an error message
**And** the product is not available in product search results for basket

### Story 4.7: Order-Level Voucher Apply/Remove at Checkout

As a user,
I want to apply an order-level voucher at checkout,
So that the customer receives a discount on the entire order subtotal.

**Acceptance Criteria:**

**Given** I have items in my basket (after item-level vouchers applied)
**When** I enter an order-level voucher code and click Apply
**Then** the voucher is validated against minimum_order_value
**And** the discount is calculated on the post-item-discount subtotal
**And** the checkout summary updates to show the discount
**Given** I have an order voucher applied
**When** I remove it
**Then** the discount is cleared and summary recalculates

### Story 4.8: Checkout Summary Breakdown

As a user,
I want to see a full pricing breakdown at checkout,
So that I understand exactly how the final total is calculated.

**Acceptance Criteria:**

**Given** a basket with items, item vouchers, order voucher, and point redemption
**When** I view the checkout summary
**Then** I see lines for: item subtotal, item voucher discount(s), subtotal after items, order voucher discount, point redemption discount, final total
**And** the calculation order is fixed (item to item voucher to subtotal to order voucher to points)

### Story 4.9: Point Redemption Panel at Checkout

As a user,
I want to redeem loyalty points at checkout,
So that the customer can use points to reduce the order total.

**Acceptance Criteria:**

**Given** a customer with loyalty points
**When** I enter points to redeem in the checkout panel
**Then** the point-to-currency conversion is applied using settings rate
**And** the system enforces min/max redemption caps from settings
**And** the checkout summary updates with the point discount

## Epic 5: Order Creation

Users can place orders for customers using selected products from basket.

### Story 5.1: Create Order from Basket

As a user,
I want to create an order from my basket,
So that I can finalize a customer's purchase.

**Acceptance Criteria:**

**Given** I have items in my basket and select a customer
**When** I create the order
**Then** an order is created with all basket items
**And** order total and quantity are calculated
**And** stock levels are updated
**Given** I try to order out-of-stock items
**When** I create the order
**Then** I see an error and order is not created

### Story 5.2: Order Confirmation

As a user,
I want to see order confirmation,
So that I know the order was placed successfully.

**Acceptance Criteria:**

**Given** I create an order
**When** the order is saved
**Then** I see a confirmation with order details
**And** basket is cleared


### Story 5.3: Extended Order Total Calculation

As a system,
I want order total calculation to include order voucher and point redemption at convert time,
So that discounts are correctly captured on the order.

**Acceptance Criteria:**

**Given** a basket with an order voucher and redeemed points
**When** the basket is converted to an order
**Then** the order records: item_subtotal, order_voucher_discount, order_voucher_application_id, points_redeemed, point_discount_amount, final total
**And** the basket_checkout_state is cleared
**And** point redemption transitions from RESERVED to REDEEMED

## Epic 6: Order Management

Users can view and manage existing orders.

### Story 6.1: View Orders

As a user,
I want to view all orders,
So that I can see order history.

**Acceptance Criteria:**

**Given** I am on the orders screen
**When** I view orders
**Then** I see orders with customer name, date, total price, and status
**And** results are paginated

### Story 6.2: Search Orders

As a user,
I want to search orders by ID or customer name,
So that I can find specific orders.

**Acceptance Criteria:**

**Given** I enter a search term
**When** I search
**Then** matching orders are displayed

### Story 6.3: Filter Orders by Date

As a user,
I want to filter orders by date range,
So that I can see orders from specific periods.

**Acceptance Criteria:**

**Given** I select a date range
**When** I apply the filter
**Then** only orders in that range are displayed

### Story 6.4: View Order Details

As a user,
I want to view order details,
So that I can see line items and customer info.

**Acceptance Criteria:**

**Given** I select an order
**When** I view details
**Then** I see all line items with product names and prices
**And** I see order totals and customer information

### Story 6.5: Update Order Line Items

As a user,
I want to update order quantities,
So that I can correct mistakes.

**Acceptance Criteria:**

**Given** I view an order's line items
**When** I update a quantity and save
**Then** the order totals are recalculated
**And** stock levels are adjusted

### Story 6.6: Finalize Order

As a user,
I want to finalize an order,
So that it cannot be modified further.

**Acceptance Criteria:**

**Given** I have a draft order
**When** I finalize it
**Then** the order status changes to confirmed
**And** further modifications are prevented


### Story 6.7: Order Detail - Discount and Points Display

As a user,
I want to see order-level discount and redeemed points in order details,
So that I can audit the pricing breakdown of completed orders.

**Acceptance Criteria:**

**Given** an order with an order voucher and redeemed points
**When** I view the order detail page
**Then** I see the order_voucher_discount line and points_redeemed line
**And** the final total matches the calculated total after all discounts

### Story 6.8: Replacement Reminder Schema and Generation

As a system,
I want replacement reminders to be generated on a schedule,
So that CSRs can contact customers about reordering contact lenses.

**Acceptance Criteria:**

**Given** the replacement_reminder table exists with customer_id, product_id, status, reminder_date, next_contact_date
**When** the daily scheduled job runs
**Then** reminders are generated for contact lens orders where usage_duration days have passed
**And** ONE_DAY lenses are excluded from reminders

### Story 6.9: Reminder Supersede on Reorder

As a system,
I want pending reminders to be superseded when a customer reorders the same product,
So that CSRs don't contact customers who have already reordered.

**Acceptance Criteria:**

**Given** a customer has a PENDING reminder for product X
**When** the same customer orders product X again
**Then** the PENDING reminder is marked SUPERSEDED
**And** a new reminder cycle begins based on the new order date

### Story 6.10: CSR Replacement Reminder Dashboard

As a CSR,
I want a dashboard to manage replacement reminders,
So that I can contact customers and track conversion.

**Acceptance Criteria:**

**Given** I navigate to /reminders
**When** the dashboard loads
**Then** I see reminders grouped by status (PENDING, CONTACTED, CONVERTED, DISMISSED)
**And** I can filter by status
**And** I can update reminder status via PATCH /api/v1/reminders/{id}/status

## Epic 7: Reporting & Export

Generate order reports, inventory reports, and sales reports with CSV export.

### Story 7.1: Order Reports

As a user,
I want to generate order summary reports,
So that I can analyze sales by date range and customer.

**Acceptance Criteria:**

**Given** I am on the reports screen
**When** I select the Orders tab
**Then** I see order data with date range, customer, and total revenue
**And** I can filter by date range and customer

### Story 7.2: Inventory Reports

As a user,
I want to generate inventory reports,
So that I can see stock levels and product data.

**Acceptance Criteria:**

**Given** I am on the reports screen
**When** I select the Inventory tab
**Then** I see stock levels for all products
**And** I can export product data to CSV format

### Story 7.3: Sales Reports

As a user,
I want to generate sales reports,
So that I can identify top-selling products.

**Acceptance Criteria:**

**Given** I am on the reports screen
**When** I select the Sales tab
**Then** I see product name, code, and totalSold
**And** I can export sales data to CSV format

### Story 7.4: CSV Export

As a user,
I want to export reports to CSV format,
So that I can analyze data in external tools.

**Acceptance Criteria:**

**Given** I have generated a report
**When** I click export
**Then** a CSV file is downloaded with the report data
**And** the CSV respects active filters

### Story 7.5: Date Range Filters

As a user,
I want predefined date range buttons,
So that I can quickly filter reports by common periods.

**Acceptance Criteria:**

**Given** I am on a report tab
**When** I click a predefined button (This Week, This Month, etc.)
**Then** the report auto-triggers with that date range
**And** the active filter is highlighted

### Story 7.6: Order Status Filters

As a user,
I want to filter orders by status,
So that I can view specific order states.

**Acceptance Criteria:**

**Given** I am on the Orders report tab
**When** I select status chips (Confirmed, Cancelled, Returned)
**Then** only orders with matching statuses are displayed
**And** CSV export respects the status filter

## Epic 8: Inventory XLSX Import/Export

Import inventory records from XLSX files with delta-based updates. Export inventory records to XLSX format.

### Story 8.1: XLSX Import

As a user,
I want to import inventory from XLSX files,
So that I can update stock levels in bulk.

**Acceptance Criteria:**

**Given** I upload an XLSX file
**When** the import processes
**Then** products and variants are created or updated
**And** stock quantities are incremented (delta-based)

### Story 8.2: XLSX Export

As a user,
I want to export inventory to XLSX,
So that I can share inventory data externally.

**Acceptance Criteria:**

**Given** I request an export
**When** the export processes
**Then** an XLSX file is generated with fixed column layout
**And** stock is deducted on export (export deduction)

### Story 8.3: Inventory Record List

As a user,
I want to view inventory records,
So that I can see import/export history.

**Acceptance Criteria:**

**Given** I am on the inventory screen
**When** I view the list
**Then** I see all inventory records with details
**And** I can drill down to individual record details

### Story 8.4: XLSX Template Download

As a user,
I want to download an XLSX template,
So that I can prepare import files correctly.

**Acceptance Criteria:**

**Given** I am on the inventory screen
**When** I click download template
**Then** an XLSX template file is downloaded
**And** it has the correct column structure for import

### Story 8.5: Delta Quantity Updates

As a user,
I want imports to add to existing stock,
So that I can process multiple import files over time.

**Acceptance Criteria:**

**Given** a product has existing stock
**When** I import a file with that product
**Then** the stock quantity is incremented by the import value
**And** the change is logged as an inventory event


### Story 8.6: XLSX Import Columns for Usage and Expiry

As a user,
I want to import usage_duration and warehouse_expiration_date via XLSX,
So that bulk product creation includes shelf-life data.

**Acceptance Criteria:**

**Given** an XLSX file with usage_duration and expiration_date columns
**When** I import the file
**Then** products are created/updated with usage_duration set
**And** product_batch records are created per row with warehouse_expiration_date
**And** the import template is updated to include the new columns

## Epic 9: History Tracking

Record and display order status history and product stock history.

### Story 9.1: Customer Order History API

As a system,
I want to track customer orders,
So that users can view order history.

**Acceptance Criteria:**

**Given** a customer has placed orders
**When** GET /api/customers/{id}/orders is called
**Then** all orders for that customer are returned
**And** the frontend displays them in a modal

### Story 9.2: Order Status History

As a user,
I want to view an order's status history,
So that I can track its progression.

**Acceptance Criteria:**

**Given** an order has status changes
**When** I view the order status history
**Then** I see a log of all status events with timestamps
**And** I can navigate to order details from history entries

### Story 9.3: Product Stock History

As a user,
I want to view a product's stock history,
So that I can track inventory changes.

**Acceptance Criteria:**

**Given** a product has stock changes
**When** I view the product inventory history
**Then** I see a log of all stock events with source and quantity
**And** the source is identified (IMPORT, EXPORT, ORDER, VOUCHER)

### Story 9.4: Stock Event Source Enum

As a system,
I want to categorize stock events,
So that users understand why stock changed.

**Acceptance Criteria:**

**Given** a stock change occurs
**When** the event is recorded
**Then** it is tagged with a source (INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL)
**And** the source is visible in history

## Epic 10: Product Type Classification & Variants

Products have types (CONTACT_LENS/ACCESSORIES) with variants for powers. Support for attributes and metadata.

### Story 10.1: Product Type Field

As a user,
I want to classify products by type,
So that the system can handle different product categories.

**Acceptance Criteria:**

**Given** I am creating a product
**When** I select the type (CONTACT_LENS or ACCESSORIES)
**Then** the UI adapts to show relevant fields
**And** the type is stored in the database

### Story 10.2: Product Variants for Contact Lens

As a user,
I want to define variants for CONTACT_LENS products,
So that each power has its own stock quantity.

**Acceptance Criteria:**

**Given** I create a CONTACT_LENS product
**When** I define variants
**Then** variants are created for power values 0â€“8 in 0.5 increments
**And** each variant has its own quantity

### Story 10.3: Attributes JSON Map

As a user,
I want to store custom attributes on products,
So that I can track additional product data.

**Acceptance Criteria:**

**Given** I am editing a product
**When** I add attributes
**Then** they are stored in a JSON map
**And** I can retrieve and update them

### Story 10.4: Metadata JSON Map

As a user,
I want to store metadata like packaging color,
So that I can track visual product characteristics.

**Acceptance Criteria:**

**Given** I am editing a product
**When** I set packaging_color metadata
**Then** it is stored as a hex color value
**And** a color picker is available in the form

### Story 10.5: DIA, GDIA, GDIA_TYPE Fields

As a user,
I want to set CONTACT_LENS-specific fields,
So that I can track optical parameters.

**Acceptance Criteria:**

**Given** I am editing a CONTACT_LENS product
**When** I set dia, gdia, and gdia_type values
**Then** they are validated and stored
**And** they are included in XLSX import/export and filters

### Story 10.6: Basket Variant Selection

As a user,
I want to select a specific power when adding to basket,
So that I order the correct variant.

**Acceptance Criteria:**

**Given** I add a CONTACT_LENS product to basket
**When** I select a power variant
**Then** the variant is associated with the basket item
**And** stock is tracked for that specific variant


### Story 10.7: Lock Usage Duration After First Order

As a system,
I want usage_duration to become immutable after a product appears in a confirmed order,
So that shelf-life classification cannot be changed retroactively.

**Acceptance Criteria:**

**Given** a product with usage_duration=ONE_MONTH that has been ordered
**When** an admin tries to change usage_duration
**Then** the update is rejected because usage_duration_locked=TRUE
**And** the product detail page shows the locked status

## Epic 11: Voucher System

Create and manage vouchers (DISCOUNT/FREE_PRODUCT). Apply vouchers to basket items with deferred gift selection.

### Story 11.1: Voucher CRUD

As a user,
I want to create and manage vouchers,
So that I can offer promotions to customers.

**Acceptance Criteria:**

**Given** I am on the voucher management screen
**When** I create a voucher with unique code, type, and validity
**Then** the voucher is saved
**And** duplicate codes are rejected

### Story 11.2: Discount Vouchers

As a user,
I want to apply discount vouchers to basket items,
So that customers get price reductions.

**Acceptance Criteria:**

**Given** I have a DISCOUNT voucher
**When** I apply it to a basket item
**Then** the item price is reduced by the fixed or percentage amount
**And** an immutable VoucherApplication snapshot is stored

### Story 11.3: Free Product Vouchers

As a user,
I want to apply FREE_PRODUCT vouchers,
So that customers receive free items.

**Acceptance Criteria:**

**Given** I have a FREE_PRODUCT voucher
**When** I apply it to the basket
**Then** a zero-price basket item is added
**And** stock is decremented for the free product

### Story 11.4: Voucher Application in Basket

As a user,
I want to apply vouchers to individual basket items,
So that discounts apply to specific products.

**Acceptance Criteria:**

**Given** I have items in my basket
**When** I apply a voucher to one item
**Then** only that item is discounted
**And** I can remove the voucher if needed

### Story 11.5: Deferred Gift Selection

As a user,
I want to select the gift product at basket time,
So that customers can choose their free product.

**Acceptance Criteria:**

**Given** a FREE_PRODUCT voucher has no pre-set product
**When** I apply it to the basket
**Then** I can select a product from the gift category (CONTACT_LENS or ACCESSORIES)
**And** for CONTACT_LENS, I can select a specific variant

### Story 11.6: Voucher Carry-Through to Orders

As a system,
I want voucher applications to persist in orders,
So that discount history is maintained.

**Acceptance Criteria:**

**Given** a basket has applied vouchers
**When** an order is created from the basket
**Then** VoucherApplication data is visible in order details
**And** the discount amounts are recorded

### Story 11.7: Voucher Reversal on Cancellation

As a system,
I want to reverse voucher effects when orders are cancelled,
So that vouchers can be reused and stock is restored.

**Acceptance Criteria:**

**Given** an order with applied vouchers is cancelled
**When** the cancellation processes
**Then** stock is restored for FREE_PRODUCT items
**And** the VoucherApplication is removed
**And** the voucher status is reset to ACTIVE


### Story 11.8: Voucher Applicability Enum and Minimum Order Value

As a system,
I want vouchers to support order-level applicability with a minimum order value,
So that voucher rules can target order totals.

**Acceptance Criteria:**

**Given** the Flyway migration V30 runs
**When** the schema is updated
**Then** the voucher table has applicability (enum: ITEM, ORDER) defaulting to ITEM
**And** minimum_order_value (INT, nullable) is added
**And** the voucher form includes applicability radio and minimum order value field

### Story 11.9: Order Voucher Apply/Remove and Discount Calculation

As a system,
I want order-level vouchers to apply a discount on the order subtotal,
So that promotions can target the full basket value.

**Acceptance Criteria:**

**Given** a basket with item subtotal 500,000 and an ORDER voucher for 10% off, min_order=300,000
**When** the order voucher is applied
**Then** the discount of 50,000 is calculated on the subtotal (after item vouchers)
**And** the basket_checkout_state records the applied order voucher
**Given** the subtotal is below minimum_order_value
**When** the voucher is applied
**Then** it is rejected with a minimum order not met message

### Story 11.10: Order-Level Voucher Reversal and Proportional Refund

As a system,
I want order voucher discounts to be reversed or proportionally refunded when orders change,
So that voucher benefits are correctly adjusted on returns.

**Acceptance Criteria:**

**Given** an order with a 50,000 order voucher discount
**When** the order is fully cancelled
**Then** the discount is reversed, voucher status reset to ACTIVE
**Given** a partial return of 30%
**When** the return is processed
**Then** 15,000 (30% of 50,000) is refunded proportionally

## Epic 12: Multi-Language Support

Support English and Vietnamese languages with i18n JSON files.

### Story 12.1: Language Switching

As a user,
I want to switch the UI language,
So that I can use the system in my preferred language.

**Acceptance Criteria:**

**Given** I am using the application
**When** I click the language control in the navbar
**Then** the UI switches to the selected language
**And** no page reload is required

### Story 12.2: Translation Files

As a developer,
I want UI text externalized in JSON files,
So that translations can be maintained separately.

**Acceptance Criteria:**

**Given** the application needs to display text
**When** it loads translations
**Then** text is loaded from src/assets/i18n/ (en.json, vi.json)
**And** the default language is Vietnamese

### Story 12.3: Navbar Language Control

As a user,
I want a language control in the navbar,
So that I can easily switch languages.

**Acceptance Criteria:**

**Given** I am on any screen
**When** I look at the navbar
**Then** I see a language switcher control
**And** my selection persists across sessions in localStorage


### Story 12.4: Phase 2 i18n Translation Keys

As a user,
I want all Phase 2 UI text translated to English and Vietnamese,
So that the new features support both languages.

**Acceptance Criteria:**

**Given** the i18n JSON files
**When** Phase 2 features are loaded
**Then** all new UI text has EN and VI keys for: tier labels, expiry badges, checkout summary, settings console, reminder dashboard, order voucher, point redemption
**And** the default language remains Vietnamese

## Epic 13: Basket Customer Search Enhancement

Phone-number autocomplete for customer selection in basket. Inline customer creation from basket.

### Story 13.1: Phone Autocomplete Search

As a user,
I want to search customers by phone number,
So that I can quickly find and select a customer for the basket.

**Acceptance Criteria:**

**Given** I am on the basket screen
**When** I start typing a phone number in the search input
**Then** autocomplete suggestions appear from GET /api/v1/customers?phone={term}
**And** the input is debounced to reduce API calls

### Story 13.2: Inline Add Customer

As a user,
I want to create a new customer from the basket,
So that I don't have to navigate away to add a customer.

**Acceptance Criteria:**

**Given** I am on the basket screen and search returns no results
**When** I click "Add Customer"
**Then** an inline modal appears for creating a new customer
**And** on successful creation, the new customer is automatically selected

## Epic 14: Loyalty Point System

Customers earn points when orders are confirmed. Points reversed on returns with audit trail.

### Story 14.1: Customer Point Fields & Database Schema

As a system,
I want customer entities to have currentPoint and lifetimePoint fields,
So that point balances can be tracked per customer.

**Acceptance Criteria:**

**Given** a customer exists in the system
**When** I query their point summary
**Then** I see currentPoint and lifetimePoint values (defaulting to 0)

### Story 14.2: Earn Points on Order Confirmation

As a customer,
I want to earn points when my order is confirmed,
So that I accumulate loyalty rewards.

**Acceptance Criteria:**

**Given** an order in DRAFT status
**When** the order transitions to CONFIRMED
**Then** points equal to order.totalPrice are earned
**And** currentPoint is increased
**And** lifetimePoint is increased
**And** a PointTransaction (type=EARN) is recorded

**Given** an order was already confirmed (CONFIRMED)
**When** confirmation is attempted again
**Then** points are NOT earned again (idempotent)

### Story 14.3: Reverse Points on Order Return

As a system,
I want points to be reversed when an order is returned,
So that customers don't keep points for returned purchases.

**Acceptance Criteria:**

**Given** an order with EARNED points
**When** the order transitions to RETURNED
**Then** earned points are deducted from currentPoint
**And** lifetimePoint remains unchanged
**And** a PointTransaction (type=REVERSE) is recorded
**And** the original EARN transaction is marked REVERSED

**Given** points were already reversed for an order
**When** reversal is attempted again
**Then** no duplicate reversal occurs (idempotent)

### Story 14.4: Point Transaction History

As a user,
I want to view a customer's point transaction history,
So that I can audit all point changes.

**Acceptance Criteria:**

**Given** a customer has point transactions
**When** I query their transaction history
**Then** I see all transactions with type, amount, description, and timestamp
**And** results are paginated and sorted by most recent first

### Story 14.5: Manual Point Adjustment

As an administrator,
I want to manually adjust a customer's points,
So that I can correct errors or grant bonus points.

**Acceptance Criteria:**

**Given** an administrator requests a point adjustment
**When** I submit a positive or negative amount with a description
**Then** the customer's point balance is updated
**And** an audit trail PointTransaction is recorded
**And** negative balance is prevented

### Story 14.6: Concurrency Protection for Point Updates

As a system,
I want pessimistic locking on customer point updates,
So that concurrent operations don't corrupt balances.

**Acceptance Criteria:**

**Given** multiple concurrent point operations on the same customer
**When** operations execute simultaneously
**Then** point balances remain consistent
**And** lock contention is handled with retry


### Story 14.7: Point Redemption Schema

As a system,
I want the database schema to support point redemption transactions,
So that the redemption lifecycle can be tracked.

**Acceptance Criteria:**

**Given** the loyalty schema exists
**When** I add redemption transaction types
**Then** PointTransactionType enum includes REDEEM and REFUND
**And** OrderPointStatus enum includes RESERVED and REDEEMED
**And** the basket_checkout_state table stores applied_order_voucher_id and points_redeemed

### Story 14.8: Reserve / Finalize / Refund Service

As a system,
I want service methods for the point redemption lifecycle,
So that points are reserved at checkout, finalized on order confirmation, and refunded on cancellation.

**Acceptance Criteria:**

**Given** a user redeems points at checkout
**When** reservePoints(userId, points) is called
**Then** points are deducted from currentPoint
**And** an OrderPointStatus RESERVED record is created

**Given** an order with reserved points is confirmed
**When** finalizeRedemption(orderId) is called
**Then** RESERVED transitions to REDEEMED
**And** PointTransaction (type=REDEEM) is recorded

**Given** an order with redeemed points is returned
**When** refundRedemption(orderId) is called
**Then** points are returned to currentPoint
**And** PointTransaction (type=REFUND) is recorded

### Story 14.9: Basket Point Redemption API

As a user,
I want to redeem points in the basket,
So that I can use loyalty points as payment at checkout.

**Acceptance Criteria:**

**Given** I am on the basket screen
**When** I redeem points via POST /api/v1/baskets/points/redeem
**Then** points are reserved and the basket_checkout_state is updated
**And** the checkout summary reflects the point discount

**Given** I have redeemed points
**When** I clear redemption via DELETE /api/v1/baskets/points/redeem
**Then** points are returned to currentPoint

### Story 14.10: Proportional Point Refund

As a system,
I want points to be refunded proportionally on partial returns,
So that customers are fairly credited for what was returned.

**Acceptance Criteria:**

**Given** an order with 10,000 points redeemed (50% of 20,000 total)
**When** a partial return of 30% item value is processed
**Then** 3,000 points (30% of 10,000) are refunded
**And** a PointTransaction (type=REFUND) records the proportional amount

### Story 14.11: Tier Computation Service

As a system,
I want customer tiers computed from lifetimePoint against configurable thresholds,
So that customers receive tier-based benefits.

**Acceptance Criteria:**

**Given** system settings define BRONZE=0, SILVER=100000, GOLD=500000, PLATINUM=1000000
**When** a customer has 120,000 lifetimePoint
**Then** the customer is assigned SILVER tier
**And** a customer with 750,000 lifetimePoint is assigned GOLD tier

### Story 14.12: Peak Tier Cache and Tier Multiplier

As a system,
I want the never-downgrade rule enforced and tier multipliers applied,
So that customers retain their highest tier and earn accelerated points.

**Acceptance Criteria:**

**Given** a customer reached GOLD tier (peak_tier=GOLD)
**When** thresholds are raised and the customer would now be SILVER
**Then** peak_tier remains GOLD and the active tier is GOLD

**Given** a GOLD tier customer with multiplier 1.5
**When** an order of 100,000 VND is confirmed
**Then** 150,000 points are earned (100,000 x 1.5)
**And** the order records base_points_earned=100000 and tier_multiplier=1.5
