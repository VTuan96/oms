---
project_name: '01_OMS-Desktop_20260406'
user_name: 'OB Team'
date: '2026-04-07'
sections_completed: ['technology_stack', 'language_rules', 'architecture_rules', 'domain_model', 'database_rules', 'security_rules', 'anti_patterns']
status: 'complete'
optimized_for_llm: true
---

# Project Context for AI Agents

_Critical rules and patterns AI agents must follow when implementing code in this project. Focused on unobvious details that agents might otherwise miss._

---

## Technology Stack & Versions

**Existing (Swing Desktop — source of truth in `swing/`):**
- Java (Swing) — desktop UI
- MySQL — relational DB (`orderdb`)
- JDBC — raw SQL, no ORM
- FlatLaf — Swing UI theme

**Target Stack (migration in progress):**
- Backend: Spring Boot (Java) → `backend/spring-boot/`
- Frontend: Angular (TypeScript) → `frontend/angular/`
- Shared modules → `modules/`
- Database: MySQL (same schema, same DB)

---

## Domain Model (source of truth from `swing/src/entity/`)

| Entity | Key Fields | Notes |
|---|---|---|
| `User` | id, name, mail, password | Auth only; no roles yet |
| `Customer` | id, name, phone, mail, address, type (PERSON/COMPANY) | type is an enum |
| `Product` | id, name, code, price (int), stock (int) | price in whole units (not decimal) |
| `Order` | id, customerId, totalPrice (int), totalQuantity (int), date (LocalDate), note | aggregates cart items |
| `Basket` | id, productId | temporary pre-order staging |
| `Cart` | id, customerId, productId, orderId, price (int), date, note | order line items |

**Critical:** `price`, `totalPrice`, `stock`, `quantity` are all `int` — do NOT use `BigDecimal` or `double` unless explicitly changed.

---

## Architecture Rules

- 3-layer architecture: `entity` → `dao` → `business (controller)` → `view/api`
- DAOs handle all SQL; business controllers handle validation and orchestration
- Business controllers NEVER call other business controllers directly — go through DAOs
- Each DAO has a `match(ResultSet rs)` mapper method — replicate this pattern in Spring Boot with `RowMapper` or JPA entity mapping
- Dynamic filter queries use `ArrayList<String> whereList` + `ArrayList<Object> parameters` pattern — replicate with Spring `JdbcTemplate` or JPA `Specification`
- Singleton DB connection in Swing (`Database.getInstance()`) — in Spring Boot use `@Repository` beans with injected `DataSource`, NOT a singleton

---

## Database Rules

- DB: MySQL, schema name `orderdb`
- Table names are singular lowercase: `user`, `product`, `customer`, `order`, `basket`, `cart`
- `order` is a reserved SQL keyword — always quote it or use `\`order\`` in raw queries
- Dates stored/retrieved as `LocalDate` — use `DATE` column type in MySQL
- Prices and quantities are integers — no decimal columns for these fields
- Credentials must NEVER be hardcoded — use `application.properties` / environment variables in Spring Boot
- Existing DB URL: `jdbc:mysql://18.139.207.177:3306/orderdb?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`

---

## Security Rules

- **Passwords are currently plain text in the DB** — Spring Boot backend MUST hash passwords (use BCrypt via Spring Security)
- Do NOT replicate the plain-text password pattern from the Swing `UserDao`
- All SQL in the Swing layer uses `PreparedStatement` — maintain parameterized queries in Spring Boot (no string concatenation in SQL)
- DB credentials must move to `application.properties` or environment variables — never commit credentials to source

---

## Language-Specific Rules (Java / Spring Boot)

- Use `@RestController` + `@RequestMapping` for API endpoints
- Use `@Service` for business logic (maps to existing `business/` controllers)
- Use `@Repository` for data access (maps to existing `dao/` classes)
- Use `ResponseEntity<T>` for all REST responses
- `LocalDate` serialization: configure Jackson to use `JavaTimeModule` — do NOT rely on default date serialization
- Customer `TYPE` enum: serialize as string (`PERSON`, `COMPANY`), not ordinal

---

## Language-Specific Rules (Angular / TypeScript)

- Use Angular standalone components (Angular 17+) unless project config specifies NgModules
- Use `HttpClient` with typed responses matching Spring Boot DTOs
- Customer type field maps to TypeScript union: `'PERSON' | 'COMPANY'`
- Date fields from API will be ISO strings (`YYYY-MM-DD`) — parse with `new Date()` or a date library
- Use reactive forms (`FormGroup`, `FormControl`) for all data entry forms — mirrors the validation pattern in the Swing `Helper` class

---

## Naming Conventions

- Java packages: lowercase singular (`entity`, `dao`, `business`, `core`)
- Java classes: PascalCase (`ProductController`, `OrderDao`)
- Java methods: camelCase (`findAll`, `findByLogin`, `queryPrepared`)
- REST endpoints: kebab-case plural nouns (`/api/products`, `/api/customers`, `/api/orders`)
- Angular components: kebab-case files (`product-list.component.ts`), PascalCase class (`ProductListComponent`)
- Angular services: kebab-case files (`product.service.ts`), PascalCase class (`ProductService`)

---

## Critical Don't-Miss Rules

- `order` is a reserved SQL keyword — always escape it in raw queries
- `Basket` is a temporary staging entity (pre-order) — it is NOT the same as `Cart` (which is a finalized order line item)
- `Product.price` and `Order.totalPrice` are `int` — do not introduce floating point
- The existing DB has no foreign key enforcement visible in the Swing code — do not assume cascade deletes work
- `Customer.type` is a Java enum (`PERSON`/`COMPANY`) — map correctly to MySQL `ENUM` or `VARCHAR` column
- `Order` contains `totalPrice` and `totalQuantity` as denormalized aggregates — these must be computed and stored on order creation, not derived at query time
- `Cart` links `customerId`, `productId`, AND `orderId` — it is a line item within an order, not a shopping cart session

---

## Usage Guidelines

**For AI Agents:**
- Read this file before implementing any code in this project
- The `swing/` source is the authoritative reference for domain logic and DB schema
- When in doubt about field types or naming, check the corresponding entity in `swing/src/entity/`
- Do not introduce new patterns without checking existing conventions here

**For Humans:**
- Update this file when the Spring Boot or Angular stack is initialized with actual versions
- Add `pom.xml` / `package.json` version details once scaffolded
- Review security rules before any deployment

Last Updated: 2026-04-07
