---
stepsCompleted: ["step-01-init", "step-02-vision-goals", "step-03-personas", "step-04-functional-requirements", "step-05-non-functional-requirements", "step-06-success-metrics", "step-07-constraints", "step-08-implementation-complete"]
inputDocuments: ["docs/project-overview.md", "docs/architecture.md", "docs/data-models.md", "_bmad-output/project-context.md"]
workflowType: 'prd'
projectType: 'brownfield'
implementationStatus: 'COMPLETE'
totalEpics: 14
completedEpics: 14
lastUpdated: '2026-05-20'
---

# Product Requirements Document - Order Management System Web Migration

**Author:** OB Team
**Date:** May 2026 (Updated)
**Project:** Order Management System (Swing â†’ Spring Boot + Angular)
**Status:** Updated

---

## 1. Vision & Goals

### Vision Statement

Migrate the Order Management System from a legacy Java Swing desktop application to a modern, scalable web stack (Spring Boot backend + Angular frontend) while maintaining full feature parity with the existing system and establishing a foundation for future enhancements.

### Strategic Goals

1. **Modernize Technology Stack** â€” Replace desktop-only Swing UI with web-based architecture enabling multi-user concurrent access and cloud deployment
2. **Maintain Business Continuity** â€” Preserve all existing domain logic, business rules, and data integrity during migration
3. **Improve User Experience** â€” Deliver responsive, intuitive web UI with real-time updates and improved accessibility
4. **Enable Scalability** â€” Build stateless REST API and decoupled frontend to support horizontal scaling and microservices evolution
5. **Establish Security Foundation** â€” Implement proper authentication (JWT), password hashing (BCrypt), and secure credential management
6. **Reduce Technical Debt** â€” Eliminate hardcoded credentials, plain-text passwords, and manual SQL in favor of framework-managed patterns

### Success Criteria

- All Swing application features replicated in web stack with zero data loss
- System supports 50+ concurrent users without performance degradation
- Authentication and authorization properly implemented with industry-standard practices
- Deployment-ready with containerization support (Docker)
- Comprehensive API documentation and frontend component library

---

## 2. User Personas

### Persona 1: System Administrator
**Name:** Alex Chen  
**Role:** IT Operations Manager  
**Goals:**
- Deploy and maintain the system with minimal downtime
- Monitor system health and performance
- Manage user accounts and permissions
- Ensure data security and compliance

**Pain Points:**
- Current Swing app requires desktop installation on each machine
- No centralized user management
- Hardcoded credentials in source code create security risks
- Limited visibility into system usage and errors

**Needs:**
- Web-based deployment with centralized configuration
- User management dashboard
- System monitoring and logging
- Secure credential management

### Persona 2: Customer Service Representative
**Name:** Maria Rodriguez  
**Role:** Order Processing Specialist  
**Goals:**
- Quickly create and manage customer orders
- Search and filter customers and products efficiently
- Track order status and history
- Manage inventory and product information

**Pain Points:**
- Swing UI feels dated and slow
- Limited search capabilities
- No mobile access for remote work
- Difficult to handle multiple orders simultaneously

**Needs:**
- Fast, intuitive web interface
- Advanced search and filtering
- Real-time order status updates
- Mobile-friendly responsive design
- Bulk operations support

### Persona 3: Business Manager
**Name:** James Park  
**Role:** Operations Director  
**Goals:**
- Monitor order volume and revenue trends
- Identify top customers and products
- Ensure system reliability and uptime
- Plan for system growth

**Pain Points:**
- No reporting or analytics capabilities
- Limited visibility into system performance
- Difficult to forecast capacity needs
- No audit trail for compliance

**Needs:**
- Dashboard with key metrics and trends
- Export capabilities for reporting
- System performance visibility
- Audit logging for compliance

---

## 3. Functional Requirements

### 3.1 User Management & Authentication

**FR-1.1: User Login**
- System SHALL authenticate users via email and password
- System SHALL validate credentials against the User table
- System SHALL return JWT token on successful authentication
- System SHALL reject invalid credentials with descriptive error message
- System SHALL enforce password hashing using BCrypt (minimum 10 rounds)

**FR-1.2: Session Management**
- System SHALL maintain JWT tokens with 24-hour expiration
- System SHALL support token refresh without re-authentication
- System SHALL invalidate tokens on logout
- System SHALL prevent access to protected resources without valid token

**FR-1.3: User Account Management**
- System SHALL allow administrators to create new user accounts
- System SHALL allow users to update their own profile information
- System SHALL prevent duplicate email addresses
- System SHALL support user deactivation (soft delete)

### 3.2 Customer Management

**FR-2.1: Customer CRUD Operations**
- System SHALL support creating new customer records with name, phone, email, address, and type (PERSON/COMPANY)
- System SHALL support reading/viewing customer details
- System SHALL support updating customer information
- System SHALL support deleting customer records (with cascade handling for related orders)
- System SHALL validate email format and required fields

**FR-2.2: Customer Search & Filtering**
- System SHALL search customers by name, email, or phone number
- System SHALL filter customers by type (PERSON or COMPANY)
- System SHALL support pagination for large result sets (default 20 per page)
- System SHALL return results sorted by name (ascending)

**FR-2.3: Customer History**
- System SHALL display all orders associated with a customer
- System SHALL show order totals and dates
- System SHALL allow drilling down to order details and line items

### 3.3 Product Management

**FR-3.1: Product CRUD Operations**
- System SHALL support creating new products with name, code, price (integer), and stock quantity
- System SHALL support reading/viewing product details
- System SHALL support updating product information including price and stock
- System SHALL support deleting products (with validation for orders containing product)
- System SHALL enforce unique product codes

**FR-3.2: Product Search & Filtering**
- System SHALL search products by name or code
- System SHALL filter products by stock availability (in stock / low stock / out of stock)
- System SHALL support pagination for large product catalogs
- System SHALL return results sorted by name (ascending)

**FR-3.3: Inventory Management**
- System SHALL display current stock levels for all products
- System SHALL track stock changes when orders are created
- System SHALL prevent orders for out-of-stock products
- System SHALL support stock adjustment operations

### 3.4 Order Management

**FR-4.1: Order Creation**
- System SHALL allow creating new orders for a selected customer
- System SHALL support adding multiple line items (products) to an order
- System SHALL calculate order totals (totalPrice, totalQuantity) automatically
- System SHALL validate that products are in stock before adding to order
- System SHALL store order with date (current date) and optional note field
- System SHALL persist order and associated line items atomically

**FR-4.2: Order Viewing & Search**
- System SHALL display all orders with customer name, date, total price, and status
- System SHALL search orders by order ID or customer name
- System SHALL filter orders by date range
- System SHALL support pagination for large order lists
- System SHALL display order details including all line items with product names and prices

**FR-4.3: Order Line Items (Cart)**
- System SHALL display all line items for a given order
- System SHALL show product name, quantity, price per unit, and line total
- System SHALL support updating line item quantity (with stock validation)
- System SHALL support removing line items from order
- System SHALL recalculate order totals when line items change

**FR-4.4: Order Finalization**
- System SHALL prevent modification of finalized orders
- System SHALL support order status tracking (draft / confirmed / shipped / completed)
- System SHALL generate order confirmation with all details

### 3.5 Basket Management (Pre-Order Staging)

**FR-5.1: Basket Operations**
- System SHALL allow users to add products to a temporary basket
- System SHALL display basket contents with product details
- System SHALL support clearing the entire basket
- System SHALL support removing individual items from basket
- System SHALL allow converting basket contents to a formal order

**FR-5.2: Basket Persistence**
- System SHALL persist basket state per user session
- System SHALL clear basket on logout
- System SHALL support basket recovery if session is interrupted

### 3.6 Data Integrity & Validation

**FR-6.1: Input Validation**
- System SHALL validate all user inputs before persistence
- System SHALL enforce required fields (name, email, product code, etc.)
- System SHALL validate email format using standard regex
- System SHALL validate phone number format
- System SHALL validate numeric fields (price, quantity, stock) are non-negative integers

**FR-6.2: Business Rule Enforcement**
- System SHALL prevent duplicate customer emails
- System SHALL prevent duplicate product codes
- System SHALL prevent orders with zero line items
- System SHALL prevent negative prices or quantities
- System SHALL enforce stock availability before order confirmation

**FR-6.3: Data Consistency**
- System SHALL maintain referential integrity (no orphaned orders/line items)
- System SHALL ensure order totals match sum of line items
- System SHALL prevent concurrent modification conflicts

### 3.7 Reporting & Export

**FR-7.1: Order Reports**
- System SHALL generate order summary report (date range, customer, total revenue)
- System SHALL export order data to CSV format
- System SHALL support filtering reports by date range and customer

**FR-7.2: Product Reports**
- System SHALL generate inventory report showing stock levels
- System SHALL generate sales report showing top-selling products
- System SHALL export product data to CSV format

### 3.8 Voucher Management

**FR-8.1: Voucher CRUD**
- System SHALL support creating vouchers with a unique code, type (DISCOUNT / FREE_PRODUCT), status (ACTIVE / USED / EXPIRED), validity date range, and type-specific fields (discountType: FIXED/PERCENTAGE, discountValue, freeProductId, freeVariantId, freeProductQuantity)
- System SHALL support listing, viewing, and updating vouchers
- System SHALL enforce unique voucher codes

**FR-8.2: Voucher Application in Basket**
- System SHALL allow applying a voucher to an individual basket item
- DISCOUNT vouchers SHALL reduce the item price by the configured fixed or percentage amount
- FREE_PRODUCT vouchers SHALL add a zero-price basket item and decrement stock
- System SHALL store an immutable benefit snapshot (VoucherApplication) at application time
- System SHALL support removing an applied voucher from a basket item

**FR-8.3: Deferred Gift Selection**
- FREE_PRODUCT vouchers MAY be "deferred" (no freeProductId set) with a gift category (CONTACT_LENS or ACCESSORIES)
- When a deferred voucher is applied, the user SHALL select the specific product (and variant for CONTACT_LENS) at basket application time
- The selected product snapshot SHALL be stored in VoucherApplication

**FR-8.4: Voucher Carry-Through & Reversal**
- Voucher applications SHALL carry through to the created order and be visible in order details
- Order cancellation SHALL reverse voucher effects: stock restored, VoucherApplication removed, voucher status reset
- Order detail API SHALL return voucherApplication data per cart item (voucherCode, voucherType, discountAmount, originalPrice)

### 3.9 Inventory Management (XLSX Import/Export)

**FR-9.1: XLSX Import**
- System SHALL support importing inventory records from XLSX files
- Import SHALL use delta-based quantity updates (adds to existing stock)
- Import SHALL read product metadata from fixed columns: col 2=product_code, col 3=product_name, col 6=type, col 7=price, col 10=cost_price
- Import SHALL create or update products and variants as needed
- Each import row SHALL be snapshotted as an InventoryRow (price, cost_price, type at import time)

**FR-9.2: XLSX Export**
- System SHALL support exporting inventory records to XLSX
- Export column layout: col 2=product_code, col 4=power, col 5=quantity, col 6=type
- Export SHALL subtract stock (export deduction)
- `total_value` SHALL equal the sum of column 11 Ã— 1000

**FR-9.3: Inventory Record Management**
- System SHALL list inventory records with detail view
- System SHALL provide a downloadable XLSX template
- `InventoryRequest` SHALL default type=IMPORT and date=today when not provided
- `CreateOrderRequest` SHALL accept an optional `date` (LocalDateTime, defaults to now)

### 3.10 Multi-Language Support

**FR-10.1: Language Switching**
- System SHALL support English and Vietnamese languages
- Users SHALL be able to switch language via a navbar control without page reload
- Selected language SHALL persist across sessions via localStorage
- HTML `lang` attribute SHALL update dynamically on language change

**FR-10.2: Translation Coverage**
- All UI text SHALL be externalized into per-feature JSON translation files
- Default language SHALL be Vietnamese
- Translation files SHALL be located at `src/assets/i18n/` (en.json, vi.json)

### 3.11 History Tracking

**FR-11.1: Customer Order History**
- System SHALL provide `GET /api/customers/{id}/orders` returning all orders for a customer
- Frontend SHALL display a customer order history modal

**FR-11.2: Order Status History**
- System SHALL record status change events in an `OrderStatusEvent` entity
- System SHALL provide `GET /api/orders/{id}/history` returning the status event log
- Frontend SHALL display an order status history modal
- Users SHALL be able to navigate to order details from history entries

**FR-11.3: Product Inventory History**
- System SHALL record stock change events in a `ProductStockEvent` entity with a `StockEventSource` enum (INVENTORY_IMPORT, INVENTORY_EXPORT, ORDER_DEDUCTION, ORDER_CANCELLATION, VOUCHER_DEDUCTION, VOUCHER_REVERSAL)
- System SHALL provide `GET /api/products/{id}/history` returning the stock event log
- Frontend SHALL display a product inventory history modal

### 3.12 Product Type Classification & Variants

**FR-12.1: Product Types**
- Products SHALL have a `type` field: CONTACT_LENS or ACCESSORIES
- CONTACT_LENS products SHALL use per-power variants (`ProductVariant` entity) with power values 0â€“8 in 0.5 increments
- ACCESSORIES products SHALL use a direct `total_quantity` field
- UI forms SHALL adapt displayed fields based on product type

**FR-12.2: Product Attributes & Metadata**
- Products SHALL support an `attributes` JSON map and a `metadata` JSON map
- `packaging_color` metadata SHALL store a hex color value; a color picker SHALL be available in the product form
- CONTACT_LENS products SHALL support `dia`, `gdia`, and `gdia_type` fields with validation, CRUD, XLSX, and filter support

**FR-12.3: Basket & Order Variant Selection**
- Basket SHALL support selecting a specific power variant for CONTACT_LENS products
- Orders SHALL store the selected variant

### 3.13 Reporting Enhancements

**FR-13.1: Sales Tab**
- Reports SHALL include a Sales tab with `GET /api/v1/reports/sales` and CSV export (`GET /api/v1/reports/sales/export`)
- Sales table SHALL show product name, code, and totalSold

**FR-13.2: Date Range Filters**
- Orders and Sales report tabs SHALL provide predefined date range buttons: This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date, Custom Year
- Clicking a predefined range SHALL auto-trigger the report
- The active filter SHALL be visually highlighted

**FR-13.3: Order Status Filter**
- Orders report tab SHALL provide multi-select status filter chips: Confirmed, Cancelled, Returned
- Backend `GET /api/v1/reports/orders` SHALL accept a repeatable `statuses` query parameter
- CSV export SHALL respect the active status filter
- Orders tab SHALL support a display mode toggle: Customers view vs. Orders view (flat individual order rows)

### 3.14 Basket Customer Search

**FR-14.1: Phone-Number Autocomplete**
- Basket customer selection SHALL use a phone-number autocomplete search input instead of a dropdown
- Input SHALL be debounced and call `GET /api/v1/customers?phone={term}`
- Results SHALL appear in an autocomplete dropdown

**FR-14.2: Inline Customer Creation**
- Basket SHALL provide an inline "Add Customer" modal accessible from the search input
- On successful creation, the new customer SHALL be automatically selected in the basket


### 3.15 Loyalty Point System

**FR-15.1: Customer Point Fields**
- System SHALL add currentPoint (INT, DEFAULT 0) and lifetimePoint (INT, DEFAULT 0) fields to the Customer entity for tracking point balances

**FR-15.2: Point Earning on Order Confirmation**
- System SHALL earn points when an order transitions from DRAFT to CONFIRMED
- Points earned SHALL equal order.totalPrice
- Both currentPoint and lifetimePoint SHALL increase by the earned amount
- A PointTransaction record (type=EARN, status=SUCCESS) SHALL be created
- Idempotency SHALL be enforced via order.orderPointStatus (PENDING -> EARNED)
- Duplicate CONFIRMED attempts SHALL NOT double-earn points

**FR-15.3: Lifetime Point Immutability**
- System SHALL ensure lifetimePoint never decreases
- Only currentPoint SHALL be reduced during point reversal or admin deduction

**FR-15.4: Point Reversal on Order Return**
- System SHALL reverse earned points when a confirmed order transitions to RETURNED
- Earned points SHALL be deducted from currentPoint only (lifetimePoint unchanged)
- A PointTransaction record (type=REVERSE, status=SUCCESS) SHALL be created
- The original EARN transaction SHALL be marked REVERSED for audit integrity
- Idempotency SHALL be enforced via order.orderPointStatus (EARNED -> REVERSED)
- Duplicate RETURNED attempts SHALL NOT double-deduct points

**FR-15.5: Manual Point Adjustment**
- System SHALL allow administrators to manually adjust customer points (positive or negative)
- A description SHALL be required for each adjustment
- A PointTransaction record (type=ADJUST or DEDUCT) SHALL be created with createdBy field
- Negative currentPoint balance SHALL be prevented
- Positive adjustments SHALL affect both currentPoint and lifetimePoint
- Negative adjustments SHALL affect currentPoint only

**FR-15.6: Point Transaction History**
- System SHALL provide paginated point transaction history per customer
- Results SHALL be sorted by most recent first
- Each transaction SHALL include type, pointChange, balanceAfter, description, status, and createdAt

**FR-15.7: Concurrency Protection**
- System SHALL use pessimistic locking (SELECT ... FOR UPDATE) on customer rows during point mutations
- System SHALL retry on CannotAcquireLockException (3 retries, 50ms backoff)
- System SHALL serialize concurrent point operations to prevent race conditions

---

## 4. Non-Functional Requirements

### 4.1 Performance

**NFR-1.1: Response Time**
- API endpoints SHALL respond within 200ms for 95th percentile requests
- Search queries SHALL complete within 500ms for datasets up to 100,000 records
- Page load time SHALL not exceed 2 seconds for initial page load
- Subsequent page navigation SHALL complete within 500ms

**NFR-1.2: Throughput**
- System SHALL support minimum 50 concurrent users
- System SHALL handle 100 requests per second sustained load
- Database queries SHALL use appropriate indexes for common search patterns

**NFR-1.3: Scalability**
- Backend SHALL be stateless to enable horizontal scaling
- System SHALL support load balancing across multiple instances
- Database connection pooling SHALL support 100+ concurrent connections

### 4.2 Security

**NFR-2.1: Authentication & Authorization**
- All API endpoints (except login) SHALL require valid JWT token
- JWT tokens SHALL expire after 24 hours
- Passwords SHALL be hashed using BCrypt with minimum 10 rounds
- System SHALL prevent brute-force attacks (rate limiting on login endpoint)

**NFR-2.2: Data Protection**
- All database credentials SHALL be stored in environment variables or secure vaults
- Sensitive data (passwords, tokens) SHALL never be logged
- API responses SHALL not expose sensitive information (password hashes, internal IDs)
- HTTPS SHALL be enforced for all API communication

**NFR-2.3: SQL Injection Prevention**
- All database queries SHALL use parameterized statements
- No string concatenation in SQL queries
- Input validation SHALL be performed on all user inputs

**NFR-2.4: CORS & API Security**
- CORS SHALL be configured to allow only authorized frontend domains
- API rate limiting SHALL be implemented (100 requests per minute per user)
- API versioning SHALL be supported for backward compatibility

### 4.3 Reliability & Availability

**NFR-3.1: Uptime**
- System SHALL maintain 99.5% uptime (excluding planned maintenance)
- Planned maintenance windows SHALL be scheduled during off-peak hours
- System SHALL support graceful degradation during partial outages

**NFR-3.2: Error Handling**
- All errors SHALL be logged with timestamp, user, and context
- System SHALL return meaningful error messages to users
- System SHALL implement retry logic for transient failures
- Database connection failures SHALL trigger automatic reconnection

**NFR-3.3: Data Backup & Recovery**
- Database SHALL be backed up daily
- Backup retention policy SHALL maintain 30 days of backups
- Recovery time objective (RTO) SHALL be 1 hour
- Recovery point objective (RPO) SHALL be 1 hour

### 4.4 Usability

**NFR-4.1: Accessibility**
- UI SHALL comply with WCAG 2.1 Level AA standards
- All form inputs SHALL have associated labels
- Color SHALL not be the only means of conveying information
- Keyboard navigation SHALL be fully supported

**NFR-4.2: Responsiveness**
- UI SHALL be responsive and work on desktop, tablet, and mobile devices
- Minimum viewport width SHALL be 320px (mobile)
- Touch targets SHALL be minimum 44x44 pixels

**NFR-4.3: Internationalization**
- UI text SHALL be externalized for future localization
- Date and number formatting SHALL respect locale settings
- System SHALL support UTF-8 character encoding

### 4.5 Maintainability

**NFR-5.1: Code Quality**
- Code SHALL follow Java/TypeScript style guides
- Test coverage SHALL be minimum 70% for business logic
- Code SHALL be documented with inline comments for complex logic
- API documentation SHALL be generated from code annotations

**NFR-5.2: Deployment**
- System SHALL be containerized using Docker
- Deployment SHALL be automated via CI/CD pipeline
- Configuration SHALL be externalized (environment variables, config files)
- Database migrations SHALL be version-controlled and automated

**NFR-5.3: Monitoring & Logging**
- All API requests SHALL be logged with method, endpoint, status, and duration
- Application errors SHALL be logged with stack traces
- System metrics (CPU, memory, database connections) SHALL be monitored
- Logs SHALL be retained for minimum 30 days

---

## 5. Success Metrics

### 5.1 Functional Completeness

| Metric | Target | Measurement |
|---|---|---|
| Feature Parity | 100% | All Swing features replicated in web stack |
| Data Migration | 100% | All existing data migrated without loss |
| Test Coverage | â‰¥70% | Code coverage for business logic |
| API Documentation | 100% | All endpoints documented with examples |

### 5.2 Performance Metrics

| Metric | Target | Measurement |
|---|---|---|
| API Response Time (p95) | <200ms | Monitored via APM tools |
| Page Load Time | <2s | Measured via browser DevTools |
| Database Query Time (p95) | <100ms | Monitored via query logs |
| Concurrent Users | â‰¥50 | Load testing results |

### 5.3 Reliability Metrics

| Metric | Target | Measurement |
|---|---|---|
| System Uptime | 99.5% | Monitored via health checks |
| Error Rate | <0.1% | Percentage of failed requests |
| Mean Time to Recovery | <1 hour | Time to restore service after failure |
| Data Consistency | 100% | Audit checks for data integrity |

### 5.4 User Adoption Metrics

| Metric | Target | Measurement |
|---|---|---|
| User Satisfaction | â‰¥4.0/5.0 | Post-launch survey |
| Feature Usage | â‰¥80% | Analytics tracking |
| Support Tickets | <5/week | Help desk tracking |
| Training Completion | 100% | User training records |

### 5.5 Business Metrics

| Metric | Target | Measurement |
|---|---|---|
| Order Processing Time | -30% | Compared to Swing app |
| Customer Satisfaction | â‰¥4.2/5.0 | Customer feedback |
| System Cost | -20% | Infrastructure cost reduction |
| Time to Market | <6 months | Project timeline |

---

## 6. Constraints & Assumptions

### 6.1 Technical Constraints

**C-1.1: Database Schema**
- Existing MySQL schema in `orderdb` SHALL be preserved
- No breaking schema changes without data migration plan
- `order` is a reserved SQL keyword and must be escaped in queries
- Price and quantity fields are integers (no decimal types)

**C-1.2: Technology Stack**
- Backend SHALL use Spring Boot (Java)
- Frontend SHALL use Angular (TypeScript)
- Database SHALL remain MySQL (no migration to other databases)
- Deployment target is Linux-based servers

**C-1.3: Legacy System Integration**
- Swing application SHALL remain operational during migration
- Both systems SHALL access the same database during transition period
- Data synchronization between systems must be maintained

### 6.2 Business Constraints

**C-2.1: Timeline**
- Project SHALL be completed within 6 months
- Phased rollout with pilot group before full deployment
- Swing application support SHALL continue for 3 months post-launch

**C-2.2: Budget**
- Infrastructure costs SHALL not exceed current Swing deployment costs
- Development team size is fixed at 4 engineers
- Third-party services (CDN, monitoring) budget is limited to $500/month

**C-2.3: Compliance**
- System SHALL comply with data protection regulations (GDPR, local privacy laws)
- Audit logging SHALL be maintained for compliance purposes
- User data SHALL not be shared with third parties

### 6.3 Organizational Constraints

**C-3.1: Team & Skills**
- Development team has Spring Boot experience but limited Angular expertise
- DevOps team has Docker/Kubernetes experience
- QA team is small (2 people) â€” automation is critical

**C-3.2: Stakeholder Availability**
- Business stakeholders available for requirements review 2 hours/week
- Product owner available for decisions 1 hour/day
- End users available for UAT 1 week before launch

### 6.4 Assumptions

**A-1: Data Integrity**
- Existing database is in consistent state with no orphaned records
- All customer, product, and order data is valid and complete
- No data cleanup is required before migration

**A-2: User Adoption**
- End users will accept web-based interface as replacement for Swing
- Training will be sufficient for users to adopt new system
- No significant workflow changes required

**A-3: Infrastructure**
- Cloud infrastructure (AWS/Azure) will be available for deployment
- Network bandwidth is sufficient for web traffic
- Database server will remain accessible during migration

**A-4: Third-Party Services**
- Spring Boot and Angular frameworks will remain actively maintained
- MySQL driver and libraries will be compatible with target versions
- No breaking changes in dependencies during project timeline

**A-5: Security**
- Current database credentials can be securely migrated to environment variables
- SSL/TLS certificates will be available for HTTPS
- No additional compliance requirements beyond current regulations

---

## 7. Out of Scope

The following items are explicitly out of scope for this migration project:

- **Mobile Native Apps** â€” Web-responsive design only; no iOS/Android native apps
- **Advanced Analytics** â€” Basic reporting only; no BI/data warehouse integration
- **Multi-Tenancy** â€” Single-tenant deployment; no SaaS multi-tenant architecture
- **Workflow Automation** â€” No workflow engine or approval processes
- **Integration with External Systems** â€” No ERP, CRM, or third-party integrations
- **Advanced Permissions** â€” Basic role-based access control only; no fine-grained permissions
- **Real-Time Collaboration** â€” No concurrent editing or real-time updates
- **Mobile Offline Support** â€” No offline-first capabilities

---

## 8. Dependencies & Risks

### 8.1 External Dependencies

- MySQL database availability and performance
- Spring Boot and Angular framework stability
- Cloud infrastructure provider (AWS/Azure) availability
- Third-party libraries and their maintenance

### 8.2 Key Risks

| Risk | Probability | Impact | Mitigation |
|---|---|---|---|
| Data migration issues | Medium | High | Comprehensive data validation and rollback plan |
| Performance degradation | Medium | High | Load testing and optimization before launch |
| User adoption resistance | Low | Medium | Comprehensive training and support |
| Security vulnerabilities | Low | High | Security code review and penetration testing |
| Timeline slippage | Medium | Medium | Agile methodology with regular sprint reviews |

---

## 9. Success Criteria for Launch

The system is ready for production launch when:

1. âœ“ All functional requirements implemented and tested
2. âœ“ Performance benchmarks met (response time, throughput, concurrent users)
3. âœ“ Security audit completed with no critical findings
4. âœ“ Data migration validated with 100% accuracy
5. âœ“ User acceptance testing passed with â‰¥95% pass rate
6. âœ“ Documentation complete (API, deployment, user guides)
7. âœ“ Monitoring and alerting configured
8. âœ“ Disaster recovery plan tested
9. âœ“ Support team trained and ready
10. âœ“ Stakeholder sign-off obtained

---

## 10. Implemented Enhancements (Post-Initial Release)

The following features and bugfixes were implemented after the initial migration was completed. They are fully reflected in FR-3.8 through FR-3.14 above.

### 10.1 Feature Summary

| Feature | Description |
|---|---|
| **Voucher Module** | Full voucher system: DISCOUNT and FREE_PRODUCT types, per-basket-item application, immutable VoucherApplication snapshot, carry-through to orders, reversal on cancellation |
| **Voucher Deferred Gift Selection** | FREE_PRODUCT vouchers with no pre-set product; gift category (CONTACT_LENS/ACCESSORIES) set on voucher, product selected at basket application time |
| **Product Type Classification & Variants** | `Product.type` (CONTACT_LENS/ACCESSORIES); ProductVariant entity for per-power quantities (0â€“8 in 0.5 steps); `attributes` and `metadata` JSON columns; `packaging_color` hex metadata |
| **Product Attributes & CONTACT_LENS Fields** | `dia`, `gdia`, `gdia_type` fields on CONTACT_LENS products with validation, CRUD, XLSX, and filter support |
| **Inventory XLSX Import/Export** | Delta-based XLSX import creating/updating products and variants; fixed-column XLSX export; InventoryRow price/cost_price/type snapshots; template download |
| **Product List & Variant Updates** | Product list sorted by name ascending; variant view mode toggle (`GET /api/v1/products/variants`); XLSX column remapping (col 2=code, col 3=name) |
| **Product Enhancements & UX** | Multi-select power filter; persist search filters and pagination across navigation; Order ID search in order list; navigate to order details from history entries |
| **Basket Customer Search** | Phone-number autocomplete replacing customer dropdown; debounced `GET /api/v1/customers?phone={term}`; inline "Add Customer" modal with auto-select |
| **Basket & Order Improvements** | `CreateOrderRequest` optional `date` field; `InventoryRequest` defaults type=IMPORT and date=today; order cancellation restores variant quantities with pessimistic locking and retry |
| **History Tracking** | Customer order history; OrderStatusEvent entity with status change log; ProductStockEvent entity with StockEventSource enum; frontend modals for all three |
| **Multi-Language Support** | English and Vietnamese i18n; TranslationService with localStorage persistence; language switcher in navbar; JSON translation files per feature module; default language Vietnamese |
| **Reports â€” Sales Tab** | New Sales tab: `GET /api/v1/reports/sales` and CSV export; table shows product name, code, totalSold |
| **Reports â€” Date Range Filters** | Predefined date range buttons on Orders and Sales tabs (This Week, This Month, Last Month, Last 3 Months, This Year, Last Year, Custom Date, Custom Year); auto-trigger on click; active filter highlight |
| **Reports â€” Order Status Filter** | Multi-select status filter chips (Confirmed, Cancelled, Returned); `statuses` repeatable query param; CSV export respects filter; Customers vs. Orders display mode toggle |
| **Timestamp Migration** | `order.date` and `cart.date` migrated from DATE to TIMESTAMP (`created_at`); `basket` gained `created_at`; Java LocalDate â†’ LocalDateTime; frontend displays `dd/MM/yyyy HH:mm` |
| **UUID Entity Migration** | All entity PKs migrated from Integer/Long to UUID String (CHAR(36)); FK constraints dropped; application-layer referential integrity; Flyway V18 |
| **Loyalty Point System** | Points earned on order confirmation (totalPrice); reversed on return (currentPoint only); manual admin adjustments; paginated transaction history; concurrency protection via @Retryable + PESSIMISTIC_WRITE lock |
| **Price Display Cleanup** | Removed Ã—1000 multiplication from VND Currency Pipe; prices display as-is; removed price unit hint text from product and voucher forms |

### 10.2 Bugfix Summary

| Bugfix | Description |
|---|---|
| **CORS Production Fix** | Added `https://admin.lensbox.vn` to CORS allowed origins in SecurityConfig |
| **Database Schema CHARâ†’VARCHAR Fix** | Flyway V19 migration converting CHAR(36) to VARCHAR(36) for all UUID columns |
| **Frontend UUID ID Type Fix** | All Angular models changed from `number` to `string` for ID fields |
| **Hibernate Column Mapping Fix** | Removed duplicate logical column mappings in Order, Cart, Basket entities (raw FK fields conflicting with @ManyToOne) |
| **i18n Loading Fix** | Fixed TranslationService fetch() handling of 304 Not Modified responses causing empty translation resources |
| **Token Expiration Handling Fix** | Added on-demand token refresh in Angular HttpInterceptor; expired tokens trigger refresh or logout |
| **Voucher 100% Discount Fix** | Fixed BasketService treating price=0 as "no price set"; fixed stock deduction gated on `price > 0` skipping fully-discounted items |
| **Voucher Order Details Display Fix** | Order detail API now returns `voucherApplication` per cart item; frontend shows original price struck-through, voucher code, discounted price, and voucher summary section |