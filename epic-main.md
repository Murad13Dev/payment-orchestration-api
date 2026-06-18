You are working on an existing Payment Orchestration / PSP Aggregation platform.

This is a brownfield project, not a greenfield rewrite.

Existing project context:

* Backend already exists.
* Frontend already exists and is built with Vue.
* Frontend should remain Vue unless there is a strong technical reason to refactor a specific part.
* Backend stack: Java 17, Spring Boot, PostgreSQL, Spring Security, JWT, 2FA, REST API.
* Frontend UI language must be English.
* The system is an internal Super Admin backoffice for a payment orchestration platform.
* The platform integrates with external PSP/payment providers through their APIs.
* The platform will later allow merchants/clients to process payments through hosted checkout, payment links, or API integration.
* The business model is PSP aggregation/orchestration: provider access is configured internally, then offered to merchants with platform-controlled commissions, routing, filters, and checkout settings.

Main architectural goal:
Build the foundation of a serious payment orchestration backoffice without overengineering the first version.

Do not build the full payment processing engine yet.
Do not build full settlement, reconciliation, disputes, or merchant portal yet.
Do not build real PSP integrations yet unless existing code already has them.
Do not accept or process real card data in this phase.
Do not introduce microservices.
Do not rewrite the whole frontend unless absolutely necessary.

The first phase must focus on a clean, extensible foundation:

1. Super Admin authentication
2. 2FA login flow
3. Merchant / Provider management
4. PSP Terminal management
5. Shop management
6. Shop Processing Settings
7. Shop Connectors
8. Connector filters
9. Checkout Options
10. Checkout Settings
11. Shop API Keys
12. Audit Logs
13. Premium Admin Dashboard UI with real setup data and optional demo transaction preview

Core business model:
The main relationship is:

Merchant
→ Shop
→ Connector
→ PSP Terminal
→ Provider

Definitions:

* Merchant: client/business that will use the platform to accept payments.
* Provider: external PSP/payment provider integrated by the platform.
* PSP Terminal: provider-side payment terminal/gateway/configuration.
* Shop: merchant-owned business/project where payments are accepted.
* Connector: link between a Shop and a PSP Terminal. Used for routing/cascade readiness.
* Checkout Option: configuration for what payment options appear on hosted checkout.
* API Key: credentials generated for a Shop to use platform APIs.

Phase 1 scope:
Implement the administrative foundation only.

Required backend modules:

* auth
* admin-users
* business-entities
* merchants
* providers
* psp-terminals
* shops
* shop-processing-settings
* shop-connectors
* connector-filters
* checkout-options
* checkout-settings
* shop-api-keys
* audit-logs
* dashboard

Authentication requirements:

* No public registration.
* Super Admin is created internally or through seed data.
* Login flow:

    1. Super Admin enters email/login and password.
    2. Backend validates credentials.
    3. If credentials are valid, backend requires 2FA.
    4. Super Admin submits 2FA code.
    5. If 2FA is valid, backend returns JWT access token.
    6. JWT is valid for exactly 1 hour.
    7. No refresh token in Phase 1.
    8. After expiration, user must login and pass 2FA again.
* Required role in Phase 1: SUPER_ADMIN.
* All admin endpoints must require authenticated SUPER_ADMIN.

Business Entity requirements:
Create a unified business entity form with Entity Type:

* Merchant
* Provider

Fields:

* Name
* Registration Flow
* Registration Date
* Registry Name
* Business Email
* Registered Address
* Registered Country
* Base Currency
* Entity Type

Required:

* Name
* Registry Name
* Registration Flow
* Entity Type

Statuses:

* ACTIVE
* INACTIVE
* DISABLED

Merchant:

* Can have multiple Shops.

Provider:

* Can have multiple PSP Terminals.

PSP Terminal requirements:
A PSP Terminal belongs to a Provider.

Fields:

* State
* Provider Brand
* Name
* Provider

State:

* ACTIVE
* DISABLED

Rules:

* Provider is required.
* Disabled terminal must not participate in future routing/cascade logic.
* Terminal is configuration only in Phase 1; do not build real PSP processing yet.

Shop requirements:
A Shop belongs to a Merchant.

Fields:

* Name
* Display Name
* Merchant
* Shop State
* Shop URL
* Address Country
* Return URL
* Webhook URL
* Signing Key

Shop State:

* ACTIVE
* INACTIVE

Rules:

* Merchant is required.
* Inactive shop must not be eligible for future payment processing.
* Add Generate Signing Key action.
* Add Edit Shop action.
* Signing key is used later for request/callback/webhook signing.

Shop Processing Settings:
Each Shop must have processing settings.

Fields:

* Accept Card Data
* Terminal Via API
* Terminal Amount Via API

Defaults:

* Accept Card Data: false
* Terminal Via API: false
* Terminal Amount Via API: false

Important security rule:
Even if Accept Card Data exists as a setting, Phase 1 must not implement real card data processing. Hosted checkout / redirect flow should be the intended safe default.

Shop Connectors:
A Connector links a Shop to a PSP Terminal.

Fields:

* Payment Method
* Terminal
* Priority
* Weight
* Terminal Currency
* DP Min Commission
* DP Commission %
* WD Min Commission
* WD Commission %

Rules:

* Terminal is required.
* Shop is required.
* Priority defines cascade order.
* Weight defines distribution inside same priority.
* Connector commission fields are used as future fee/margin foundation.
* Full fee engine is not required in Phase 1.
* A simple commission preview may be shown in UI.

Connector Filters:
Each Connector may have filters.

Filters:

* Amount
* Payment Type
* Customer Country
* Currency
* IP Version
* IP Country
* Emails Whitelist
* Emails Blacklist
* Routing Groups

Rules:

* Connector is eligible for future routing only if request matches its filters.
* Phase 1 should store and manage filters.
* Do not build full routing engine yet.
* Design the model so routing engine can be added later.

Country / blocked country handling:
Do not create a heavy risk engine in Phase 1.
But country restrictions must be manageable through:

* Connector filters
* Checkout Option country settings
* Future-ready structure for global/merchant/provider-specific blocked countries

Recommended approach:

* Implement country filters at Connector level now.
* Keep architecture open for future Risk Rules / Blocked Countries module.
* UI should make country restrictions clear and manageable.

Checkout Options:
Checkout Options configure what appears on the hosted checkout page.

Fields:

* Payment Method
* Payment Type
* Currency
* State
* Sort Order
* Min Amount
* Max Amount
* Predefined Amount 1
* Predefined Amount 2
* Predefined Amount 3
* Default Amount
* Customer Country
* Routing Group
* Additional Fields
* Footer Text
* Exit Iframe
* Custom Name
* Connector

Payment Type:

* Deposit required in Phase 1.
* Withdrawal and Refund can be future enum values but do not implement full flows.

State:

* ENABLED
* DISABLED

Rules:

* Disabled checkout option must not appear on checkout page.
* Checkout Option can be linked to a Connector.
* Additional fields must be configurable.

Additional checkout fields:

* Customer Citizenship Country
* Customer First Name
* Customer Last Name
* Customer Date of Birth
* Customer Email
* Customer Phone
* Customer Account Number
* Billing Country
* Billing Address Line 1
* Billing Address Line 2
* Billing City
* Billing Postal Code
* Billing State
* Billing State Code CA
* Billing State Code US
* Document Number BR_CPF
* Document Number MX_CURP
* Document Number VN_TIN
* Optional PIN

Checkout Settings:
Each Shop should have checkout settings.

Fields:

* Exit Iframe
* Back to Shop Button
* Cancel Button
* Show Logo
* Show Shop Info
* Show Decline Reason
* Show Creation Date
* Skip Checkout Page
* Customer Cards
* Customer Profile
* Use JWT
* Pre-fill Checkout Fields
* Checkout Timeout Minutes
* In Progress Timeout Sec
* Cascading Confirmation Timeout Sec
* Result Page Redirect Timeout Sec
* Checkout URL
* Checkout Theme Code

Default values:

* Exit Iframe: false
* Back to Shop Button: true
* Cancel Button: true
* Show Logo: true
* Show Shop Info: true
* Show Decline Reason: false
* Show Creation Date: true
* Skip Checkout Page: false
* Customer Cards: false
* Customer Profile: false
* Use JWT: true
* Pre-fill Checkout Fields: true
* Checkout Timeout Minutes: 30
* In Progress Timeout Sec: 300
* Cascading Confirmation Timeout Sec: 30
* Result Page Redirect Timeout Sec: 5
* Checkout URL: null
* Checkout Theme Code: default

Checkout page scope:

* Admin should be able to configure checkout settings and options.
* Build checkout preview inside admin.
* Real customer checkout page can be prepared visually, but full payment processing is not required in Phase 1.
* Do not fake real successful payments.
* Demo preview is acceptable if clearly separated from real processing.

API Keys:
Shop must have API Keys section.

Create API Key action:

* Generate Public API Key.
* Generate Secret Key.
* Secret Key must be shown only once after creation.
* After modal is closed, only masked secret should be visible.
* Example: ************cdef

Security:

* Secret key must not be stored in plain text.
* Store secret hash or encrypted value.
* Public API Key can be stored openly.
* API Key statuses:

    * ACTIVE
    * DISABLED
* Disabled API key must not be valid for future API requests.

Audit Logs:
Write audit logs for important admin actions:

* create merchant
* create provider
* create terminal
* disable terminal
* create shop
* edit shop
* create connector
* disable connector
* create checkout option
* update checkout settings
* create API key
* disable API key
* generate signing key

Audit log fields:

* actor admin user
* action
* entity type
* entity id
* old value
* new value
* timestamp
* IP address if available

Dashboard:
Build a premium admin dashboard.
It should look like a serious fintech backoffice.

Dashboard must show real setup/configuration data:

* Merchants count
* Providers count
* Shops count
* Active shops
* Inactive shops
* PSP terminals count
* Disabled terminals
* Connectors count
* Checkout options count
* API keys count
* Recent audit log actions
* Configuration warnings

Useful warnings:

* Shops without connectors
* Active shops without API keys
* Disabled terminals used by connectors
* Checkout options without connector
* Shops missing webhook URL
* Shops missing return URL

Optional demo area:

* Demo payment volume chart
* Demo transaction status preview
* Demo provider performance preview

Important:
Demo data must be clearly separated from real setup data.
Do not pretend demo transactions are real.

Frontend requirements:

* Use existing Vue frontend.
* UI language: English.
* Admin panel should feel premium, clean, modern, and enjoyable to use.
* Use sidebar + topbar layout.
* Use responsive design.
* Use clean cards, tables, drawers, tabs, badges, and forms.
* Use detail pages or detail drawers where useful.
* Use status badges consistently.
* Use confirmation modals for dangerous actions.
* Use skeleton loading or loading states.
* Use empty states.
* Use inline validation.
* Use clear financial formatting.
* Use timezone-aware date display.
* Avoid childish design.
* Avoid unnecessary animations.
* Avoid overcomplicated abstractions.

Main frontend pages:

1. Login
2. 2FA Verification
3. Dashboard
4. Business Entities
5. Merchants
6. Providers
7. PSP Terminals
8. Shops
9. Shop Detail
10. Processing Settings
11. Connectors
12. Connector Filters
13. Checkout Options
14. Checkout Settings
15. Checkout Preview
16. API Keys
17. Audit Logs
18. Settings

Shop Detail page should be central:
Tabs:

* Overview
* Processing Settings
* Connectors
* Checkout Options
* Checkout Settings
* API Keys
* Audit Logs

Backend architecture rules:

* Use modular monolith.
* Keep modules explicit.
* Avoid microservices.
* Avoid unnecessary design patterns.
* Keep services readable and maintainable.
* Use DTOs for API requests/responses.
* Use validation annotations.
* Use database migrations.
* Use clear enum values.
* Use audit logging in service layer.
* Use transaction boundaries where needed.
* Keep future payment processing separate from admin configuration logic.

Database tables expected:

* admin_users
* admin_user_2fa
* business_entities
* merchants
* providers
* psp_terminals
* shops
* shop_processing_settings
* shop_connectors
* connector_filters
* checkout_options
* checkout_option_additional_fields
* checkout_settings
* shop_api_keys
* audit_logs

Future-ready but not Phase 1:

* payment transactions
* provider adapters
* routing engine
* cascade execution
* real hosted checkout payment execution
* real card data processing
* refunds
* disputes
* settlements
* reconciliation
* merchant portal
* full risk engine
* full fee engine

Implementation approach:

1. First inspect existing backend and frontend structure.
2. Do not rewrite blindly.
3. Identify what already exists.
4. Reuse working code if it is clean.
5. Refactor only where necessary.
6. Add missing backend modules gradually.
7. Add frontend pages gradually.
8. Keep API contracts stable.
9. Use mock/demo UI only where real backend data does not exist yet.
10. Clearly separate real data from demo data.

Expected output from the AI coding tool:

* Analyze current project structure.
* Propose a clean phased implementation plan.
* List backend modules to create/update.
* List frontend pages/components to create/update.
* List database migrations needed.
* List API endpoints needed.
* Identify risky areas.
* Do not start coding until the plan is clear.
