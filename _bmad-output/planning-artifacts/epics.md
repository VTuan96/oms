---
stepsCompleted: ["step-01-validate-prerequisites", "step-02-design-epics", "step-03-create-stories", "step-04-implementation-complete"]
inputDocuments: ["prd.md", "architecture.md"]
implementationStatus: "COMPLETE"
totalEpics: 14
completedEpics: 14
lastUpdated: "2026-05-20"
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

## Epic List

### Epic 1: User Authentication
Users can securely log in and manage accounts.
**FRs covered:** FR1, FR2, FR3.
**Status:** âœ… DONE

### Epic 2: Customer Management
Users can add, update, delete, search, and filter customers.
**FRs covered:** FR4, FR5, FR6.
**Status:** âœ… DONE

### Epic 3: Product Management
Users can add, update, delete, search, filter products, and track stock.
**FRs covered:** FR7, FR8, FR9.
**Status:** âœ… DONE

### Epic 4: Basket System
Users can add products to a basket before placing orders.
**FRs covered:** FR14, FR15.
**Status:** âœ… DONE

### Epic 5: Order Creation
Users can place orders for customers using selected products from basket.
**FRs covered:** FR10.
**Status:** âœ… DONE

### Epic 6: Order Management
Users can view and manage existing orders.
**FRs covered:** FR11, FR12, FR13.
**Status:** âœ… DONE

### Epic 7: Reporting & Export
Generate order reports, inventory reports, and sales reports with CSV export.
**FRs covered:** FR19, FR20, FR36, FR37, FR38.
**Status:** âœ… DONE

### Epic 8: Inventory XLSX Import/Export
Import inventory records from XLSX files with delta-based updates. Export inventory records to XLSX format.
**FRs covered:** FR25, FR26, FR27.
**Status:** âœ… DONE

### Epic 9: History Tracking
Record and display order status history and product stock history.
**FRs covered:** FR30, FR31, FR32.
**Status:** âœ… DONE

### Epic 10: Product Type Classification & Variants
Products have types (CONTACT_LENS/ACCESSORIES) with variants for powers. Support for attributes and metadata.
**FRs covered:** FR33, FR34, FR35.
**Status:** âœ… DONE

### Epic 11: Voucher System
Create and manage vouchers (DISCOUNT/FREE_PRODUCT). Apply vouchers to basket items with deferred gift selection.
**FRs covered:** FR21, FR22, FR23, FR24.
**Status:** âœ… DONE

### Epic 12: Multi-Language Support
Support English and Vietnamese languages with i18n JSON files.
**FRs covered:** FR28, FR29.
**Status:** âœ… DONE

### Epic 13: Basket Customer Search Enhancement
Phone-number autocomplete for customer selection in basket. Inline customer creation from basket.
**FRs covered:** FR39, FR40.
**Status:** âœ… DONE


### Epic 14: Loyalty Point System
Customers earn points when orders are confirmed. Points reversed on returns with audit trail.
**FRs covered:** FR55, FR56, FR57, FR58, FR59, FR60, FR61.
**Status:** ✅ DONE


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
