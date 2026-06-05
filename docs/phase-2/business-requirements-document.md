# Business Requirements Document — OMS Phase 2

**Project:** Order Management System — Web Modernization  
**Document Version:** 1.0  
**Role:** Product Owner / Business Analyst  
**Date:** 2026-06-05

---

## Table of Contents

- [Section A: Functional Enhancements (Cải thiện chức năng)](#section-a-functional-enhancements-cải-thiện-chức-năng)
  - [A1. Order-Level Voucher Expansion](#a1-order-level-voucher-expansion)
  - [A2. Loyalty Point Redemption](#a2-loyalty-point-redemption)
  - [A3. Customer Tiering System](#a3-customer-tiering-system)
- [Section B: New Modules & Feature Additions (Module & Chức năng mới)](#section-b-new-modules--feature-additions-module--chức-năng-mới)
  - [B1. Lens Usage & Shelf-life Tracking](#b1-lens-usage--shelf-life-tracking)
  - [B2. Product Near-Expiry Alert Filters](#b2-product-near-expiry-alert-filters)
  - [B3. Contact Lens Replacement Reminders](#b3-contact-lens-replacement-reminders)
  - [B4. System Settings Console (Module Cấu hình Hệ thống)](#b4-system-settings-console-module-cấu-hình-hệ-thống)

---

## Section A: Functional Enhancements (Cải thiện chức năng)

### A1. Order-Level Voucher Expansion

#### Business Context

Currently, vouchers can only be applied to individual line items within an order. This limitation reduces the promotional flexibility for marketing campaigns and prevents offering straightforward cart-level discounts (e.g., "10% off your entire purchase"). Expanding vouchers to the order level enables richer promotional strategies and a simpler checkout experience for customers.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-A1.1 | As a **customer**, I want to apply a single voucher code that discounts my entire order subtotal, so that I receive a simple, easy-to-understand discount without worrying about which items qualify. | High |
| US-A1.2 | As a **marketing manager**, I want to create promotional campaigns that offer order-level discounts (e.g., "₫200,000 off orders over ₫1,000,000"), so that I can run compelling seasonal promotions that drive higher average order values. | High |
| US-A1.3 | As a **CSR (Customer Service Representative)**, I want the checkout screen to clearly display the discount calculation breakdown (item discounts first, then order-level discount), so that I can explain the final price to customers confidently. | Medium |
| US-A1.4 | As a **marketing manager**, I want to set a minimum order value threshold for each order-level voucher, so that I ensure promotions are only redeemed on qualifying purchases. | High |

#### Functional Business Rules

**Voucher Applicability**
- A voucher can be configured as either **item-level** (legacy behavior) or **order-level** (new), but never both simultaneously.
- An order-level voucher applies to the **order subtotal after all item-level discounts have been calculated**.

**Discount Calculation Hierarchy**

The system must apply discounts in the following fixed sequence:

1. **Item-level discounts** are calculated first (per-line-item promotions, bulk discounts).
2. **Item-level vouchers** are applied to their respective line items.
3. **Order subtotal** is computed as: `SUM(all line-item totals after step 1 & 2)`.
4. **Order-level voucher** is applied to the order subtotal from step 3.

**Example Calculation:**

| Step | Description | Amount |
|------|-------------|--------|
| — | Cart: 3 items, raw total | ₫1,500,000 |
| 1 | Item A: 10% item discount | -₫50,000 |
| 2 | Item B: Item-level voucher applied | -₫30,000 |
| 3 | **Order Subtotal** (after item discounts) | **₫1,420,000** |
| 4 | Order-level voucher: 15% off order | -₫213,000 |
| — | **Final Total** | **₫1,207,000** |

**Minimum Order Value Rule**
- Each order-level voucher must have a configurable `minimum_order_value` field.
- The minimum is checked against the order subtotal **after item-level discounts** (step 3 in the hierarchy above).
- If the order subtotal is below the minimum, the voucher cannot be applied. The system must show a clear message: *"This voucher requires a minimum order value of ₫X after item discounts. Your current qualifying subtotal is ₫Y."*

**Voucher Conflict Rules**
- An order can have at most **one** order-level voucher applied at a time.
- An order-level voucher can coexist with item-level vouchers on individual line items.
- If a customer attempts to apply a second order-level voucher, the system replaces the previous one and recalculates the total.

**Refund & Cancellation Behavior**
- If an order with an order-level voucher is partially refunded, the voucher discount is proportionally reduced based on the refunded amount relative to the original qualifying subtotal.
- If the entire order is cancelled, the voucher is released back to the customer's available vouchers (if still within its validity period).

#### Acceptance Criteria

1. Marketing manager can create a voucher and set its type to "Order-Level."
2. Marketing manager can set a minimum order value when creating an order-level voucher.
3. At checkout, applying a valid order-level voucher recalculates the order total following the defined hierarchy.
4. Applying a voucher to an order below the minimum value displays an appropriate error message.
5. The order summary screen displays a line-by-line discount breakdown matching the hierarchy.
6. Applying a second order-level voucher replaces the first and refreshes the total.
7. Partial refunds proportionally reduce the order-level voucher discount.
8. Full cancellation releases the voucher back to the customer.

---

### A2. Loyalty Point Redemption

#### Business Context

Customers currently accumulate loyalty points through purchases but have no way to redeem them. Adding point redemption at checkout increases perceived customer value, encourages repeat purchases, and strengthens brand loyalty by giving points tangible monetary worth.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-A2.1 | As a **customer**, I want to redeem my available loyalty points for a cash discount during checkout, so that I feel rewarded for my continued purchases with Lens shop. | High |
| US-A2.2 | As a **customer**, I want to see exactly how many points I can redeem and their cash equivalent before applying them, so that I can make an informed decision. | High |
| US-A2.3 | As a **CSR**, I want redeemed points to be automatically refunded to the customer's account if an order is cancelled or items are returned, so that the customer is not unfairly penalized. | High |
| US-A2.4 | As a **business manager**, I want to configure point-to-cash conversion rates and redemption limits centrally, so that I can adjust the program's economics without involving the development team. | Medium |

#### Functional Business Rules

**Point Conversion**
- Loyalty points convert to cash at a configurable exchange rate (e.g., 100 points = ₫10,000).
- The exchange rate is managed via the System Settings Console (see Section B4).

**Redemption Limits**
- A **minimum redemption threshold** defines the fewest points a customer must redeem in a single transaction (e.g., 500 points).
- A **maximum redemption cap** limits the cash discount as a percentage of the order total (e.g., points cannot cover more than 50% of the order value).
- Customers cannot redeem more points than their current available balance.

**Redemption Flow at Checkout**

1. Customer views their available point balance and its cash equivalent.
2. Customer enters the number of points they wish to redeem.
3. The system validates:
   - Points entered ≥ minimum redemption threshold.
   - Points entered ≤ available balance.
   - Cash equivalent ≤ maximum redemption cap (% of order total).
4. On success, the order total is reduced by the cash equivalent of the redeemed points.
5. The redeemed points are **reserved** (deducted from available balance but not yet permanently consumed).

**Point Finalization & Reversal**
- Redeemed points are **permanently consumed** when the order status changes to **Completed** (or the business-defined final state).
- If an order is **cancelled** before completion, all redeemed points are **returned** to the customer's available balance.
- If an order is **partially returned**, points are refunded proportionally:
  - `Refunded Points = Redeemed Points × (Returned Item Value ÷ Original Order Subtotal)`, rounded down to the nearest whole point.
- Point reversals must be logged with a clear audit trail: date, order reference, points reversed, and reason.

**Display Rules**
- The checkout screen must show:
  - Available points balance.
  - Cash equivalent of the entered redemption amount.
  - Remaining order total after point redemption.
- Insufficient balance or limit violations must produce clear, human-readable messages.

#### Acceptance Criteria

1. Customer can view available loyalty points during checkout.
2. Customer can enter a point amount to redeem and see the cash discount applied.
3. System rejects redemption attempts below the minimum threshold with a clear message.
4. System rejects redemption attempts exceeding available balance with a clear message.
5. System caps redemption when the cash equivalent exceeds the maximum allowed percentage of order total.
6. Redeemed points are reserved upon order placement.
7. Points are permanently consumed upon order completion.
8. Cancelled orders trigger a full point refund to the customer.
9. Partial returns trigger a proportional point refund.
10. All point transactions appear in a dedicated audit log.

---

### A3. Customer Tiering System

#### Business Context

Treating all customers equally ignores the value of long-term loyalty. A tiered loyalty program recognizes and rewards the most valuable customers, incentivizing higher spending to reach the next tier. Tiers are based on immutable lifetime points — a customer's tier can only go up, never down.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-A3.1 | As a **customer**, I want to be automatically assigned a tier (Bronze, Silver, Gold, Platinum) based on my total lifetime points, so that my long-term loyalty is recognized without needing to apply. | High |
| US-A3.2 | As a **customer**, I want to earn points faster as I reach higher tiers (through point multipliers), so that I feel increasingly rewarded for my loyalty. | High |
| US-A3.3 | As a **business manager**, I want to configure tier thresholds and point multipliers centrally, so that I can fine-tune the loyalty program as the business evolves. | Medium |
| US-A3.4 | As a **CSR**, I want to see the customer's current tier clearly displayed on their profile, so that I can provide service appropriate to their loyalty level. | Low |

#### Functional Business Rules

**Tier Definition (Default Configuration)**

| Tier | Lifetime Points Threshold | Point Multiplier |
|------|--------------------------|------------------|
| Bronze | 0 — 999 | 1.0× (baseline) |
| Silver | 1,000 — 4,999 | 1.2× |
| Gold | 5,000 — 19,999 | 1.5× |
| Platinum | 20,000+ | 2.0× |

- All thresholds and multipliers are configurable via the System Settings Console (see Section B4).

**Immutability Principle**
- A customer's tier is determined **solely** by their **lifetime points** — the total points they have ever earned (not currently available points).
- Lifetime points **never decrease**. Returns, cancellations, and point redemptions affect only the **available** point balance, not the lifetime total.
- Once a customer reaches a tier, they **never drop** to a lower tier, even if they stop purchasing.

**Point Earning with Multipliers**
- When a purchase is completed, earned points are calculated as:
  - `Earned Points = Base Points × Tier Multiplier`
- Example: A Gold-tier customer (1.5× multiplier) making a purchase that would earn 200 base points receives 300 points.
- Both the base points and the multiplied total are added to lifetime points.

**Tier Progression**
- Tier assignment is recalculated after every purchase completion that adds lifetime points.
- When a customer crosses a tier threshold, they are immediately promoted to the new tier.
- The system may optionally trigger a notification (e.g., "Congratulations! You've reached Silver Tier!") — notification rules are managed separately.

**Display Rules**
- Customer profile screen must prominently display:
  - Current tier (with a recognizable visual indicator — color/icon/badge per tier).
  - Lifetime points total.
  - Points needed to reach the next tier (if not already at Platinum).
  - Current point multiplier.

#### Acceptance Criteria

1. Customer is automatically assigned Bronze tier upon first qualifying purchase.
2. Tier is recalculated after each purchase completion based on lifetime points.
3. Customer tier never decreases — once Silver, always at least Silver.
4. Point multiplier is applied at the correct rate for the customer's current tier.
5. Tier, lifetime points, and "points to next tier" are visible on the customer profile.
6. Business manager can change tier thresholds and multipliers without code changes.

---

## Section B: New Modules & Feature Additions (Module & Chức năng mới)

### B1. Lens Usage & Shelf-life Tracking

#### Business Context

Contact lenses are medical devices with strict usage durations. A daily lens worn for a month poses health risks. Similarly, all products have warehouse shelf-life constraints. The legacy system lacks any mechanism to track these critical safety attributes. This module adds mandatory usage classification and expiration tracking throughout the product lifecycle.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-B1.1 | As a **warehouse manager**, I want every contact lens product to have a mandatory usage duration classification (1 Day, 1 Month, 6 Months), so that inventory is correctly categorized and managed by replacement cycle. | High |
| US-B1.2 | As a **warehouse manager**, I want to record a warehouse expiration date for every product batch, so that I can prevent expired products from being shipped to customers. | High |
| US-B1.3 | As a **product administrator**, I want to set usage duration and expiration date when creating a single product, so that all new products are properly classified from day one. | High |
| US-B1.4 | As a **product administrator**, I want to set usage duration and expiration date via the bulk spreadsheet import, so that I can efficiently onboard large product catalogs without manual data entry. | High |
| US-B1.5 | As a **CSR**, I want to see a product's usage duration and expiration status on the product detail screen, so that I can answer customer questions about product shelf-life. | Medium |

#### Functional Business Rules

**Usage Duration Classification**
- Every contact lens product must be assigned exactly one usage duration:
  - **1 Day** — Single-use daily disposable lenses.
  - **1 Month** — Monthly replacement lenses.
  - **6 Months** — Extended-wear or traditional lenses.
- The usage duration is a **mandatory field** — a product cannot be saved or imported without it.
- Once set and the product has been involved in any order, the usage duration **cannot be changed**. (This prevents data inconsistency for replacement reminders and order history.)

**Warehouse Expiration Date**
- Every product batch/receiving entry must have a warehouse expiration date.
- The expiration date is a **mandatory field** during product creation and bulk import.
- An expired product (current date > warehouse expiration date) **cannot be added to an order**. The system must block the action with the message: *"This product batch has expired and cannot be sold."*

**Product Creation Form Requirements**
- The product creation form must include:
  - Usage duration dropdown (1 Day / 1 Month / 6 Months) — required.
  - Warehouse expiration date picker — required.

**Bulk Spreadsheet Import Requirements**
- The import template must include two new columns:
  - `usage_duration` — Accepted values: `1 Day`, `1 Month`, `6 Months`.
  - `warehouse_expiration_date` — Date format: `YYYY-MM-DD`.
- Import validation must reject rows with missing or invalid values in either column.
- The import summary report must list all rejected rows with the specific reason for rejection.

#### Acceptance Criteria

1. Product creation form includes a mandatory usage duration field with three valid options.
2. Product creation form includes a mandatory warehouse expiration date field.
3. System rejects product save/creation if either field is missing.
4. Bulk import template includes usage duration and expiration date columns.
5. Bulk import rejects rows with missing or invalid usage duration values.
6. Bulk import rejects rows with missing, invalid, or past expiration dates.
7. Expired products cannot be added to any order.
8. Usage duration cannot be modified after the product has been used in an order.

---

### B2. Product Near-Expiry Alert Filters

#### Business Context

Warehouse staff need to proactively identify and action products approaching their expiration date — whether for discounting, priority dispatch, or return to supplier. Without a dedicated filter, staff must manually scan expiry dates, which is error-prone and time-consuming.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-B2.1 | As a **warehouse manager**, I want a one-click filter on the product catalog that shows only items expiring within a configurable warning window, so that I can quickly identify stock requiring urgent action. | High |
| US-B2.2 | As a **warehouse staff member**, I want near-expiry products to be visually highlighted (e.g., amber/red indicators) in the product list, so that I can spot them immediately even without applying the filter. | Medium |
| US-B2.3 | As a **business manager**, I want to configure the near-expiry warning window (e.g., 90 days) centrally, so that I can adjust alert sensitivity based on product type or seasonality. | Medium |

#### Functional Business Rules

**Quick-Filter Behavior**
- The product catalog screen must include a **"Near Expiry"** quick-filter toggle.
- When activated, the filter shows only products whose warehouse expiration date falls within the configured warning window.
- The warning window is defined as: `Current Date + N days`, where `N` is configurable via the System Settings Console (default: 90 days).
- The filter must consider the **earliest expiring batch** for each product. If a product has multiple batches with different expiration dates, it appears in the filtered results if at least one batch is within the warning window.

**Visual Highlighting**
- Products within the warning window must display a visual indicator in the product list:
  - **Amber indicator**: Expiration is between day `N/2` and day `N` of the warning window (e.g., 45–90 days for a 90-day window).
  - **Red indicator**: Expiration is within day 0 to day `N/2` (e.g., 0–45 days for a 90-day window).
- Products already expired (expiration date < current date) display a distinct **Expired** badge and are excluded from order creation.

**Filter Reset**
- Clearing the "Near Expiry" filter returns the product catalog to its previous unfiltered state.

#### Acceptance Criteria

1. Product catalog has a "Near Expiry" toggle filter.
2. Activating the filter displays only products with at least one batch expiring within the configured warning window.
3. Products within the warning window display amber or red visual indicators based on proximity.
4. Expired products display an "Expired" badge and cannot be ordered.
5. The warning window duration is configurable in system settings.
6. Clearing the filter restores the full product catalog view.

---

### B3. Contact Lens Replacement Reminders

#### Business Context

Contact lenses have a fixed replacement cycle. Customers using monthly or 6-month lenses need to reorder before their current supply runs out. An automated reminder system ensures timely outreach, drives repeat sales, and protects customer eye health by preventing overuse of lenses beyond their intended lifespan.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-B3.1 | As a **business manager**, I want the system to automatically flag customers who are due for a contact lens replacement reminder after their last purchase, so that my CSR team can proactively reach out and secure repeat orders. | High |
| US-B3.2 | As a **CSR**, I want a dedicated dashboard showing all customers due for replacement reminders, sorted by urgency, so that I can prioritize my daily outreach efficiently. | High |
| US-B3.3 | As a **CSR**, I want to mark a reminder as "Contacted" after reaching out to the customer, so that the team avoids duplicate calls. | Medium |
| US-B3.4 | As a **CSR**, I want to see the customer's last order date and the specific product they need replaced, so that I can have a meaningful conversation with context. | Medium |

#### Functional Business Rules

**Eligible Products**
- Replacement reminders apply **only** to products with usage durations of **1 Month** or **6 Months**.
- **1 Day** lenses are excluded — they are consumables replaced too frequently for meaningful reminders.

**Reminder Trigger Timing**
- A customer becomes eligible for a reminder when the elapsed time since their last completed order containing an eligible product reaches the **reminder threshold**:

| Usage Duration | Replacement Cycle | Reminder Trigger (Days After Last Order) |
|---------------|-------------------|------------------------------------------|
| 1 Month | 30 days | 25 days |
| 6 Months | 180 days | 170 days |

- The trigger is calculated per unique customer + product combination. If a customer purchased both 1-Month and 6-Month lenses in the same order, they receive separate reminders for each.

**Reminder Superseding Rule**
- If a customer places a **new order** for the same product (same usage duration) before the reminder is actioned, the pending reminder is **automatically cancelled** and the reminder clock resets to the new order date.

**CSR Outreach Dashboard**
- The dashboard must display all active (un-actioned) reminders with the following columns:
  - **Customer Name** & contact information.
  - **Product Name** & usage duration.
  - **Last Order Date**.
  - **Days Since Last Order** (calculated dynamically).
  - **Urgency Indicator**:
    - **Green**: 0–5 days past the trigger date.
    - **Amber**: 6–15 days past the trigger date.
    - **Red**: 16+ days past the trigger date.
  - **Status**: Pending / Contacted / Converted / Dismissed.
  - **Action buttons**: Mark as Contacted, Mark as Dismissed.

**Reminder Statuses**

| Status | Description |
|--------|-------------|
| Pending | Reminder generated but not yet actioned. |
| Contacted | CSR has reached out; awaiting customer response. |
| Converted | Customer placed a new order as a result of the reminder. |
| Dismissed | CSR determined the reminder is not applicable (e.g., customer switched brands). |

- Moving a reminder to "Dismissed" requires a short note explaining the reason.

**Dashboard Sorting & Filtering**
- Default sort: Urgency (Red → Amber → Green), then by days since last order (descending).
- Filters: By CSR assignment, by usage duration, by status.

#### Acceptance Criteria

1. System automatically generates reminders 25 days after a 1-Month lens order is completed.
2. System automatically generates reminders 170 days after a 6-Month lens order is completed.
3. 1-Day lens orders do not generate reminders.
4. A new order for the same product automatically cancels any pending reminder for that customer+product combination.
5. CSR dashboard displays all pending reminders with correct urgency coloring.
6. CSR can mark a reminder as "Contacted" or "Dismissed" (with required note for dismissal).
7. Dashboard default sort is by urgency, then days since last order.
8. Dashboard supports filtering by usage duration and status.

---

### B4. System Settings Console (Module Cấu hình Hệ thống)

#### Business Context

Throughout the requirements above, numerous configurable parameters are referenced: point rates, tier thresholds, expiry warning windows, etc. Hard-coding these values would require development effort for every business rule adjustment. A centralized settings console empowers business managers to tune the system's operational parameters in real time, reducing dependency on the development team and accelerating business responsiveness.

#### User Stories

| ID | User Story | Priority |
|----|-----------|----------|
| US-B4.1 | As a **business manager**, I want a single, centralized console where I can view and modify all operational configuration parameters, so that I can adjust business rules without submitting a development request. | High |
| US-B4.2 | As a **business manager**, I want changes to configuration parameters to take effect immediately after saving, so that promotional campaigns and loyalty adjustments are not delayed. | High |
| US-B4.3 | As a **system administrator**, I want the settings console to be restricted to authorized personnel only, so that critical business rules cannot be modified by unauthorized staff. | High |
| US-B4.4 | As a **system administrator**, I want every configuration change to be logged with who made the change, what was changed, and when, so that we have a full audit trail for compliance and troubleshooting. | High |
| US-B4.5 | As a **business manager**, I want each setting to display its current value, a clear description of what it controls, and validation rules, so that I can confidently make changes without unintended consequences. | Medium |

#### Functional Business Rules

**Access Control**
- The System Settings Console is accessible only to users with the **"System Administrator"** or **"Business Manager"** role.
- Attempted access by unauthorized users must show an access-denied message.
- The console link/menu item must not appear in the navigation for unauthorized users.

**Configurable Parameters**

The following parameters must be configurable (derived from requirements in preceding sections):

| Category | Parameter | Description | Default Value | Validation |
|----------|-----------|-------------|---------------|------------|
| Loyalty — Points | Point Earn Rate | Base points earned per ₫100,000 spent | Intentionally blank — defined in current legacy system | Must be > 0 |
| Loyalty — Points | Redemption Exchange Rate | Cash value per point (e.g., 1 point = ₫100) | Intentionally blank | Must be > 0 |
| Loyalty — Points | Minimum Redemption Points | Fewest points redeemable in one transaction | 500 | Must be ≥ 0 |
| Loyalty — Points | Max Redemption Percentage | Max % of order total that points can cover | 50% | Must be 1–100 |
| Loyalty — Tiers | Bronze Threshold | Maximum lifetime points for Bronze tier | 999 | Must be ≥ 0 |
| Loyalty — Tiers | Silver Threshold | Maximum lifetime points for Silver tier | 4,999 | Must be > Bronze |
| Loyalty — Tiers | Gold Threshold | Maximum lifetime points for Gold tier | 19,999 | Must be > Silver |
| Loyalty — Tiers | Platinum Threshold | Lifetime points for Platinum tier | 20,000 | Must be > Gold |
| Loyalty — Tiers | Silver Multiplier | Point multiplier for Silver tier | 1.2× | Must be ≥ 1.0 |
| Loyalty — Tiers | Gold Multiplier | Point multiplier for Gold tier | 1.5× | Must be ≥ Silver multiplier |
| Loyalty — Tiers | Platinum Multiplier | Point multiplier for Platinum tier | 2.0× | Must be ≥ Gold multiplier |
| Inventory — Expiry | Near-Expiry Warning Days | Days before warehouse expiration to trigger alerts | 90 | Must be ≥ 1 |
| Reminders | 1-Month Reminder Days | Days after order to trigger 1-Month replacement reminder | 25 | Must be > 0, < 30 |
| Reminders | 6-Month Reminder Days | Days after order to trigger 6-Month replacement reminder | 170 | Must be > 0, < 180 |

**Change Behavior**
- Changes take effect **immediately** upon save — no deployment, restart, or cache clearing is required.
- If a parameter is changed while a customer is mid-checkout, the new value applies to the next calculation step (e.g., if point exchange rate changes, the updated rate applies when the customer clicks "Apply Points" next).

**Validation**
- Every parameter must have defined validation rules, enforced at the point of save.
- If a business manager enters an invalid value, the console must reject the save and display a clear error message explaining the constraint.
- Example: Setting Silver Threshold lower than Bronze Threshold must produce: *"Silver tier threshold must be greater than the Bronze tier threshold (currently 999)."*

**Audit Logging**
- Every save action must generate an audit log entry containing:
  - **Timestamp** of the change.
  - **User** who made the change (name/ID).
  - **Parameter name** that was changed.
  - **Old value** before the change.
  - **New value** after the change.
- The audit log must be viewable within the console (read-only) for at least the last 12 months.

**Console Organization**
- Settings must be grouped by business domain category (e.g., "Loyalty — Points", "Loyalty — Tiers", "Inventory — Expiry", "Reminders") for easy navigation.
- Each setting row displays: Parameter name, description, current value, and an edit control.
- A "Save All Changes" button at the bottom persists all modifications in a single action.

#### Acceptance Criteria

1. System Settings Console is accessible only to System Administrator and Business Manager roles.
2. Unauthorized users do not see the console navigation item and cannot access it directly.
3. All parameters listed in the table above are present and editable.
4. Each parameter displays its description and validation rules.
5. Invalid values are rejected with a clear error message on save.
6. Changes take effect immediately upon save.
7. Every save generates an audit log entry with timestamp, user, parameter, old value, and new value.
8. Audit log is viewable within the console.
9. Settings are organized by business domain category.

---

## Document Revision History

| Version | Date | Author | Changes |
|---------|------|--------|---------|
| 1.0 | 2026-06-05 | Product Owner | Initial release — Phase 2 BRD covering 7 features across Functional Enhancements and New Modules. |
