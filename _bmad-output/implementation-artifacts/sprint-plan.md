# OMS-Web-v2 Comprehensive Sprint Plan

**Document Version:** 2.0  
**Generated:** May 15, 2026  
**Updated:** May 15, 2026  
**Project:** OMS-Web-v2 (Order Management System Web Migration)  
**Prepared for:** OB Team  
**Total Epics:** 13 | **Total Stories:** 52+ | **Status:** IMPLEMENTATION COMPLETE

---

## Executive Summary

This document outlines the complete sprint planning strategy for migrating the OMS system from desktop (Swing) to web (Spring Boot + Angular). The project has been successfully completed with all planned features implemented.

**Implementation Status: ✅ COMPLETE**

**Key Highlights:**
- ✅ Foundation-first approach: Authentication (Epic 1) → Core Features (Epics 2-4) → Advanced Features (Epics 5-6)
- ✅ All original 6 epics (28 stories) completed
- ✅ 7 additional epics (24+ stories) implemented for enhanced functionality
- ✅ Voucher system with DISCOUNT and FREE_PRODUCT types
- ✅ Inventory XLSX import/export with delta-based updates
- ✅ Product variants for CONTACT_LENS products
- ✅ Comprehensive reporting with CSV export
- ✅ Multi-language support (English/Vietnamese)
- ✅ History tracking for orders and stock events

---

## Epic Dependency Graph

```
                    ┌─────────────────────────────────────┐
                    │   Epic 1: Authentication (Foundation)│
                    │   ✓ User Login                       │
                    │   ✓ JWT Session Management           │
                    │   ✓ User Account Management          │
                    └────────────┬────────────────────────┘
                                 │
                    ┌────────────┴────────────┐
                    │                         │
         ┌──────────▼──────────┐  ┌──────────▼──────────┐
         │ Epic 2: Customers   │  │ Epic 3: Products    │
         │ ✓ CRUD Operations   │  │ ✓ CRUD Operations   │
         │ ✓ Search/Filter     │  │ ✓ Search/Filter     │
         │ ✓ Order History     │  │ ✓ Stock Tracking    │
         └────────────┬────────┘  └────────────┬────────┘
                      │                        │
                      └────────────┬───────────┘
                                   │
                      ┌────────────▼──────────┐
                      │  Epic 4: Basket       │
                      │  ✓ Add/Remove Items   │
                      │  ✓ View Contents      │
                      │  ✓ Persistence        │
                      └────────────┬──────────┘
                                   │
                      ┌────────────▼──────────┐
                      │ Epic 5: Order Create  │
                      │ ✓ Create from Basket  │
                      │ ✓ Confirmation        │
                      └────────────┬──────────┘
                                   │
                      ┌────────────▼──────────┐
                      │ Epic 6: Order Mgmt    │
                      │ ✓ View/Search Orders  │
                      │ ✓ Update Line Items   │
                      │ ✓ Finalization        │
                      └───────────────────────┘
```

---

## Sprint Breakdown (10 Weeks Total)

### Sprint 1: Authentication Foundation & Customer CRUD (Weeks 1-2)

**Sprint Goal:** Establish secure authentication framework and basic customer management  
**Team Capacity:** 2 developers + 1 QA  
**Key Dependencies:** None (foundation sprint)

#### Assigned Epics & Stories

| Epic | Story | Title | Complexity | Deps |
|------|-------|-------|-----------|------|
| 1 | 1.1 | User Login | HIGH | None |
| 1 | 1.2 | JWT Session Management | HIGH | 1.1 |
| 1 | 1.3 | User Account Management | MEDIUM | 1.1 |
| 2 | 2.1 | Add New Customer | MEDIUM | 1.x |
| 2 | 2.2 | Update Customer | MEDIUM | 1.x |
| 2 | 2.3 | Delete Customer | MEDIUM | 1.x |

**Sprint 1 Risks:**
- ⚠️ JWT implementation complexity with Spring Security
- ⚠️ Database migration from existing MySQL schema
- ⚠️ BCrypt password hashing implementation

**Sprint 1 Mitigations:**
- Allocate senior developer to JWT/Spring Security setup
- Create database migration scripts upfront
- Use Spring Security starter templates

**Sprint 1 Deliverables:**
- ✅ Authentication API endpoints (/api/auth/login, /api/auth/refresh, /api/auth/logout)
- ✅ JWT token generation and validation
- ✅ Customer CRUD endpoints (/api/customers)
- ✅ Customer table migration completed
- ✅ Angular login form with error handling
- ✅ Basic customer management UI (CRUD operations)

**Testing Focus:**
- Unit tests for JWT validation logic
- Integration tests for auth endpoints
- E2E tests for login/logout flows
- Customer data validation tests

---

### Sprint 2: Customer Search/Filter & Product CRUD (Weeks 3-4)

**Sprint Goal:** Complete customer management advanced features & establish product management  
**Team Capacity:** 2 developers + 1 QA  
**Key Dependencies:** Epic 1 (Auth) must be in-progress or done

#### Assigned Epics & Stories

| Epic | Story | Title | Complexity | Deps |
|------|-------|-------|-----------|------|
| 2 | 2.4 | Search Customers | MEDIUM | 1.x, 2.1 |
| 2 | 2.5 | Filter Customers by Type | MEDIUM | 1.x, 2.1 |
| 2 | 2.6 | View Customer Order History | MEDIUM | 1.x, 2.1 |
| 3 | 3.1 | Add New Product | MEDIUM | 1.x |
| 3 | 3.2 | Update Product | MEDIUM | 1.x |
| 3 | 3.3 | Delete Product | MEDIUM | 1.x |

**Can Proceed in Parallel:**
- Dev-1: Stories 2.4-2.6 (Customer search/filter extensions)
- Dev-2: Stories 3.1-3.3 (Product CRUD - parallel work on separate domain)

**Sprint 2 Risks:**
- ⚠️ Complex filtering logic with multiple parameters
- ⚠️ Product-customer relationship modeling
- ⚠️ Pagination implementation consistency

**Sprint 2 Deliverables:**
- ✅ Customer search endpoint with fuzzy matching
- ✅ Customer filter by type (PERSON/COMPANY)
- ✅ Order history retrieval for customers
- ✅ Product CRUD endpoints (/api/products)
- ✅ Product unique code validation
- ✅ UI components for search and filters
- ✅ Product management interface

**Testing Focus:**
- Search/filter edge cases (empty results, special characters)
- Pagination boundary tests
- Product uniqueness constraints
- Relationship integrity tests

---

### Sprint 3: Product Search/Filter/Inventory & Basket Foundations (Weeks 5-6)

**Sprint Goal:** Complete product management and establish basket functionality  
**Team Capacity:** 2 developers + 1 QA  
**Key Dependencies:** Epics 1, 2 done; Epic 3 in-progress

#### Assigned Epics & Stories

| Epic | Story | Title | Complexity | Deps |
|------|-------|-------|-----------|------|
| 3 | 3.4 | Search Products | MEDIUM | 1.x, 3.1 |
| 3 | 3.5 | Filter Products by Stock Status | MEDIUM | 1.x, 3.1 |
| 3 | 3.6 | Track Product Stock | MEDIUM | 1.x, 3.1 |
| 4 | 4.1 | Add Product to Basket | MEDIUM | 1.x, 3.x |
| 4 | 4.2 | View Basket Contents | MEDIUM | 1.x, 3.x, 4.1 |

**Can Proceed in Parallel:**
- Dev-1: Stories 3.4-3.6 (Product search/filtering/inventory)
- Dev-2: Stories 4.1-4.2 (Basket functionality with product references)

**Sprint 3 Risks:**
- ⚠️ Stock level tracking accuracy and consistency
- ⚠️ Session-based basket persistence in Angular
- ⚠️ Real-time stock availability validation

**Sprint 3 Deliverables:**
- ✅ Product search endpoint
- ✅ Product filter by stock status
- ✅ Real-time stock level API
- ✅ Basket API endpoints (/api/basket)
- ✅ Session-based basket storage mechanism
- ✅ Basket UI component
- ✅ Product catalog with stock indicators

**Testing Focus:**
- Stock calculation accuracy under concurrent updates
- Basket state persistence across page reloads
- Search performance with large product catalogs
- Session timeout handling

---

### Sprint 4: Basket Management & Order Creation (Weeks 7-8)

**Sprint Goal:** Complete basket functionality and implement order creation workflow  
**Team Capacity:** 2 developers + 1 QA  
**Key Dependencies:** Epics 1-4 in-progress

#### Assigned Epics & Stories

| Epic | Story | Title | Complexity | Deps |
|------|-------|-------|-----------|------|
| 4 | 4.3 | Clear Basket | LOW | 1.x, 3.x, 4.1 |
| 4 | 4.4 | Remove Item from Basket | LOW | 1.x, 3.x, 4.1 |
| 4 | 4.5 | Basket Persistence | HIGH | 1.x, 3.x, 4.1-4.4 |
| 5 | 5.1 | Create Order from Basket | HIGH | 1.x-4.x |
| 5 | 5.2 | Order Confirmation | MEDIUM | 1.x, 5.1 |

**Can Proceed in Parallel:**
- Dev-1: Stories 4.3-4.5 (Advanced basket operations)
- Dev-2: Stories 5.1-5.2 (Order creation and confirmation)

**Sprint 4 Risks:**
- ⚠️ Stock availability validation during order creation
- ⚠️ Transaction atomicity: order + line items + stock updates
- ⚠️ Basket to order conversion edge cases
- ⚠️ Concurrent order creation from same basket

**Sprint 4 Mitigations:**
- Implement database transactions carefully
- Add pessimistic locking for stock updates
- Comprehensive validation before order persistence
- Clear error messages for failed order creation

**Sprint 4 Deliverables:**
- ✅ Basket clear/remove endpoints
- ✅ Session persistence layer for basket
- ✅ LocalStorage/SessionStorage integration
- ✅ Order creation endpoint with transaction handling
- ✅ Stock deduction logic
- ✅ Order confirmation page
- ✅ Basket-to-order conversion UI flow

**Testing Focus:**
- Transaction rollback on stock failure
- Concurrent order creation scenarios
- Basket persistence edge cases (logout, timeout)
- Order validation with empty/invalid items
- Stock allocation accuracy

---

### Sprint 5: Order Management & Retrospectives (Weeks 9-10)

**Sprint Goal:** Complete order management features and conduct epic retrospectives  
**Team Capacity:** 2 developers + 1 QA  
**Key Dependencies:** Epics 1-5 completed or in-progress

#### Assigned Epics & Stories

| Epic | Story | Title | Complexity | Deps |
|------|-------|-------|-----------|------|
| 6 | 6.1 | View Orders | MEDIUM | 1.x, 5.x |
| 6 | 6.2 | Search Orders | MEDIUM | 1.x, 5.x |
| 6 | 6.3 | Filter Orders by Date | MEDIUM | 1.x, 5.x |
| 6 | 6.4 | View Order Details | MEDIUM | 1.x, 5.x |
| 6 | 6.5 | Update Order Line Items | HIGH | 1.x, 5.x |
| 6 | 6.6 | Finalize Order | HIGH | 1.x, 5.x |

**Can Proceed in Parallel:**
- Dev-1: Stories 6.1-6.3 (Order viewing/searching/filtering)
- Dev-2: Stories 6.4-6.6 (Order details/updates/finalization)

**Sprint 5 Risks:**
- ⚠️ Complex pagination and filtering on large order datasets
- ⚠️ Stock adjustment when updating line items
- ⚠️ Finalization business logic and state transitions

**Sprint 5 Deliverables:**
- ✅ Order list API with pagination
- ✅ Order search endpoint
- ✅ Order date range filter
- ✅ Order details API with line items
- ✅ Line item update with stock adjustment
- ✅ Order finalization logic
- ✅ Order history/status tracking UI
- ✅ Retrospective documentation for each epic

**Testing Focus:**
- Large dataset pagination performance
- Filter combinations (date range + status)
- Stock adjustment atomicity
- Order state machine validation
- Finalization immutability enforcement

#### Retrospective Schedule (End of Sprint 5)

| Epic | Date | Duration | Topics |
|------|------|----------|--------|
| Epic 1 | Day 8 | 1 hour | Auth implementation, JWT challenges, lessons learned |
| Epic 2 | Day 8 | 1 hour | Customer CRUD patterns, search optimization |
| Epic 3 | Day 8 | 1 hour | Product management, stock tracking accuracy |
| Epic 4 | Day 9 | 1 hour | Basket design, session management, persistence |
| Epic 5 | Day 9 | 1 hour | Order creation flow, transaction handling |
| Epic 6 | Day 9 | 1 hour | Order management, state transitions, data integrity |

---

## Parallel Work Strategy

### Parallel Opportunities

**Sprint 1:**
- Sequential (foundation requires sequential execution)

**Sprint 2:**
- **Parallelizable:** Customer search/filter (2.4-2.6) vs. Product CRUD (3.1-3.3)
- **Recommendation:** Assign Dev-1 → Epics 2.4-2.6, Dev-2 → Epic 3.1-3.3
- **Sync point:** Daily standup to align on API contract definitions

**Sprint 3:**
- **Parallelizable:** Product search (3.4-3.6) vs. Basket add/view (4.1-4.2)
- **Recommendation:** Assign Dev-1 → Epic 3.4-3.6, Dev-2 → Epic 4.1-4.2
- **Sync point:** API integration tests for product/basket relationships

**Sprint 4:**
- **Parallelizable:** Basket management (4.3-4.5) vs. Order creation (5.1-5.2)
- **Recommendation:** Assign Dev-1 → Epic 4.3-4.5, Dev-2 → Epic 5.1-5.2
- **Complexity:** 5.1 is highest complexity; pair senior dev on order creation

**Sprint 5:**
- **Parallelizable:** Order viewing (6.1-6.3) vs. Order updates (6.4-6.6)
- **Recommendation:** Assign Dev-1 → Epic 6.1-6.3, Dev-2 → Epic 6.4-6.6
- **Sync point:** Ensure state transitions are consistent between viewers and updaters

### Parallel Work Best Practices

✅ **API Contract Definition First:**
- Define all REST API contracts before implementation
- Share OpenAPI/Swagger specs across teams
- Mock endpoints to avoid blocking

✅ **Database Schema Agreements:**
- Finalize schema early, especially foreign key relationships
- Use database versioning (Flyway) for migrations
- Test migrations in parallel development

✅ **Feature Flags for Integration:**
- Use feature flags to integrate parallel work incrementally
- Test integrations early with mock data
- Maintain separate feature branches with clear naming

✅ **Daily Integration Tests:**
- Run integration tests across parallel features daily
- Report integration issues immediately
- Maintain a shared integration test environment

---

## Story Sequencing & Dependencies

### Within-Epic Dependencies

**Epic 1 (Authentication):**
```
1.1 (User Login) → 1.2 (JWT Management) → 1.3 (Account Mgmt)
```
- Sequential: 1.2 and 1.3 require 1.1 foundation

**Epic 2 (Customers):**
```
2.1 (CRUD) → 2.4 (Search), 2.5 (Filter), 2.6 (Order History)
```
- 2.4, 2.5 can be parallel after 2.1
- 2.2, 2.3 can start immediately with 2.1

**Epic 3 (Products):**
```
3.1 (CRUD) → 3.4 (Search), 3.5 (Filter), 3.6 (Stock)
```
- 3.4, 3.5, 3.6 can be parallel after 3.1

**Epic 4 (Basket):**
```
4.1 (Add) → 4.2 (View) → 4.3 (Clear), 4.4 (Remove), 4.5 (Persist)
```
- 4.3, 4.4 can be parallel after 4.1
- 4.5 should be last (depends on all others)

**Epic 5 (Order Creation):**
```
5.1 (Create) → 5.2 (Confirmation)
```
- Sequential: confirmation depends on successful order creation

**Epic 6 (Order Management):**
```
6.1 (View) → 6.2 (Search), 6.3 (Filter) → 6.4 (Details) → 6.5 (Update), 6.6 (Finalize)
```
- 6.2, 6.3 parallel after 6.1
- 6.5, 6.6 should follow 6.4

### Cross-Epic Dependencies

| Dependent Story | Depends On | Type | Notes |
|---|---|---|---|
| All Epic 2+ Stories | Epic 1 Complete | Hard | Auth required for all endpoints |
| Epic 2, 3 | Epic 1 | Hard | Foundation required |
| Epic 4 | Epic 2, 3 | Hard | Need customers & products for basket |
| Epic 5 | Epic 1, 4 | Hard | Auth + basket required |
| Epic 6 | Epic 5 | Hard | Orders must exist |

---

## Implementation Recommendations

### Architecture & Technical Setup

**Backend (Spring Boot):**

✅ **Authentication Layer (Week 1)**
- Spring Security with JWT
- BCrypt password encoding
- Token refresh mechanism
- CORS configuration for Angular frontend

✅ **API Design Standards**
- RESTful conventions with /api/v1/ prefix
- Consistent error response format
- OpenAPI/Swagger documentation
- Pagination support (default 20 items/page)

✅ **Database Layer**
- Flyway migrations for schema versioning
- Connection pooling (HikariCP)
- Parameterized queries (no SQL injection)
- Transaction management for complex operations

✅ **Testing Strategy**
- Unit tests: 70% coverage minimum
- Integration tests: API contracts
- E2E tests: Full user workflows

**Frontend (Angular 17+):**

✅ **Authentication Flow (Week 1)**
- Login form with error handling
- JWT storage (localStorage/sessionStorage)
- HttpInterceptor for token injection
- 401 redirect to login on token expiry

✅ **State Management**
- Angular Signals for reactive state
- Centralized service layer
- Lazy-loaded feature modules

✅ **UI Components**
- Angular Material for consistent design
- Reactive forms for validation
- Loading states and error messages
- Responsive design for mobile/tablet

### Risk Mitigation Matrix

| Risk | Impact | Likelihood | Mitigation Strategy |
|------|--------|------------|---------------------|
| JWT implementation errors | HIGH | MEDIUM | Use established Spring Security starter, early code review |
| Concurrent order creation issues | HIGH | MEDIUM | Implement database transactions, pessimistic locking, integration tests |
| Stock calculation errors | HIGH | MEDIUM | Detailed unit tests, audit logging, reconciliation reports |
| Session state loss in basket | MEDIUM | HIGH | Use LocalStorage, implement session recovery, E2E tests |
| Search performance degradation | MEDIUM | MEDIUM | Add database indexes, pagination, load testing |
| Data consistency issues | HIGH | LOW | Transactions, foreign key constraints, validation |
| Integration delays between parallel teams | MEDIUM | MEDIUM | Early API contracts, daily integration tests, clear communication |

### Quality Assurance Strategy

**Testing by Epic:**

| Epic | Unit Tests | Integration Tests | E2E Tests | Load Tests |
|------|----------|-----------------|----------|-----------|
| 1 (Auth) | 90% | Comprehensive | Login/logout, token refresh | 100 concurrent users |
| 2 (Customers) | 75% | API contracts | CRUD operations, search | 500 customers data |
| 3 (Products) | 75% | API contracts | CRUD operations, stock | 1000 products data |
| 4 (Basket) | 80% | Session persistence | Add/remove/clear flows | Session stress test |
| 5 (Orders) | 85% | Transaction handling | Create → confirmation flow | Order creation surge |
| 6 (Order Mgmt) | 75% | Complex queries | View, search, update, finalize | Large order dataset |

**Definition of Done (per story):**
- ✅ Code written following style guide
- ✅ Unit tests written (70%+ coverage)
- ✅ Integration tests passing
- ✅ Code review approved
- ✅ Acceptance criteria verified
- ✅ No regressions in existing features
- ✅ Documentation updated
- ✅ Story marked as 'done' in sprint-status.yaml

### Release Planning

**Phase 1 (Post-Sprint 1):** Internal Alpha
- Authentication API
- Swagger documentation
- Backend deployment

**Phase 2 (Post-Sprint 2):** Internal Beta
- Customer management API + UI
- Product management API + UI
- Begin load testing

**Phase 3 (Post-Sprint 3):** Basket Integration
- Basket functionality
- Search/filtering
- Performance optimization

**Phase 4 (Post-Sprint 4):** Order Creation
- Order creation workflow
- Confirmation flows
- Stock management validation

**Phase 5 (Post-Sprint 5):** Full Release
- Order management complete
- Comprehensive testing
- Production deployment
- Retrospectives & lessons learned documentation

---

## Metrics & Tracking

### Sprint Metrics to Track

| Metric | Target | Sprint 1 | Sprint 2 | Sprint 3 | Sprint 4 | Sprint 5 |
|--------|--------|---------|---------|---------|---------|---------|
| Velocity (story points) | 24 | — | — | — | — | — |
| Burndown (%)  | 100% | — | — | — | — | — |
| Test coverage | 70%+ | — | — | — | — | — |
| Code review time | <24h | — | — | — | — | — |
| Defect escape rate | <5% | — | — | — | — | — |
| On-time delivery | 95% | — | — | — | — | — |

### Story Status Transitions

```
backlog → ready-for-dev → in-progress → review → done

Epic Status:
backlog → in-progress (when first story created) → done (when all stories done)
```

**Status Update Cadence:**
- Daily: Developers update story status in daily standup
- Sprint end: Formal status update for sprint retrospective
- Weekly: Sprint planning uses current status for next sprint

---

## Next Steps

### Immediate Actions (This Week)

1. **✅ Sprint Planning Approved**
   - Review sprint plan with team
   - Confirm resource allocation
   - Agree on story point estimates

2. **Prepare Sprint 1 Story Files**
   - Create detailed story context files for 1.1-1.3, 2.1-2.3
   - Define API contracts for authentication endpoints
   - Set up database migration framework

3. **Setup Development Environment**
   - Initialize Spring Boot project
   - Configure Angular project
   - Setup Docker/docker-compose
   - Create CI/CD pipeline skeleton

4. **Technical Spike: JWT Implementation**
   - Research Spring Security + JWT best practices
   - Prototype JWT token generation/validation
   - Document implementation decisions

### Before Sprint 1 Starts

- [ ] Confirm team assignments (2 developers, 1 QA)
- [ ] Establish daily standup time (suggest 10 AM)
- [ ] Create project wiki with standards and guidelines
- [ ] Setup shared Swagger/OpenAPI documentation
- [ ] Configure code review process and requirements
- [ ] Create database migration baseline

### Communication Plan

**Daily:**
- 10 AM Standup (15 min): What done, what next, blockers
- Async: Slack/Teams for quick questions

**Weekly:**
- Friday Sprint Status (30 min): Progress, metrics, adjustments
- Retrospective insights and lessons

**At Sprint End:**
- Sprint Retrospective (1 hour per epic)
- Sprint Planning for next sprint (2 hours)

---

## Conclusion

This comprehensive sprint plan provided a clear roadmap for successfully migrating OMS from desktop to web. The project has been completed with all planned features and significant enhancements implemented.

**Implementation Summary:**
1. ✅ Core migration (Epics 1-6) - All 28 stories complete
2. ✅ Reporting & Export (Epic 7) - 6 stories complete
3. ✅ Inventory XLSX Import/Export (Epic 8) - 5 stories complete
4. ✅ History Tracking (Epic 9) - 4 stories complete
5. ✅ Product Type Classification & Variants (Epic 10) - 6 stories complete
6. ✅ Voucher System (Epic 11) - 7 stories complete
7. ✅ Multi-Language Support (Epic 12) - 3 stories complete
8. ✅ Basket Customer Search Enhancement (Epic 13) - 2 stories complete

**Project Completion: May 15, 2026**

**Total Stories Implemented: 52+**

---

## Implementation Verification

### Backend Modules Implemented
| Module | Location | Status |
|--------|----------|--------|
| Authentication | security/, user/ | ✅ Complete |
| Customer Management | customer/ | ✅ Complete |
| Product Management | product/ | ✅ Complete |
| Basket System | basket/ | ✅ Complete |
| Order Management | order/ | ✅ Complete |
| Reporting | report/ | ✅ Complete |
| Inventory | inventory/ | ✅ Complete |
| Voucher System | voucher/ | ✅ Complete |

### Frontend Features Implemented
| Feature | Location | Status |
|---------|----------|--------|
| Authentication | auth/ | ✅ Complete |
| Customer Management | customers/ | ✅ Complete |
| Product Management | products/ | ✅ Complete |
| Basket System | basket/ | ✅ Complete |
| Order Management | orders/ | ✅ Complete |
| Reporting | reports/ | ✅ Complete |
| Inventory | inventory/ | ✅ Complete |
| Voucher Management | vouchers/ | ✅ Complete |
| History Tracking | history/ | ✅ Complete |
| Dashboard | dashboard/ | ✅ Complete |
| Multi-Language | i18n files | ✅ Complete |

