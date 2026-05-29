# Release Notes & Command History — v1.0.0

---

## v1.0.0 — 2026-04-07

**Initial release of the OMS Web Application.**

Migration of the Order Management System from Java Swing desktop to a full-stack web application (Spring Boot + Angular).

### What's New

**Authentication**
- JWT-based login with BCrypt password hashing
- 24-hour token expiry with refresh support
- Rate limiting on login endpoint (brute-force protection)
- Role-based access control (USER / ADMIN)

**Customer Management**
- Full CRUD for customer records (PERSON / COMPANY types)
- Search by name, email, phone; filter by type
- Paginated list with order history drill-down

**Product & Inventory**
- Full CRUD for products with unique code enforcement
- Search by name/code; filter by stock status (in stock / out of stock)
- Stock adjustment endpoint (manual inventory correction)

**Order Management**
- Atomic order creation with multiple line items
- Automatic total price and quantity calculation
- Order status lifecycle: DRAFT → CONFIRMED → SHIPPED → COMPLETED
- Order line item update and removal (DRAFT orders only)
- Paginated order list with customer name and date range filters

**Basket & Order Creation Flow**
- Per-user basket staging (add, remove, clear)
- One-click basket-to-order conversion with customer selection

**Reporting & Export**
- Order summary report with revenue breakdown by customer
- Inventory report sorted by stock level
- Sales report sorted by quantity sold
- CSV export for all report types

**Infrastructure**
- Spring Boot 3.5 (Java 21) REST API
- Angular 21 SPA with Angular Material
- MySQL schema managed by Flyway (V1–V5 migrations)
- Docker + docker-compose for local development
- GitHub Actions CI/CD (backend Maven tests + frontend build)
- Spring Boot Actuator health endpoints

### Database Migrations

| Version | Description |
|---|---|
| V1 | Baseline schema (user, customer, product, order, basket, cart) |
| V2 | Add `active` column to `user` |
| V3 | Add `role` column to `user` |
| V4 | Add `user_id` column to `basket` |
| V5 | Add `quantity` column to `cart` |

### Known Limitations

- No WCAG 2.1 AA accessibility audit completed
- No production deployment pipeline (manual Docker deploy)
- No DB backup automation configured
- `Order` entity lacks optimistic locking (`@Version`) for high-concurrency scenarios
- Internationalization not implemented (English only)

### Tech Stack

| Layer | Technology | Version |
|---|---|---|
| Backend | Spring Boot | 3.5.x |
| Backend | Java | 21 LTS |
| Backend | Spring Security + JWT | 6.x / jjwt 0.12.6 |
| Backend | Spring Data JPA + Hibernate | 6.x |
| Backend | Flyway | 10.x |
| Backend | MySQL Connector | 8.x |
| Frontend | Angular | 21.x |
| Frontend | Angular Material | 21.x |
| Frontend | TypeScript | 5.x |
| Database | MySQL | 8.0 |
| Container | Docker + Nginx | latest |

---

## Command History

### Phase 1 — Analysis

#### `bmad-generate-project-context` (GPC)

**Input:** Existing Java Swing codebase in `swing/src/`
**Action:** Scanned all entity, DAO, business, and core classes using pattern-based quick scan
**Output:** `_bmad-output/project-context.md`
**Key findings captured:**
- Full domain model (User, Customer, Product, Basket, Order, Cart) with field types
- Architecture patterns (3-layer MVC, DAO, Singleton DB)
- Critical rules: `order` reserved SQL keyword, `int` pricing, plain-text passwords, hardcoded DB credentials
- Migration mapping: Swing layers → Spring Boot equivalents

---

#### `*initialize project structure`

**Input:** Project layout specification — backend: `backend/spring-boot/`, frontend: `frontend/angular/`, docs: `docs/`, modules: `modules/`, swing source: `swing/`
**Action:** Created directory structure with `.gitkeep` placeholders; updated `README.md` with new multi-module layout
**Output:** `backend/spring-boot/`, `frontend/angular/`, `modules/` directories created; `README.md` updated

---

#### `bmad-document-project` (DP)

**Input:** `swing/` folder, quick scan (option 1)
**Action:** Pattern-based analysis of `swing/src/` directory structure — no source file reading
**Output:** 6 documentation files in `docs/`:
- `index.md` — master navigation
- `project-overview.md` — purpose, tech stack, domain summary
- `architecture.md` — layer diagram, migration mapping
- `source-tree-analysis.md` — annotated directory tree
- `data-models.md` — entity fields, relationships, constraints
- `development-guide.md` — setup, run, known issues
- `project-scan-report.json` — workflow state

---

### Phase 2 — Planning

#### `bmad-create-prd` (CP)

**Input:** `docs/project-overview.md`, `docs/architecture.md`, `docs/data-models.md`, `_bmad-output/project-context.md`
**Action:** Collaborative PRD creation workflow — all sections completed
**Output:** `_bmad-output/planning-artifacts/prd.md`
**Contents:**
- Vision & Goals (6 strategic goals for Swing → Spring Boot + Angular migration)
- 3 User Personas (System Admin, Customer Service Rep, Business Manager)
- 20 Functional Requirements across 7 feature areas
- 15 Non-Functional Requirements (performance, security, reliability, usability, maintainability)
- Success metrics, constraints, assumptions, out-of-scope items, risks

---

#### `bmad-create-ux-design` (CU)

**Input:** PRD
**Action:** Initiated but not completed in this session (no UX document produced)
**Output:** None — skipped in favor of proceeding to architecture

---

### Phase 3 — Solutioning

#### `bmad-create-architecture` (CA)

**Input:** `prd.md`, `project-context.md`, `docs/architecture.md`, `docs/data-models.md`, `docs/project-overview.md`
**Action:** 8-step collaborative architecture workflow — all steps completed
**Output:** `_bmad-output/planning-artifacts/architecture.md`
**Key decisions:**
- Spring Boot 3.5 (Java 21 LTS) + Angular 21 + MySQL (existing `orderdb`)
- Spring Data JPA + Flyway 10 + HikariCP
- JWT (jjwt 0.12.x) + BCrypt + Spring Security 6
- REST `/api/v1/` + SpringDoc OpenAPI 3 + CORS
- Angular Signals + Material 21 + Reactive Forms + HttpInterceptor
- Docker + GitHub Actions CI/CD + Spring Boot Actuator
- Naming conventions, API response formats, error handling patterns
- Complete directory trees for both backend and frontend

---

#### `bmad-create-epics-and-stories` (CE)

**Input:** `prd.md`, `architecture.md`, `project-context.md`
**Action:** 4-step workflow — requirements extraction, epic design, story creation, validation
**Output:** `_bmad-output/planning-artifacts/epics.md`
**Contents:**
- 20 FRs and 15 NFRs extracted
- 7 epics organized by user value
- 24 stories with Given/When/Then acceptance criteria
- FR coverage map (100% coverage)

| Epic | Stories | Focus |
|---|---|---|
| Epic 1 | 7 | Project Foundation & Infrastructure |
| Epic 2 | 4 | Authentication & User Management |
| Epic 3 | 4 | Customer Management |
| Epic 4 | 4 | Product & Inventory Management |
| Epic 5 | 5 | Order Management |
| Epic 6 | 3 | Basket & Order Creation Flow |
| Epic 7 | 3 | Reporting & Export |

---

#### `bmad-check-implementation-readiness` (IR)

**Input:** `prd.md`, `architecture.md`, `epics.md`
**Action:** 6-step automated validation — document discovery, PRD analysis, FR coverage, UX alignment, epic quality review, final assessment
**Output:** `_bmad-output/planning-artifacts/implementation-readiness-report-2026-04-07.md`
**Result:** READY FOR IMPLEMENTATION
- 20/20 FRs covered (100%)
- 0 critical issues
- 5 minor items noted (WCAG audit story missing, basket session scope unclear, JPA optimistic locking not explicit, no production deployment story, no DB backup story)

---

### Phase 4 — Implementation

#### `bmad-sprint-planning` (SP)

**Input:** `epics.md`
**Action:** Parsed all 7 epics and 24 stories, generated sprint tracking file
**Output:** `_bmad-output/implementation-artifacts/sprint-status.yaml`
**Contents:** All 24 stories + 7 epics + 7 retrospectives in `backlog` status, ready for sequential execution

---

#### `bmad-create-story` (CS) — Epic 1, all stories

**Input:** `epics.md`, `architecture.md`, `project-context.md`, `sprint-status.yaml`
**Action:** Created 7 story files for Epic 1 with full dev context, task breakdowns, architecture guardrails, and references
**Output:** 7 story files in `_bmad-output/implementation-artifacts/`

Sprint status: all 7 stories → `ready-for-dev`, Epic 1 → `in-progress`

---

#### `bmad-dev-story` (DS) — Stories 1.1–1.7

- Story 1.1: Spring Boot 3.5 project scaffolded in `backend/spring-boot/`
- Story 1.2: Angular 21 project scaffolded in `frontend/angular/`
- Story 1.3: Flyway baseline schema migration (V1–V5)
- Story 1.4: Common API DTOs and global exception handler
- Story 1.5: JWT auth filter, Spring Security config
- Story 1.6: Dockerfiles, docker-compose, GitHub Actions CI/CD
- Story 1.7: Angular core infrastructure (interceptor, guard, shared components)

Sprint status: Epic 1 → `done`

---

#### `bmad-create-story` (CS) + `bmad-dev-story` (DS) — Epics 2–7

- Epic 2: Auth API + Login UI + Token Refresh + User Management
- Epic 3: Customer CRUD + Search + List/Detail UI + Create/Edit UI
- Epic 4: Product CRUD + Search + List UI + Stock Adjustment
- Epic 5: Order Creation + List/Search + Line Items + Status Management + Detail UI
- Epic 6: Basket API + Basket-to-Order Conversion + Basket UI
- Epic 7: Order Report + Inventory/Sales Report + Reports UI

Sprint status: All 24 stories → `done`

---

## Final Sprint Status (v1.0.0)

| Epic | Stories | Status |
|---|---|---|
| Epic 1 — Foundation | 7 | ✅ Done |
| Epic 2 — Auth | 4 | ✅ Done |
| Epic 3 — Customers | 4 | ✅ Done |
| Epic 4 — Products | 4 | ✅ Done |
| Epic 5 — Orders | 5 | ✅ Done |
| Epic 6 — Basket | 3 | ✅ Done |
| Epic 7 — Reports | 3 | ✅ Done |

**Total stories implemented:** 24/24
