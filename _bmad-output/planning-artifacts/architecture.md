---
stepsCompleted: [1, 2, 3, 4, 5, 6, 7, 8]
inputDocuments: ['_bmad-output/planning-artifacts/prd.md', '_bmad-output/project-context.md', 'docs/architecture.md', 'docs/data-models.md', 'docs/project-overview.md']
workflowType: 'architecture'
project_name: '01_OMS-Desktop_20260406'
user_name: 'OB Team'
date: 'May 2026'
lastStep: 8
status: 'implemented'
completedAt: 'May 2026'
implementationStatus: 'COMPLETE'
totalEpics: 14
completedEpics: 14
---

# Architecture Decision Document — Order Management System Web Migration

_This document builds collaboratively through step-by-step discovery. Sections are appended as we work through each architectural decision together._


## Project Context Analysis

### Requirements Overview

**Functional Requirements:**
7 feature areas requiring REST API coverage: Authentication, Customer Management, Product Management, Order Management, Basket (pre-order staging), Data Validation, and Reporting. All CRUD operations need corresponding API endpoints with search/filter support. Basket-to-Order conversion requires atomic transactional writes.

**Non-Functional Requirements:**
- Performance: API p95 < 200ms, page load < 2s, 50+ concurrent users
- Security: JWT authentication, BCrypt password hashing, parameterized SQL, HTTPS
- Reliability: 99.5% uptime, Docker containerization, externalized config
- Maintainability: 70% test coverage on business logic, CI/CD pipeline

**Scale & Complexity:**
- Complexity level: Medium
- Primary domain: Full-stack web (Spring Boot REST API + Angular SPA)
- Estimated architectural components: 6 domain modules + cross-cutting concerns

### Technical Constraints & Dependencies

- MySQL `orderdb` schema must be preserved — no breaking schema changes
- `price`, `totalPrice`, `stock`, `quantity` fields are `int` — no `BigDecimal` or `double`
- `order` is a reserved SQL keyword — must escape as `` `order` `` in all raw SQL
- `Basket` and `Cart` are distinct entities with different lifecycles
- `Customer.type` enum: `PERSON` / `COMPANY` — serialize as string in API
- Passwords currently plain text in DB — BCrypt required in new system
- DB credentials must be externalized to environment variables
- Swing app remains operational during migration — both access same DB

### Cross-Cutting Concerns Identified

1. JWT authentication filter on all protected endpoints
2. Bean Validation (`@Valid`) on all request DTOs
3. Global exception handler (`@ControllerAdvice`) for consistent error responses
4. SQL keyword escaping for `order` table in all queries
5. Integer-only arithmetic for price/quantity (no floating point)
6. CORS configuration allowing Angular frontend origin
7. Audit logging for compliance requirements


## Starter Template Evaluation

### Primary Technology Domain

Full-stack web application — Spring Boot REST API backend + Angular SPA frontend.

### Selected Starters

**Backend — Spring Boot 3.5.x via Spring Initializr**

```bash
curl https://start.spring.io/starter.zip \
  -d type=maven-project \
  -d language=java \
  -d bootVersion=3.5.0 \
  -d baseDir=spring-boot \
  -d groupId=com.oms \
  -d artifactId=oms-backend \
  -d javaVersion=21 \
  -d dependencies=web,data-jpa,mysql,security,validation,lombok \
  -o spring-boot.zip
```

**Frontend — Angular CLI 21**

```bash
npm install -g @angular/cli@21
ng new angular --routing --style=scss --standalone
```

### Architectural Decisions Provided by Starters

**Language & Runtime:**
- Java 21 LTS (Spring Boot 3.5 baseline)
- TypeScript 5.x (Angular 21 baseline)

**Build Tooling:**
- Maven (backend) — `pom.xml` dependency management
- Angular CLI + esbuild (frontend) — fast builds, `angular.json` config

**Backend Decisions Made:**
- Embedded Tomcat server
- Spring Security auto-configuration
- Hibernate JPA + HikariCP connection pool
- Jackson JSON serialization (with JavaTimeModule for LocalDate)
- Bean Validation (Jakarta Validation API)
- Lombok for boilerplate reduction

**Frontend Decisions Made:**
- Standalone components (no NgModules — Angular 17+ pattern)
- Angular Router for SPA navigation
- SCSS styling
- Karma/Jasmine test setup
- HttpClient for API communication

**Rationale:**
Spring Boot 3.5 chosen over 4.0 — lower migration risk, stable Jakarta EE 10, Java 21 LTS support. Angular 21 chosen for signal-based reactivity, zoneless change detection, and active LTS support through May 2027.

**Note:** Project initialization using these commands should be the first implementation stories.


## Core Architectural Decisions

### Data Architecture

| Decision | Choice | Version | Rationale |
|---|---|---|---|
| ORM | Spring Data JPA + Hibernate | Hibernate 6.x | Entity mapping, JPQL for complex queries, native SQL fallback for reserved keywords |
| DB Migrations | Flyway | 10.x | Version-controlled SQL migrations, auto-run on startup |
| Connection Pool | HikariCP | Bundled with Spring Boot | High-performance, default Spring Boot pool |
| Caching | None (MVP) | — | Deferred post-MVP; add Redis if performance requires |
| DB Schema | Preserve existing `orderdb` | — | No breaking changes; Flyway manages incremental changes |

### Authentication & Security

| Decision | Choice | Version | Rationale |
|---|---|---|---|
| Auth method | JWT (stateless) | — | Fits stateless backend, 50+ concurrent users |
| JWT library | jjwt | 0.12.x | Widely used, actively maintained |
| Password hashing | BCrypt | Spring Security built-in | Industry standard, replaces plain-text passwords |
| Token expiry | 24 hours | — | Per PRD FR-1.2 |
| Authorization | Spring Security `@PreAuthorize` | Spring Security 6.x | Role-based access control |
| Rate limiting | Bucket4j on login endpoint | 8.x | Brute-force protection per NFR-2.1 |

### API & Communication

| Decision | Choice | Rationale |
|---|---|---|
| API style | REST (JSON/HTTP) | Standard, well-understood, fits Angular HttpClient |
| URL versioning | `/api/v1/` prefix | Backward compatibility support |
| Error format | `ApiError {status, message, timestamp, errors[]}` | Consistent error handling across all endpoints |
| API documentation | SpringDoc OpenAPI 3 (Swagger UI) | Auto-generated from annotations |
| CORS | Configured for `localhost:4200` (dev) + production domain | Angular SPA access |

### Frontend Architecture

| Decision | Choice | Version | Rationale |
|---|---|---|---|
| State management | Angular Signals | Angular 21 built-in | No NgRx overhead needed at this scale |
| HTTP client | `HttpClient` with typed service classes | Angular 21 | One service per domain entity |
| Auth integration | `HttpInterceptor` for JWT attachment | Angular 21 | Automatic token injection + 401 redirect |
| Routing | Lazy-loaded routes per feature | Angular Router 21 | Performance, code splitting |
| UI components | Angular Material 21 | 21.x | Consistent with Angular version, accessible |
| Forms | Reactive Forms (`FormGroup`/`FormControl`) | Angular 21 | Mirrors Swing Helper validation pattern |
| Error handling | Global `ErrorHandler` + toast notifications | — | Consistent UX for all API errors |

### Infrastructure & Deployment

| Decision | Choice | Rationale |
|---|---|---|
| Containerization | Docker (separate Dockerfiles) | Per PRD NFR-5.2 |
| Local dev orchestration | `docker-compose.yml` (backend + frontend + MySQL) | Single command local setup |
| CI/CD | GitHub Actions | `.github/workflows/` |
| Config management | `application.properties` + env var overrides | Externalized credentials per security rules |
| Monitoring | Spring Boot Actuator + health endpoints | Built-in, zero config |
| Logging | SLF4J + Logback | Spring Boot default |

### Decision Impact Analysis

**Implementation Sequence:**
1. Spring Boot project init (Spring Initializr)
2. Angular project init (Angular CLI)
3. Flyway baseline migration from existing schema
4. Spring Security + JWT auth
5. Domain entity + repository + service + controller per module
6. Angular services + components per feature

**Cross-Component Dependencies:**
- JWT token issued by backend → consumed by Angular `HttpInterceptor`
- Flyway migrations → must run before any JPA entity operations
- `ApiError` format → must be consistent across all controllers and Angular error handler
- `Customer.type` enum → serialized as string in both Spring (`@JsonValue`) and Angular (`'PERSON' | 'COMPANY'`)


## Implementation Patterns & Consistency Rules

### Naming Patterns

**Database Naming:**
- Tables: `snake_case` singular — `user`, `customer`, `product`, `order`, `basket`, `cart`
- Columns: `snake_case` — `customer_id`, `total_price`, `created_at`
- Indexes: `idx_{table}_{column}` — `idx_customer_email`
- Foreign keys: `fk_{table}_{referenced_table}` — `fk_cart_order`
- ⚠️ `order` is a reserved SQL keyword — always escape as `` `order` `` in native queries

**REST API Naming:**
- Endpoints: `kebab-case` plural nouns — `/api/v1/customers`, `/api/v1/products`, `/api/v1/orders`
- Path params: `camelCase` — `/api/v1/customers/{customerId}`
- Query params: `camelCase` — `?customerName=&type=PERSON`
- HTTP verbs: `GET` (read), `POST` (create), `PUT` (full update), `PATCH` (partial), `DELETE`

**Java Naming:**
- Classes: `PascalCase` — `CustomerController`, `OrderService`, `ProductRepository`
- Methods/fields: `camelCase` — `findByCustomerId()`, `totalPrice`
- Constants: `UPPER_SNAKE_CASE` — `MAX_PAGE_SIZE`
- Packages: `lowercase` — `com.oms.customer`, `com.oms.order`

**Angular Naming:**
- Component files: `kebab-case` — `customer-list.component.ts`
- Component classes: `PascalCase` — `CustomerListComponent`
- Service files: `kebab-case` — `customer.service.ts`
- Service classes: `PascalCase` — `CustomerService`
- Interfaces/models: `PascalCase` — `Customer`, `Order`, `Product`

### API Response Formats

**Single resource success:**
```json
{ "data": { "id": 1, "name": "Acme Corp", "type": "COMPANY" } }
```

**Paginated list success:**
```json
{ "data": [...], "page": 0, "size": 20, "total": 150 }
```

**Error response:**
```json
{ "status": 400, "message": "Validation failed", "timestamp": "2026-04-07T10:00:00Z", "errors": ["name is required"] }
```

**All agents MUST use these exact response structures — no variations.**

### Data Format Patterns

- JSON field naming: `camelCase` — `customerId`, `totalPrice`, `createdAt`
- Dates: ISO 8601 string — `"2026-04-07"` (LocalDate) or `"2026-04-07T10:00:00Z"` (LocalDateTime)
- Enums: Always string — `"PERSON"`, `"COMPANY"` (never ordinal `0`, `1`)
- Prices/quantities: Integer — `1500` not `15.00` or `"1500"`
- Booleans: `true`/`false` (never `1`/`0`)
- Null handling: Omit null fields from responses unless explicitly required

### Error Handling Patterns

**Backend:**
- All exceptions caught by `@ControllerAdvice` global handler
- Business validation → `400 Bad Request` + `ApiError`
- Not found → `404 Not Found` + `ApiError`
- Auth failure → `401 Unauthorized`
- Access denied → `403 Forbidden`
- Server error → `500 Internal Server Error` (no stack trace in response)

**Frontend:**
- `HttpInterceptor` catches all HTTP errors
- `401` → clear token + redirect to `/login`
- `400` → display validation errors from `errors[]` array
- `500` → display generic error toast
- Never expose raw error objects to users

### Process Patterns

**Loading States:**
- Use Angular Signals: `isLoading = signal(false)`
- Set `true` before API call, `false` in `finalize()` operator
- Show spinner/skeleton while loading, never blank screen

**Form Validation:**
- Validate on submit AND on blur for required fields
- Show inline error messages below each field
- Disable submit button while `isLoading` is true
- Mirror Swing `Helper.isFieldEmpty()` / `Helper.isEmailValid()` logic server-side with `@NotBlank`, `@Email`

**Enforcement Guidelines — All AI Agents MUST:**
- Use `ApiError` format for ALL error responses — no custom error shapes
- Use `camelCase` for all JSON fields
- Serialize enums as strings
- Use integer types for price/quantity — never `double` or `BigDecimal`
- Escape `` `order` `` in all native SQL queries
- Use `@Valid` on all controller method parameters accepting request bodies
- Use `ResponseEntity<T>` return type on all REST controller methods


## Project Structure & Boundaries

### Backend — `backend/spring-boot/`

```
backend/spring-boot/
├── pom.xml                          # Maven build — Spring Boot 3.5, Java 21
├── Dockerfile                       # Multi-stage build
├── .env.example                     # Template for required env vars
├── src/
│   ├── main/
│   │   ├── java/com/oms/
│   │   │   ├── OmsApplication.java  # ★ Entry point
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java      # Spring Security + JWT filter chain
│   │   │   │   ├── CorsConfig.java          # CORS for Angular origin
│   │   │   │   └── JacksonConfig.java       # JavaTimeModule for LocalDate
│   │   │   ├── common/
│   │   │   │   ├── ApiError.java            # Standard error response DTO
│   │   │   │   ├── ApiResponse.java         # Standard success response wrapper
│   │   │   │   ├── PagedResponse.java       # Paginated list response
│   │   │   │   └── GlobalExceptionHandler.java  # @ControllerAdvice
│   │   │   ├── security/
│   │   │   │   ├── JwtUtil.java             # Token generation/validation (jjwt)
│   │   │   │   ├── JwtAuthFilter.java       # OncePerRequestFilter
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   ├── user/
│   │   │   │   ├── User.java                # @Entity
│   │   │   │   ├── UserRepository.java      # JpaRepository
│   │   │   │   ├── UserService.java
│   │   │   │   └── AuthController.java      # POST /api/v1/auth/login
│   │   │   ├── customer/
│   │   │   │   ├── Customer.java            # @Entity (TYPE enum)
│   │   │   │   ├── CustomerRepository.java
│   │   │   │   ├── CustomerService.java
│   │   │   │   ├── CustomerController.java  # /api/v1/customers
│   │   │   │   └── dto/
│   │   │   │       ├── CustomerRequest.java
│   │   │   │       └── CustomerResponse.java
│   │   │   ├── product/
│   │   │   │   ├── Product.java             # @Entity — type: CONTACT_LENS | ACCESSORIES
│   │   │   │   │                            #   attributes (JSON map), metadata (JSON map)
│   │   │   │   ├── ProductVariant.java      # @Entity — per-power quantities (0–8, 0.5 steps)
│   │   │   │   ├── ProductStockEvent.java   # @Entity — stock change audit (StockEventSource enum)
│   │   │   │   ├── ProductRepository.java
│   │   │   │   ├── ProductVariantRepository.java
│   │   │   │   ├── ProductService.java
│   │   │   │   ├── ProductController.java   # /api/v1/products, /api/v1/products/variants
│   │   │   │   └── dto/
│   │   │   ├── order/
│   │   │   │   ├── Order.java               # @Entity — table name escaped; created_at (LocalDateTime)
│   │   │   │   ├── OrderStatusEvent.java    # @Entity — status change audit log
│   │   │   │   ├── OrderRepository.java
│   │   │   │   ├── OrderService.java        # Computes totalPrice/totalQuantity; cancellation restores stock
│   │   │   │   ├── OrderController.java     # /api/v1/orders
│   │   │   │   └── dto/
│   │   │   ├── basket/
│   │   │   │   ├── Basket.java              # created_at (LocalDateTime)
│   │   │   │   ├── BasketRepository.java
│   │   │   │   ├── BasketService.java
│   │   │   │   ├── BasketController.java    # /api/v1/baskets
│   │   │   │   └── dto/
│   │   │   ├── cart/
│   │   │   │   ├── Cart.java                # created_at (LocalDateTime)
│   │   │   │   ├── CartRepository.java
│   │   │   │   ├── CartService.java
│   │   │   │   ├── CartController.java      # /api/v1/carts
│   │   │   │   └── dto/
│   │   │   ├── voucher/
│   │   │   │   ├── Voucher.java             # @Entity — VoucherType, VoucherStatus, discountType
│   │   │   │   ├── VoucherApplication.java  # @Entity — immutable benefit snapshot per basket item
│   │   │   │   ├── VoucherRepository.java
│   │   │   │   ├── VoucherService.java      # Apply/remove; carry-through to order; reversal
│   │   │   │   ├── VoucherController.java   # /api/v1/vouchers
│   │   │   │   └── dto/
│   │   │   ├── inventory/
│   │   │   │   ├── InventoryRecord.java     # @Entity — import/export record header
│   │   │   │   ├── InventoryRow.java        # @Entity — per-row snapshot (price, cost_price, type)
│   │   │   │   ├── InventoryRepository.java
│   │   │   │   ├── InventoryService.java    # Delta-based XLSX import; export; syncTotalQuantity
│   │   │   │   ├── InventoryController.java # /api/v1/inventory
│   │   │   │   └── dto/
│   │   │   └── report/
│   │   │       ├── ReportService.java       # Orders report, Sales report; date-range + status filters
│   │   │       └── ReportController.java    # /api/v1/reports/orders, /api/v1/reports/sales
│   │   └── resources/
│   │       ├── application.properties       # Base config (no credentials)
│   │       ├── application-dev.properties   # Dev overrides
│   │       ├── application-prod.properties  # Prod overrides (env vars)
│   │       └── db/migration/
│   │           ├── V1__baseline_schema.sql  # Existing orderdb schema
│   │           ├── V2__add_indexes.sql
│   │           ├── V18__uuid_migration.sql  # All PKs migrated to UUID String (CHAR(36))
│   │           └── V19__char_to_varchar.sql # CHAR(36) → VARCHAR(36) for all UUID columns
│   └── test/
│       └── java/com/oms/
│           ├── customer/CustomerServiceTest.java
│           ├── product/ProductServiceTest.java
│           ├── order/OrderServiceTest.java
│           └── security/JwtUtilTest.java
```

### Frontend — `frontend/angular/`

```
frontend/angular/
├── package.json                     # Angular 21, Angular Material 21
├── angular.json                     # CLI config
├── tsconfig.json
├── Dockerfile                       # Nginx-based production image
├── .env.example
├── src/
│   ├── main.ts                      # ★ Entry point
│   ├── app/
│   │   ├── app.config.ts            # Standalone app config (providers)
│   │   ├── app.routes.ts            # Root lazy-loaded routes
│   │   ├── core/
│   │   │   ├── interceptors/
│   │   │   │   └── auth.interceptor.ts      # JWT attachment + 401 redirect
│   │   │   ├── guards/
│   │   │   │   └── auth.guard.ts            # Route protection
│   │   │   ├── services/
│   │   │   │   └── auth.service.ts          # Login, token storage, user signal
│   │   │   └── models/
│   │   │       └── api-error.model.ts       # ApiError interface
│   │   ├── shared/
│   │   │   ├── components/
│   │   │   │   ├── loading-spinner/
│   │   │   │   ├── confirm-dialog/
│   │   │   │   └── error-toast/
│   │   │   └── validators/
│   │   │       └── email.validator.ts
│   │   ├── features/
│   │   │   ├── auth/
│   │   │   │   ├── login/
│   │   │   │   │   ├── login.component.ts
│   │   │   │   │   └── login.component.html
│   │   │   │   └── auth.routes.ts
│   │   │   ├── customers/
│   │   │   │   ├── customer-list/
│   │   │   │   ├── customer-form/
│   │   │   │   ├── customer.service.ts
│   │   │   │   ├── customer.model.ts        # Customer interface + TYPE enum; id: string (UUID)
│   │   │   │   └── customers.routes.ts
│   │   │   ├── products/
│   │   │   │   ├── product-list/            # Variant view mode toggle
│   │   │   │   ├── product-form/            # Type-adaptive fields; color picker
│   │   │   │   ├── product-detail/          # Product detail + inventory history modal
│   │   │   │   ├── product.service.ts
│   │   │   │   ├── product.model.ts         # id: string (UUID); type, attributes, metadata
│   │   │   │   └── products.routes.ts
│   │   │   ├── orders/
│   │   │   │   ├── order-list/              # Order ID search; status history modal
│   │   │   │   ├── order-detail/            # Voucher summary; struck-through original prices
│   │   │   │   ├── order-create/
│   │   │   │   ├── order.service.ts
│   │   │   │   ├── order.model.ts           # id: string (UUID)
│   │   │   │   └── orders.routes.ts
│   │   │   ├── basket/
│   │   │   │   ├── basket/                  # Phone autocomplete; inline Add Customer modal
│   │   │   │   ├── basket.service.ts
│   │   │   │   ├── basket.model.ts          # id: string (UUID)
│   │   │   │   └── basket.routes.ts
│   │   │   ├── vouchers/
│   │   │   │   ├── voucher-list/
│   │   │   │   ├── voucher-form/
│   │   │   │   ├── voucher.service.ts
│   │   │   │   ├── voucher.model.ts         # VoucherType, VoucherStatus, discountType enums
│   │   │   │   └── vouchers.routes.ts
│   │   │   ├── inventory/
│   │   │   │   ├── inventory-list/
│   │   │   │   ├── inventory-detail/
│   │   │   │   ├── inventory.service.ts     # XLSX upload/download
│   │   │   │   ├── inventory.model.ts
│   │   │   │   └── inventory.routes.ts
│   │   │   ├── reports/
│   │   │   │   ├── reports.component.ts     # Tabs: Orders, Sales
│   │   │   │   ├── report.service.ts        # Date range filters; status filter; CSV export
│   │   │   │   ├── report.model.ts
│   │   │   │   └── reports.routes.ts
│   │   │   └── dashboard/
│   │   │       ├── dashboard.component.ts
│   │   │       └── dashboard.routes.ts
│   │   └── layout/
│   │       ├── navbar/                      # Language switcher
│   │       └── sidebar/
│   ├── assets/
│   │   └── i18n/
│   │       ├── en.json                      # English translations (per-feature keys)
│   │       └── vi.json                      # Vietnamese translations (default language)
│   └── environments/
│       ├── environment.ts           # Dev: localhost:8080
│       └── environment.prod.ts      # Prod: API URL from env
```

### Docker Compose — Local Dev

```
docker-compose.yml                   # Backend + Frontend + MySQL
.github/
└── workflows/
    ├── backend-ci.yml               # Maven build + test
    └── frontend-ci.yml              # npm build + test
```

### Architectural Boundaries

**API Boundary:** All frontend-backend communication via `/api/v1/` REST endpoints. No direct DB access from frontend.

**Auth Boundary:** JWT issued at `/api/v1/auth/login`. All other endpoints require `Authorization: Bearer <token>` header. Angular `HttpInterceptor` handles attachment automatically.

**Data Boundary:** All DB access through JPA repositories. No raw SQL except in `@Query` native queries (required for `order` keyword escaping and complex filters).

**Feature Boundary:** Each domain (customer, product, order, basket, cart) is a self-contained package on the backend and a lazy-loaded feature route on the frontend.

### Requirements to Structure Mapping

| Feature Area | Backend Package | Frontend Feature |
|---|---|---|
| Authentication | `security/` + `user/` | `features/auth/` |
| Customer Management | `customer/` | `features/customers/` |
| Product Management | `product/` | `features/products/` |
| Order Management | `order/` + `cart/` | `features/orders/` |
| Basket Staging | `basket/` | `features/basket/` |
| Dashboard | — | `features/dashboard/` |
| Voucher Management | `voucher/` | `features/vouchers/` |
| Inventory (XLSX) | `inventory/` | `features/inventory/` |
| Reporting | `report/` | `features/reports/` |
| History Tracking | `order/OrderStatusEvent` + `product/ProductStockEvent` | Modals in `features/orders/` + `features/products/` |
| Multi-Language | — (TranslationService) | `core/services/translation.service.ts` + `assets/i18n/` |
| Shared/Cross-cutting | `common/` + `config/` | `core/` + `shared/` |


## Post-Migration Architecture Changes

This section documents significant architectural decisions made after the initial migration was completed.

### UUID Primary Keys

All entity primary keys were migrated from `Integer`/`Long` to `String` UUID (Flyway V18, V19):

- All JPA entities use `@Id String id` with application-generated UUIDs (`UUID.randomUUID().toString()`)
- All `JpaRepository<Entity, String>` — no numeric IDs anywhere
- All FK constraints were **dropped** from the database; referential integrity is enforced at the application layer
- All `@ManyToOne` / `@OneToMany` JPA relationship annotations were removed; FK fields are plain `String` columns
- All Angular model interfaces use `id: string` (not `number`)
- Flyway V19 converted CHAR(36) → VARCHAR(36) for all UUID columns

### Timestamp Migration

`order.date` and `cart.date` columns were migrated from `DATE` to `TIMESTAMP` and renamed to `created_at`. The `basket` table also gained a `created_at` column:

- Java: `LocalDate` → `LocalDateTime` for all affected fields
- Frontend: dates display as `dd/MM/yyyy HH:mm`
- Report date inputs remain date-only; the backend converts them to `LocalDateTime` range boundaries

### Multi-Language Support Architecture

- `TranslationService` (Angular) loads JSON translation files from `src/assets/i18n/`
- Language selection persists in `localStorage`; switching is instant (no page reload)
- HTML `lang` attribute is updated dynamically
- Translation keys are organized per feature module within the JSON files
- Default language: Vietnamese (`vi`)
- 304 Not Modified responses from the browser cache are handled gracefully

### Voucher System Architecture

- `Voucher` entity holds the voucher definition (type, status, discount rules, free product config)
- `VoucherApplication` entity stores an **immutable snapshot** of the benefit at the moment of application (voucherCode, voucherType, discountAmount, originalPrice, free product details)
- Vouchers are applied per basket item, not per basket
- On order conversion, VoucherApplications carry through to cart items
- On order cancellation, voucher effects are fully reversed (stock restored, VoucherApplication removed, voucher status reset)
- FREE_PRODUCT "deferred" vouchers store a `gift_category` (CONTACT_LENS/ACCESSORIES); the specific product is selected at basket application time

#### Order-Level Voucher Extensions (Phase 2)

- `VoucherApplicability` enum: `ITEM` (default, matches existing behavior), `ORDER` (applies to order subtotal)
- `voucher.applicability` and `voucher.minimum_order_value` columns added
- `CheckoutSummaryCalculator` enforces fixed discount hierarchy: item price to item voucher to item subtotal to order voucher to point redemption
- Order voucher applied/removed via `basket_checkout_state`; flushed to `order` at convert time
- Proportional reversal on partial return: refunded discount = order voucher discount x proportion

### Inventory XLSX Processing

- Import is **delta-based**: quantities are added to existing stock, not replaced
- Each import row is snapshotted as an `InventoryRow` entity (price, cost_price, type at import time)
- Fixed column layout for import: col 2=product_code, col 3=product_name, col 6=type, col 7=price, col 10=cost_price
- Fixed column layout for export: col 2=product_code, col 4=power, col 5=quantity, col 6=type
- `total_value` = sum of column 11 × 1000
- Import creates or updates products and variants as needed

#### Product Usage & Expiry Extensions (Phase 2)

- `UsageDuration` enum: `ONE_DAY`, `ONE_MONTH`, `SIX_MONTHS`; stored on `product.usage_duration`
- `product.usage_duration_locked` (BOOLEAN) becomes TRUE after product appears in confirmed order
- `product_batch` table: `product_id`, `warehouse_expiration_date`, `quantity` for multi-batch expiry tracking
- Earliest non-expired batch drives product `expiryStatus` computation (OK, NEAR_AMBER, NEAR_RED, EXPIRED)
- Warning thresholds configurable via system settings
- Expired products blocked from basket addition in `BasketService.addItem()`
- XLSX import extended with `usage_duration` and `warehouse_expiration_date` columns

### History Tracking

- `OrderStatusEvent` entity records each order status change with timestamp and actor
- `ProductStockEvent` entity records each stock change with a `StockEventSource` enum:
  `INVENTORY_IMPORT`, `INVENTORY_EXPORT`, `ORDER_DEDUCTION`, `ORDER_CANCELLATION`, `VOUCHER_DEDUCTION`, `VOUCHER_REVERSAL`
- Customer order history is served from the existing order data via `GET /api/customers/{id}/orders`
- All three history views have corresponding frontend modals


### Loyalty Point System

- Customer entity extended with currentPoint (usable balance) and lifetimePoint (total ever earned, immutable) fields â€” both INT with DEFAULT 0
- Order entity extended with orderPointStatus enum (PENDING, EARNED, REVERSED) for idempotency control
- PointTransaction entity follows the established event/audit pattern:
  - UUID PK, loose FK references (customerId, orderId)
  - Fields: type (EARN/DEDUCT/ADJUST/REVERSE), pointChange (int), balanceAfter (int), description, status (SUCCESS/FAILED/REVERSED), createdAt, createdBy
- LoyaltyService manages all point operations with @Transactional and @Retryable on pessimistic lock contention
- Points earned on CONFIRMED (order.totalPrice points), reversed on RETURNED (lifetimePoint unchanged)
- Manual admin adjustments supported via dedicated endpoint with required reason/description
- Concurrency: CustomerRepository.findByIdForUpdate() uses @Lock(PESSIMISTIC_WRITE) with @Retryable(retryFor = CannotAcquireLockException.class, maxAttempts = 3, backoff = 50ms)
- State machine: PENDING -> EARNED (on CONFIRMED) -> REVERSED (on RETURNED)
- New Flyway migration V28 adds columns to customer and order tables, creates point_transaction table
- Frontend: points display on customer detail, paginated transaction history, admin adjustment form

#### Loyalty Redemption & Tiering Extensions (Phase 2)

**Point Redemption:**
- `PointTransactionType` enum extended with `REDEEM`, `REFUND`
- `OrderPointStatus` enum extended with `RESERVED`, `REDEEMED`
- Redemption lifecycle methods in `LoyaltyService`: `reservePoints()`, `finalizeRedemption()`, `refundRedemption()`
- Proportional refund for partial returns: refunded points = redeemed points x (returned item value / order item subtotal)
- Exchange rate and min/max caps read from system settings at redemption time

**Customer Tiering:**
- `CustomerTier` enum: `BRONZE`, `SILVER`, `GOLD`, `PLATINUM`
- `TierService` computes tier from `lifetimePoint` against settings-driven thresholds
- `customer.peak_tier` caches highest tier ever achieved; effective tier never decreases
- Tier multiplier applied on earn: `earned = order.totalPrice x tier_multiplier`, recorded in order

**Basket Checkout State:**
- `basket_checkout_state` table (keyed by `user_id`) stores per-session: `applied_order_voucher_id`, `points_redeemed`
- Cleared on convert, cancel, or logout; basket rows remain per line item

### Production Deployment

- CORS is configured in `SecurityConfig` to allow both `http://localhost:4200` (dev) and `https://admin.lensbox.vn` (production)
- Token expiration is handled in the Angular `HttpInterceptor`: expired tokens trigger an on-demand refresh or redirect to login, preventing API calls with stale tokens




### Settings Module (Phase 2 - B4)

`com.oms.settings` - New backend package for centralized system configuration:
- **`system_setting` table:** key, value, category, description, validation_rule
- **`SettingsService`:** In-memory cache (ConcurrentHashMap), invalidated on save; consumed by loyalty, voucher, product, and reminder services
- **`SettingsController`:** ADMIN-only (@PreAuthorize("hasRole('ADMIN')")); GET /api/v1/settings?category=X, PUT /api/v1/settings (bulk), GET /api/v1/settings/audit-log
- **`setting_audit_log` table:** who changed what setting and when
- All Phase 2 configurable parameters stored as settings, no hardcoded magic numbers
- Frontend: /settings route, SettingsConsoleComponent (ADMIN only, navbar link hidden for non-admin)

### Replacement Reminder Engine (Phase 2 - B3)

`com.oms.reminder` - New backend package:
- **`replacement_reminder` table:** customer_id, product_id, status, reminder_date, next_contact_date
- **Daily scheduled job (@Scheduled):** Generates reminders for contact lens orders based on usage_duration
- **Order completion hook:** On OrderService.updateStatus(CONFIRMED), supersede pending reminders for same customer+product
- **Unique constraint:** PENDING (customer_id, product_id) prevents duplicates
- **Status workflow:** PENDING to CONTACTED to CONVERTED / DISMISSED
- **ONE_DAY lenses excluded** from reminder generation
- Frontend: /reminders route, ReminderDashboardComponent, PATCH /api/v1/reminders/{id}/status

### Data Model Changes (Phase 2 Additive Only)

| Table | New Columns | Default |
|-------|-------------|---------|
| `voucher` | `applicability` (VARCHAR), `minimum_order_value` (INT) | 'ITEM', NULL |
| `order` | `item_subtotal`, `order_voucher_discount`, `order_voucher_application_id`, `points_redeemed`, `point_discount_amount`, `base_points_earned`, `tier_multiplier` | 0 / NULL |
| `customer` | `peak_tier` (VARCHAR) | 'BRONZE' |
| `product` | `usage_duration` (VARCHAR), `usage_duration_locked` (BOOLEAN) | NULL, FALSE |

### New Tables (Phase 2)

| Table | Purpose |
|-------|---------|
| `system_setting` | Centralized config key-value store |
| `setting_audit_log` | Who changed what setting and when |
| `basket_checkout_state` | Per-user checkout session intent (order voucher, points) |
| `product_batch` | Warehouse batch expiry per product |
| `replacement_reminder` | CSR outreach queue |

### Flyway Migrations (Phase 2)

| Migration | Content |
|-----------|---------|
| V29 | system_setting, setting_audit_log, seed defaults |
| V30 | Voucher columns, basket_checkout_state, order discount columns |
| V31 | Order redemption columns, customer.peak_tier, enum extensions |
| V32 | Product usage/expiry columns, product_batch |
| V33 | replacement_reminder |

## Architecture Validation

### Coherence Validation ✅

- Spring Boot 3.5 + Spring Security 6 + jjwt 0.12 + Hibernate 6 + Flyway 10 — all compatible with Java 21
- Angular 21 + Angular Material 21 + Angular Router — consistent versions
- JWT stateless auth aligns with stateless backend requirement (50+ concurrent users)
- Integer pricing enforced at entity level — no floating point leakage
- `@Table(name = "`order`")` escaping handles reserved keyword at JPA level

### Requirements Coverage ✅

- All 7 FR areas have corresponding backend packages and frontend features
- NFR security: BCrypt + JWT + parameterized SQL + HTTPS enforced
- NFR performance: HikariCP pooling, lazy-loaded Angular routes, indexed queries via Flyway
- NFR reliability: Docker + Actuator health checks + externalized config
- NFR maintainability: Feature-based package structure, 70% coverage target on service layer

### Implementation Readiness ✅

- Complete directory trees defined for both backend and frontend
- All naming conventions specified with examples
- API response formats standardized
- Error handling patterns defined end-to-end
- Enum serialization, date format, integer pricing all explicitly documented

### Architecture Completeness Checklist

- [x] Project context analyzed and constraints captured
- [x] Technology stack verified with current versions
- [x] Starter templates and initialization commands defined
- [x] Data architecture: JPA + Flyway + HikariCP
- [x] Security: JWT + BCrypt + Spring Security 6
- [x] API: REST `/api/v1/` + OpenAPI docs + CORS
- [x] Frontend: Signals + Material + Reactive Forms + Interceptor
- [x] Infrastructure: Docker + GitHub Actions + Actuator
- [x] Naming conventions: DB, API, Java, Angular
- [x] Response formats: success, paginated, error
- [x] Project structure: complete trees for both apps
- [x] Requirements mapped to structure

### Architecture Readiness Assessment

**Overall Status:** READY FOR IMPLEMENTATION

**Key Strengths:**
- Feature-based package structure enables parallel development
- Consistent naming prevents agent conflicts
- Standardized `ApiError` format ensures frontend/backend contract
- Flyway baseline migration preserves existing data

**First Implementation Priority:**
1. `cd backend/spring-boot && mvn spring-boot:run` (after Initializr scaffold)
2. `cd frontend/angular && ng serve` (after CLI scaffold)
3. Flyway `V1__baseline_schema.sql` from existing `orderdb`
4. JWT auth endpoints
5. Domain modules in order: customer → product → order → basket/cart

---

*Architecture document updated — May 2026 — OB Team*