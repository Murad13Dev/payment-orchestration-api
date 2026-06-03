C:\Users\User\Desktop\Project\payment-orchestration-dashboard bu menim front hissemdi.
# Payment Orchestration Platform — Technical Roadmap & EPIC Documentation

## 1. Project Goal

Bu layihənin məqsədi merchant-lər, provider-lər, payment terminal-lar, shop-lar, connector-lar, checkout settings, payment processing, routing/cascade, webhooks, refunds, reconciliation, settlement və reporting-i idarə edən Payment Orchestration Platform yaratmaqdır.

Platforma mərhələli şəkildə hazırlanmalıdır:

* V1 — Admin Backoffice Configuration
* V2 — Payment Processing & Checkout
* V3 — Operations, Webhooks, Settlement, Reconciliation
* V4 — Risk, Compliance, Reporting, Observability

Əsas prinsip: əvvəl configuration və idarəetmə qurulur, sonra real payment flow əlavə olunur, daha sonra accounting/operations, ən sonda risk/compliance/reporting gücləndirilir.

---

# VERSION 1 — Admin Backoffice Configuration

## V1 Goal

V1-in məqsədi real payment processing yazmadan platformanın idarəetmə hissəsini qurmaqdır.

V1-də Super Admin sistemə daxil olur, Merchant/Provider yaradır, Provider üçün PSP Terminal yaradır, Merchant üçün Shop yaradır, Shop-a Connector bağlayır, Checkout Options və API Keys yaradır.

V1-də routing/cascade real işləməyə bilər, amma DB strukturu və config gələcək payment engine üçün hazır olmalıdır.

---

## EPIC 1: Project Setup

### Tasks

* Create Spring Boot Java 17 project
* Configure Maven/Gradle structure
* Configure PostgreSQL connection
* Configure application profiles: local, dev, prod
* Configure Flyway migration
* Add base exception handling
* Add common API response format
* Add global request validation structure
* Add health check endpoint
* Add README initial setup instructions

### Acceptance Criteria

* Project local-da run olur
* PostgreSQL connection işləyir
* Flyway migration startup-da işləyir
* Health endpoint cavab verir
* Common response format bütün endpoint-lər üçün standartdır

---

## EPIC 2: Docker / Local Environment

### Tasks

* Add Dockerfile for backend
* Add docker-compose.yml for PostgreSQL
* Add optional Redis placeholder for future usage
* Add .env.example file
* Add local database volume
* Add local setup documentation
* Add command examples for build/run/test

### Acceptance Criteria

* Developer project-i docker compose ilə qaldıra bilir
* PostgreSQL container işləyir
* Backend local profile ilə DB-yə qoşulur
* README-də addımlar aydındır

---

## EPIC 3: Database Base Migrations

### Tasks

* Create enum migrations
* Create timestamp conventions
* Create common UUID strategy
* Create admin_users table
* Create business_entities base tables
* Create indexes for common search fields

### Acceptance Criteria

* Database sıfırdan düzgün yaranır
* Migration-lar təkrar run zamanı conflict yaratmır
* Əsas enum-lar DB-də mövcuddur

---

## EPIC 4: Common Response & Exception Handling

### Tasks

* Create ApiResponse wrapper
* Create PageResponse wrapper
* Create ErrorResponse structure
* Add GlobalExceptionHandler
* Handle validation errors
* Handle business exceptions
* Handle unauthorized/forbidden errors
* Handle not found errors
* Hide internal exception details from client

### Standard Success Response

```json
{
  "success": true,
  "data": {}
}
```

### Standard Error Response

```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Validation failed",
  "errors": {
    "name": "Name is required"
  }
}
```

### Acceptance Criteria

* Bütün API-lar eyni response format qaytarır
* Validation error-lar frontend üçün oxunaqlıdır
* Internal stack trace client-ə çıxmır

---

## EPIC 5: Validation Rules

### Tasks

* Add Jakarta Validation
* Validate required fields
* Validate email format
* Validate URL format
* Validate ISO country code
* Validate ISO currency code
* Validate amount values
* Validate percentage values
* Validate priority and weight
* Validate default amount range
* Validate connector-shop relation

### Acceptance Criteria

* Invalid request-lər DB-yə düşmür
* Frontend bütün validation error-ları field-level göstərə bilir
* Business validation-lar service layer-də qorunur

---

## EPIC 6: Security Base Setup

### Tasks

* Configure Spring Security
* Disable default form login
* Configure stateless session
* Configure JWT filter placeholder
* Configure CORS
* Configure password encoder with BCrypt
* Configure security headers
* Protect /api/admin/** endpoints
* Allow only auth endpoints without JWT

### Acceptance Criteria

* Admin endpoint-lər token olmadan açılmır
* Login endpoint public qalır
* Security config sadə və oxunaqlıdır

---

## EPIC 7: Auth / Super Admin / 2FA

### Tasks

* Create admin_users table
* Create admin_user_2fa table
* Seed Super Admin
* Implement login endpoint
* Validate email/login and password
* Return temporary login token after valid credentials
* Implement 2FA verification endpoint
* Generate JWT access token after valid 2FA
* JWT expiration strictly 1 hour
* No refresh token in V1
* Add logout endpoint on frontend side
* Add last_login_at update

### Endpoints

```http
POST /api/admin/auth/login
POST /api/admin/auth/2fa/verify
GET  /api/admin/auth/me
```

### Acceptance Criteria

* Super Admin login edə bilir
* 2FA olmadan access token verilmir
* JWT 1 saatdan sonra keçərsiz olur
* Token bitəndən sonra login + 2FA təkrar tələb olunur
* Refresh token yoxdur

---

## EPIC 8: Encryption / Secrets Management

### Tasks

* Implement EncryptionService
* Implement HashService
* Implement KeyGeneratorService
* Implement MaskingService
* Store encryption master key via environment variable
* Encrypt 2FA secret
* Encrypt shop signing key
* Hash API secret key
* Store secret last 4 characters
* Add secure random key generation

### Acceptance Criteria

* Sensitive secret-lər plain text saxlanmır
* API secret hash saxlanır
* Signing key encrypted saxlanır
* 2FA secret encrypted saxlanır
* Secret masking utility mövcuddur

---

## EPIC 9: Business Entities

### Tasks

* Create business_entities table
* Create merchants table
* Create providers table
* Implement create Merchant/Provider API
* Implement list Merchants API
* Implement list Providers API
* Implement business entity detail API
* Implement status update API
* Add audit log for create/update/status change

### Entity Types

* MERCHANT
* PROVIDER

### Entity Statuses

* ACTIVE
* INACTIVE
* DISABLED

### Endpoints

```http
POST  /api/admin/business-entities
GET   /api/admin/business-entities
GET   /api/admin/business-entities/{id}
GET   /api/admin/merchants
GET   /api/admin/providers
PATCH /api/admin/business-entities/{id}/status
```

### Acceptance Criteria

* Eyni formadan Merchant və Provider yaradıla bilir
* Required field-lər yoxlanır
* Merchant yaradanda merchants record yaranır
* Provider yaradanda providers record yaranır
* Disabled entity ilə yeni dependent object yaratmaq qadağan edilir

---

## EPIC 10: PSP Terminals

### Tasks

* Create psp_terminals table
* Implement create terminal API
* Implement terminal list API
* Implement terminal detail API
* Implement disable terminal API
* Add filters by provider/state/brand
* Add audit log

### Terminal States

* ACTIVE
* DISABLED

### Endpoints

```http
POST  /api/admin/psp-terminals
GET   /api/admin/psp-terminals
GET   /api/admin/psp-terminals/{id}
PATCH /api/admin/psp-terminals/{id}/disable
```

### Acceptance Criteria

* Terminal yalnız Provider üçün yaradıla bilir
* Provider olmadan terminal yaratmaq mümkün deyil
* Disabled terminal routing/cascade üçün yararsız sayılır
* Disabled terminal ilə yeni connector yaratmaq mümkün deyil

---

## EPIC 11: Shops

### Tasks

* Create shops table
* Implement create shop API
* Implement edit shop API
* Implement shop detail API
* Implement shop list API
* Implement generate signing key API
* Encrypt signing key
* Add audit log

### Shop States

* ACTIVE
* INACTIVE

### Endpoints

```http
POST /api/admin/shops
GET  /api/admin/shops
GET  /api/admin/shops/{id}
PUT  /api/admin/shops/{id}
POST /api/admin/shops/{id}/signing-key/generate
```

### Acceptance Criteria

* Shop yalnız Merchant üçün yaradıla bilir
* Inactive Merchant üçün yeni Shop yaratmaq olmaz
* Signing key generate edilir və encrypted saxlanır
* Shop detail bütün əsas section-ları qaytarır

---

## EPIC 12: Shop Processing Settings

### Tasks

* Create shop_processing_settings table
* Auto-create processing settings on shop creation
* Implement update processing settings API

### Settings

* accept_card_data
* terminal_via_api
* terminal_amount_via_api

### Endpoint

```http
PUT /api/admin/shops/{shopId}/processing-settings
```

### Acceptance Criteria

* Shop yarananda default processing settings yaranır
* Settings update edilə bilir
* Accept Card Data default false-dur

---

## EPIC 13: Checkout Settings

### Tasks

* Create checkout_settings table
* Auto-create checkout settings on shop creation
* Implement update checkout settings API

### Settings

* exit_iframe
* back_to_shop_button
* cancel_button
* show_logo
* show_shop_info
* show_decline_reason
* show_creation_date
* skip_checkout_page
* customer_cards
* customer_profile
* use_jwt
* pre_fill_checkout_fields
* checkout_timeout_minutes
* in_progress_timeout_sec
* cascading_confirmation_timeout_sec
* result_page_redirect_timeout_sec
* checkout_url
* checkout_theme_code

### Endpoint

```http
PUT /api/admin/shops/{shopId}/checkout-settings
```

### Acceptance Criteria

* Shop yarananda default checkout settings yaranır
* Timeout dəyərləri müsbət olmalıdır
* Checkout theme default olaraq default saxlanır

---

## EPIC 14: Connectors

### Tasks

* Create shop_connectors table
* Implement create connector API
* Implement list connectors by shop API
* Implement connector detail API
* Implement disable connector API
* Validate connector-terminal-shop relation
* Add audit log

### Endpoint

```http
POST  /api/admin/shops/{shopId}/connectors
GET   /api/admin/shops/{shopId}/connectors
GET   /api/admin/connectors/{connectorId}
PATCH /api/admin/connectors/{connectorId}/disable
```

### Acceptance Criteria

* Connector yalnız Shop-a bağlı yaranır
* Connector bir Terminal-a bağlıdır
* Terminal disabled-dırsa connector yaratmaq olmaz
* Priority > 0 olmalıdır
* Weight 0–100 aralığında olmalıdır

---

## EPIC 15: Connector Filters

### Tasks

* Create connector_filters table
* Implement create/update connector filters API
* Validate amount range
* Validate country/currency/email fields
* Add audit log

### Filters

* amount
* payment_type
* customer_country
* currency
* ip_version
* ip_country
* emails_whitelist
* emails_blacklist
* routing_groups

### Endpoint

```http
PUT /api/admin/connectors/{connectorId}/filters
```

### Acceptance Criteria

* Connector filters bir connector üçün saxlanır
* minAmount maxAmount-dan böyük ola bilməz
* Blacklist email uyğun gəlirsə connector routing üçün yararsızdır
* Filter data gələcək routing engine üçün oxunaqlıdır

---

## EPIC 16: Checkout Options

### Tasks

* Create checkout_options table
* Implement create checkout option API
* Implement update checkout option API
* Implement list checkout options API
* Implement disable checkout option API
* Validate connector belongs to same shop
* Add audit log

### Endpoint

```http
POST  /api/admin/shops/{shopId}/checkout-options
GET   /api/admin/shops/{shopId}/checkout-options
PUT   /api/admin/checkout-options/{optionId}
PATCH /api/admin/checkout-options/{optionId}/disable
```

### Acceptance Criteria

* Checkout Option Shop-a bağlıdır
* Optional connector eyni Shop-a aid olmalıdır
* Disabled option checkout page-də görünməməlidir
* Default amount min/max aralığında olmalıdır

---

## EPIC 17: Checkout Option Additional Fields

### Tasks

* Create checkout_option_additional_fields table
* Define supported additional field codes
* Implement set additional fields API
* Validate duplicate field codes
* Add audit log

### Endpoint

```http
PUT /api/admin/checkout-options/{optionId}/additional-fields
```

### Acceptance Criteria

* Additional fields checkout option-a bağlı saxlanır
* Duplicate field code olmur
* Field-lər sort_order ilə sıralanır
* Required flag saxlanır

---

## EPIC 18: Shop API Keys

### Tasks

* Create shop_api_keys table
* Implement create API key API
* Generate public key
* Generate secret key
* Show secret only once
* Hash secret key
* Store secret last4
* Implement list masked API keys API
* Implement disable API key API
* Add audit log

### Endpoint

```http
POST  /api/admin/shops/{shopId}/api-keys
GET   /api/admin/shops/{shopId}/api-keys
PATCH /api/admin/api-keys/{apiKeyId}/disable
```

### Acceptance Criteria

* Secret key yalnız yaradılan anda göstərilir
* Secret plain text DB-də saxlanmır
* List API yalnız masked secret göstərir
* Disabled API key gələcək merchant API authentication-da qəbul olunmur

---

## EPIC 19: Audit Logs

### Tasks

* Create audit_logs table
* Implement AuditLogService
* Add audit log for all critical admin actions
* Add audit logs list API
* Add filters by actor/action/entity/date

### Endpoint

```http
GET /api/admin/audit-logs
```

### Critical Actions

* create merchant
* create provider
* update entity status
* create terminal
* disable terminal
* create shop
* edit shop
* generate signing key
* create connector
* disable connector
* update connector filters
* create checkout option
* update checkout option
* disable checkout option
* create API key
* disable API key

### Acceptance Criteria

* Hər critical action audit_logs cədvəlinə yazılır
* actor_user_id saxlanır
* old_values və new_values lazım olan yerlərdə saxlanır
* Audit log silinmir

---

## EPIC 20: Pagination / Search / Filters

### Tasks

* Add pagination to list APIs
* Add sorting support
* Add search by name/email
* Add status filters
* Add date range filters
* Add audit filters
* Add standard PageResponse

### Acceptance Criteria

* List endpoint-lər unbounded data qaytarmır
* Frontend page/size/sort göndərə bilir
* Search/filter-lər performanslıdır
* Index-lər əlavə edilib

---

## EPIC 21: API Documentation / Swagger

### Tasks

* Add OpenAPI / Swagger configuration
* Document all admin endpoints
* Add request examples
* Add response examples
* Add error response examples
* Add auth header documentation

### Acceptance Criteria

* Swagger UI açılır
* Frontend developer endpoint-ləri Swagger-dən görə bilir
* Request/response structure aydındır

---

## EPIC 22: Seed Data

### Tasks

* Seed Super Admin
* Seed sample Merchant
* Seed sample Provider
* Seed sample Terminal
* Seed sample Shop
* Seed sample Connector
* Seed default checkout settings
* Seed sample checkout option

### Acceptance Criteria

* Local environment test data ilə hazır açılır
* Frontend developer boş dashboard görmür
* Seed data prod-da ehtiyatla idarə olunur

---

## EPIC 23: Backend Integration Tests

### Tasks

* Add Testcontainers PostgreSQL
* Test Flyway migrations
* Test auth flow
* Test protected endpoints
* Test Merchant/Provider creation
* Test Terminal creation
* Test Shop creation with default settings
* Test Connector creation
* Test Checkout Option creation
* Test API key one-time secret behavior
* Test Audit logs

### Acceptance Criteria

* Integration tests real PostgreSQL ilə işləyir
* CI-də testlər keçir
* DB relation bug-ları erkən tutulur

---

## EPIC 24: Deployment Preparation

### Tasks

* Add production profile
* Add environment variables
* Add backend Docker image build
* Add frontend production build
* Add Nginx config for dashboard
* Configure CORS for dashboard domain
* Add migration run strategy
* Add deployment README

### Acceptance Criteria

* Backend production profile ilə deploy oluna bilir
* Frontend build production server-də işləyir
* Environment secrets hardcoded deyil
* Deployment addımları sənədləşdirilib

---

# VERSION 2 — Payment Processing & Checkout

## V2 Goal

V2-də artıq real payment flow başlayır. Merchant API vasitəsilə payment yaradır, platforma connector seçir, provider adapter vasitəsilə payment-i provider-ə göndərir, checkout session yaradır və nəticəni izləyir.

---

## EPIC 25: Merchant API Authentication

### Tasks

* Implement public API authentication
* Validate Public API Key
* Validate Secret Key based signature
* Add timestamp validation
* Add replay attack protection
* Reject disabled API keys
* Reject inactive shops
* Add authentication logs

### Headers

```http
X-Api-Key: pk_live_xxxxx
X-Signature: signature
X-Timestamp: 1717420000
X-Idempotency-Key: unique-key
```

### Acceptance Criteria

* Merchant API key olmadan payment yarada bilmir
* Disabled API key qəbul olunmur
* Invalid signature rədd edilir
* Timestamp çox köhnədirsə request rədd edilir
* Replay request qorunur

---

## EPIC 26: Idempotency

### Tasks

* Create idempotency_keys table
* Store idempotency key per shop/API key
* Store request hash
* Store response snapshot
* Return same response for duplicate request
* Reject same key with different request body

### Acceptance Criteria

* Eyni request iki payment yaratmır
* Retry təhlükəsizdir
* Duplicate request eyni response qaytarır
* Fərqli body ilə eyni idempotency key qəbul edilmir

---

## EPIC 27: Payment Core Tables

### Tasks

* Create payments table
* Create payment_attempts table
* Create payment_events table
* Create payment_customers table if needed
* Store merchant order id
* Store amount/currency/status/type
* Store selected connector/terminal/provider
* Store customer data with masking/encryption rules

### Acceptance Criteria

* Payment əsas məlumatları saxlanır
* Bir payment çox attempt saxlaya bilir
* Payment event history saxlanır
* Customer sensitive data açıq saxlanmır

---

## EPIC 28: Payment State Machine

### Tasks

* Define payment statuses
* Define allowed transitions
* Implement state transition service
* Reject invalid transitions
* Add event log for status changes

### Payment Statuses

* CREATED
* PENDING
* IN_PROGRESS
* AUTHORIZED
* SUCCEEDED
* FAILED
* DECLINED
* CANCELLED
* EXPIRED
* REFUNDED
* PARTIALLY_REFUNDED

### Acceptance Criteria

* Status dəyişiklikləri sərbəst update edilmir
* FAILED-dən SUCCEEDED-ə keçid qadağandır
* SUCCEEDED payment refund edilə bilir
* Status history saxlanır

---

## EPIC 29: Payment Create API

### Tasks

* Implement create payment endpoint
* Validate merchant authentication
* Validate idempotency key
* Validate shop state
* Validate amount/currency
* Validate checkout option availability
* Create payment record
* Create checkout session if needed
* Return checkout URL or direct provider action

### Endpoint

```http
POST /api/v1/payments
```

### Acceptance Criteria

* Merchant payment yarada bilir
* Invalid shop/API key/payment data rədd edilir
* Payment CREATED/PENDING statusunda yaranır
* Checkout flow üçün URL qaytarılır

---

## EPIC 30: Routing Engine

### Tasks

* Implement connector selection service
* Filter connectors by shop
* Filter by connector state
* Filter by terminal state
* Filter by payment method
* Filter by payment type
* Filter by currency
* Filter by amount
* Filter by customer country
* Filter by IP country
* Filter by email whitelist/blacklist
* Filter by routing group
* Sort by priority
* Apply weight distribution inside same priority

### Acceptance Criteria

* Disabled connector seçilmir
* Disabled terminal seçilmir
* Filter-ə uyğun olmayan connector seçilmir
* Priority əsaslı seçim işləyir
* Weight-based selection işləyir

---

## EPIC 31: Provider Adapter Architecture

### Tasks

* Define PaymentProviderAdapter interface
* Define createPayment method
* Define refund method
* Define verifyWebhook method
* Define mapProviderStatus method
* Implement provider registry
* Add mock provider adapter
* Add first real provider adapter placeholder

### Acceptance Criteria

* Provider-lər eyni interface ilə qoşulur
* Core payment service provider-specific koddan ayrıdır
* Mock adapter ilə test payment flow işləyir
* Yeni provider əlavə etmək üçün core logic dəyişmir

---

## EPIC 32: Provider Credentials Management

### Tasks

* Create provider_credentials table
* Create terminal_credentials table
* Store encrypted credential config
* Support sandbox/production environment
* Add credential rotation fields
* Add credential status
* Add admin UI/API for credential management if needed

### Acceptance Criteria

* Provider credentials plain text saxlanmır
* Terminal-specific credentials saxlanır
* Sandbox/prod ayrımı var
* Disabled credentials istifadə olunmur

---

## EPIC 33: Cascade Execution

### Tasks

* Implement cascade service
* Try selected connector
* On timeout/failure try next connector
* Record every payment attempt
* Stop cascade on success
* Stop cascade on non-retryable decline
* Apply cascade confirmation timeout
* Add attempt result mapping

### Acceptance Criteria

* Failed provider attempt payment-i tam öldürmür
* Növbəti uyğun connector yoxlanılır
* Bütün attempt-lər payment_attempts table-da saxlanır
* Success olanda cascade dayanır

---

## EPIC 34: Checkout Public Page

### Tasks

* Build public checkout page
* Load checkout session by payment id/token
* Apply checkout settings
* Show payment methods from checkout options
* Show predefined amounts
* Show additional fields
* Validate customer input
* Support skip checkout page
* Support result page
* Support redirect back to shop

### Acceptance Criteria

* Customer checkout page-i görə bilir
* Disabled checkout option görünmür
* Additional fields düzgün göstərilir
* Timeout keçəndə session expired olur
* Result page merchant return URL-ə redirect edir

---

## EPIC 35: Checkout Session Security

### Tasks

* Create checkout_sessions table
* Generate secure checkout token
* Support JWT checkout session if enabled
* Add checkout timeout
* Add in-progress timeout
* Prevent expired session usage
* Add session event logs

### Acceptance Criteria

* Checkout session müddətli olur
* Expired session ilə payment davam etmir
* Session token random və təhlükəsizdir
* Use JWT setting işləyir

---

# VERSION 3 — Webhooks, Refunds, Settlement, Reconciliation

## V3 Goal

V3 platformanı real operation səviyyəsinə gətirir. Provider webhook-ları qəbul olunur, merchant webhook-ları göndərilir, refund/withdrawal işləyir, settlement və reconciliation başlayır.

---

## EPIC 36: Provider Webhook Receiver

### Tasks

* Create provider_webhook_events table
* Receive provider callbacks
* Verify provider signature
* Store raw payload
* Store headers
* Detect duplicate webhook
* Process webhook idempotently
* Map provider status to internal status
* Update payment/attempt status
* Add processing error tracking

### Acceptance Criteria

* Provider webhook-ları qəbul edilir
* Duplicate webhook payment status-u qarışdırmır
* Invalid signature webhook rədd edilir
* Raw payload audit üçün saxlanır

---

## EPIC 37: Merchant Webhook Delivery

### Tasks

* Create merchant_webhook_events table
* Generate merchant webhook payload
* Sign webhook using shop signing key
* Send webhook to shop webhook_url
* Store response code/body
* Retry failed webhook delivery
* Add max retry count
* Add dead-letter status
* Add manual resend API

### Acceptance Criteria

* Payment result merchant-a göndərilir
* Webhook signature əlavə olunur
* Failed delivery retry edilir
* Max retry-dən sonra failed/dead-letter status olur
* Admin manual resend edə bilir

---

## EPIC 38: Background Jobs / Scheduler

### Tasks

* Add scheduler infrastructure
* Process expired checkout sessions
* Process stuck IN_PROGRESS payments
* Retry merchant webhooks
* Retry reconciliation imports if needed
* Scan stuck provider attempts
* Add job execution logs

### Acceptance Criteria

* Timeout-lar avtomatik işlənir
* Webhook retry background-da gedir
* Stuck payment-lər aşkar olunur
* Job failure loglanır

---

## EPIC 39: Refund Processing

### Tasks

* Create refunds table
* Create refund_attempts table
* Implement refund API
* Validate payment refundable state
* Support full refund
* Support partial refund
* Call provider refund adapter
* Track refund status
* Send merchant webhook on refund result

### Endpoint

```http
POST /api/v1/refunds
```

### Acceptance Criteria

* SUCCEEDED payment refund edilə bilir
* Failed payment refund edilmir
* Partial refund total amount-dan çox ola bilməz
* Refund attempt-lər saxlanır
* Refund webhook merchant-a gedir

---

## EPIC 40: Withdrawal Processing

### Tasks

* Create withdrawals table
* Create withdrawal_attempts table
* Implement withdrawal request API
* Validate merchant/shop/API key
* Route withdrawal by connector settings
* Call provider withdrawal adapter
* Track withdrawal status
* Add withdrawal webhooks

### Acceptance Criteria

* Withdrawal ayrıca payment type kimi idarə olunur
* Withdrawal attempt-lər saxlanır
* Provider result status-a map olunur
* Merchant result alır

---

## EPIC 41: Fee / Commission Engine

### Tasks

* Create payment_fees table
* Calculate DP commission
* Calculate WD commission
* Apply min commission
* Apply percentage commission
* Store gross amount
* Store fee amount
* Store net amount
* Add rounding rules
* Add fee calculation logs

### Acceptance Criteria

* Connector commission config real payment-də tətbiq olunur
* Min commission düzgün işləyir
* Percent commission düzgün hesablanır
* Net amount saxlanır
* Fee calculation audit edilə bilir

---

## EPIC 42: Ledger / Balance Accounting

### Tasks

* Create accounts table
* Create ledger_entries table
* Create balances table
* Create balance_movements table
* Implement append-only ledger
* Record payment success movement
* Record refund movement
* Record settlement movement
* Prevent direct balance mutation
* Add balance recalculation tool

### Acceptance Criteria

* Money movement append-only saxlanır
* Balance birbaşa manual dəyişmir
* Hər balance change ledger entry-yə bağlıdır
* Refund və settlement balance-a təsir edir

---

## EPIC 43: Settlement

### Tasks

* Create settlements table
* Create settlement_items table
* Group successful payments by merchant/shop/currency
* Calculate net settlement amount
* Include fees/refunds/adjustments
* Add settlement statuses
* Generate settlement report
* Mark items as settled
* Add settlement export

### Settlement Statuses

* DRAFT
* CONFIRMED
* PAID
* CANCELLED

### Acceptance Criteria

* Merchant üçün settlement hesablana bilir
* Eyni payment iki settlement-ə düşmür
* Fees/refunds nəzərə alınır
* Settlement report export olunur

---

## EPIC 44: Reconciliation

### Tasks

* Create reconciliation_imports table
* Create reconciliation_items table
* Upload provider settlement/reconciliation file
* Parse provider file
* Match provider transactions with internal payments
* Detect missing internal payment
* Detect missing provider transaction
* Detect amount mismatch
* Detect status mismatch
* Add reconciliation result report

### Acceptance Criteria

* Provider file upload edilir
* Transaction matching işləyir
* Mismatch-lər görünür
* Manual review üçün status saxlanır

---

## EPIC 45: File Storage

### Tasks

* Create files table
* Add file storage abstraction
* Support local storage for dev
* Support S3/MinIO-compatible storage for prod
* Store reconciliation files
* Store settlement exports
* Store dispute evidence files
* Store checksum
* Store uploaded_by

### Acceptance Criteria

* Fayllar DB-də blob kimi saxlanmır
* File metadata DB-də saxlanır
* Storage provider dəyişilə bilir
* File checksum saxlanır

---

# VERSION 4 — Risk, Compliance, Reports, Observability

## V4 Goal

V4 platformanı production-grade operational system səviyyəsinə gətirir. Burada risk/fraud, chargeback/disputes, reports, monitoring, compliance readiness və data privacy gücləndirilir.

---

## EPIC 46: Risk / Fraud Layer

### Tasks

* Create risk_rules table
* Create risk_checks table
* Create blocked_emails table
* Create blocked_countries table
* Create blocked_bins/cards token table if allowed
* Create velocity_limits table
* Check payment amount risk
* Check customer email risk
* Check country risk
* Check attempt frequency
* Return risk decision

### Risk Decisions

* ALLOW
* REVIEW
* REQUIRE_3DS
* BLOCK

### Acceptance Criteria

* Risk check payment create flow-a qoşulur
* Blocked email payment yarada bilmir
* High velocity attempts aşkar olunur
* Risk decision payment-də saxlanır

---

## EPIC 47: Rate Limiting

### Tasks

* Add rate limiting infrastructure
* Rate limit by API key
* Rate limit by IP
* Rate limit login attempts
* Rate limit 2FA attempts
* Rate limit checkout create
* Return standard 429 error

### Acceptance Criteria

* API abuse qarşısı alınır
* Brute-force login/2FA məhdudlaşır
* Merchant API həddən artıq yüklənmir
* Rate limit-lər configurable-dır

---

## EPIC 48: Chargebacks / Disputes

### Tasks

* Create disputes table
* Create dispute_events table
* Create dispute_evidence_files table
* Receive provider dispute event
* Link dispute to payment
* Track dispute status
* Upload evidence files
* Add admin dispute detail page

### Dispute Statuses

* OPEN
* EVIDENCE_REQUIRED
* UNDER_REVIEW
* WON
* LOST
* CLOSED

### Acceptance Criteria

* Chargeback/dispute payment-ə bağlanır
* Evidence faylları əlavə olunur
* Dispute status history saxlanır
* Admin dispute-ları görə bilir

---

## EPIC 49: Admin Reports

### Tasks

* Payment report
* Payment attempts report
* Provider success rate report
* Terminal success rate report
* Merchant volume report
* Failed payments report
* Refund report
* Withdrawal report
* Settlement report
* Reconciliation mismatch report
* Export CSV/XLSX

### Acceptance Criteria

* Admin əsas əməliyyat göstəricilərini görə bilir
* Report-lar filter-lənir
* Export mümkündür
* Report query-lər performanslıdır

---

## EPIC 50: Observability / Monitoring

### Tasks

* Add structured logging
* Add correlation_id
* Add request_id
* Add payment_id to logs
* Add provider response time metrics
* Add payment success/failure metrics
* Add webhook delivery metrics
* Add health checks
* Add provider availability check
* Add dashboard metrics endpoint

### Acceptance Criteria

* Payment problemində trace etmək mümkündür
* Hər request correlation_id ilə izlənir
* Provider fail rate görünür
* Webhook retry/failure görünür

---

## EPIC 51: Notification System

### Tasks

* Create notifications table
* Add admin notification events
* Provider down alert
* High decline rate alert
* Webhook failed alert
* Settlement completed alert
* Reconciliation mismatch alert
* Optional email notification
* Optional UI notification center

### Acceptance Criteria

* Critical operational hadisələr adminə görünür
* Notification-lar oxunmuş/oxunmamış status saxlayır
* Alert-lər audit və monitoring ilə əlaqəlidir

---

## EPIC 52: PII Masking / Data Privacy

### Tasks

* Identify sensitive fields
* Encrypt sensitive customer data where needed
* Mask customer email
* Mask phone
* Mask document numbers
* Mask card-related tokens if any
* Add access audit for sensitive data
* Add data retention policy
* Add delete/anonymize strategy

### Acceptance Criteria

* Customer sensitive data UI-da tam açıq görünmür
* Sensitive data access audit olunur
* Retention policy müəyyən olunub
* Compliance risk azalır

---

## EPIC 53: Compliance Readiness

### Tasks

* Define PCI scope
* Decide whether card data is accepted
* Disable direct card data by default
* Document encryption strategy
* Document secret rotation strategy
* Document access control
* Document audit logs
* Document data retention
* Document incident response basics

### Acceptance Criteria

* Card data ilə bağlı risk aydındır
* Accept Card Data default false qalır
* Compliance sənədləri hazırlanır
* Sensitive config-lər hardcoded deyil

---

## EPIC 54: CI/CD Pipeline

### Tasks

* Add backend CI build
* Add backend test pipeline
* Add Docker image build
* Add frontend CI build
* Add frontend lint/test pipeline
* Add deployment workflow
* Add environment-specific deployment
* Add migration execution strategy

### Acceptance Criteria

* Main branch build olunmadan deploy edilmir
* Test fail olarsa pipeline dayanır
* Docker images versionlanır
* Deployment manual addımlardan az asılıdır

---

## EPIC 55: Admin Dashboard Advanced UI

### Tasks

* Payment list page
* Payment detail page
* Attempt timeline
* Provider webhook event view
* Merchant webhook delivery view
* Refund management page
* Settlement page
* Reconciliation page
* Reports page
* Risk rules page
* Dispute management page
* Notification center

### Acceptance Criteria

* Admin real payment operation-u UI-dan izləyə bilir
* Payment detail-də attempt, webhook, fee, ledger görünür
* Settlement və reconciliation UI-dan idarə olunur
* Reports export edilə bilir

---

# Final Version Scope Summary

## V1 — Admin Backoffice Configuration

V1-də əsas məqsəd platformanın idarəetmə və configuration hissəsini qurmaqdır.

### Includes

* Auth + 2FA
* Super Admin
* Merchant / Provider
* PSP Terminal
* Shop
* Processing Settings
* Checkout Settings
* Connectors
* Connector Filters
* Checkout Options
* API Keys
* Audit Logs
* Swagger
* Validation
* Docker
* Deployment preparation
* Admin Dashboard UI basic

### Does Not Include

* Real payment execution
* Provider adapter
* Public checkout payment processing
* Refund
* Settlement
* Reconciliation

---

## V2 — Payment Processing & Checkout

V2 real payment flow üçündür.

### Includes

* Merchant API authentication
* Idempotency
* Payment create API
* Payment state machine
* Payment attempts
* Routing engine
* Provider adapter architecture
* Provider credentials
* Cascade execution
* Public checkout page
* Checkout session security

---

## V3 — Operations & Accounting

V3 real production operation üçündür.

### Includes

* Provider webhook receiver
* Merchant webhook delivery
* Background jobs
* Refund processing
* Withdrawal processing
* Fee/commission engine
* Ledger/balance accounting
* Settlement
* Reconciliation
* File storage

---

## V4 — Risk, Compliance, Reporting

V4 platformanı daha ciddi production/compliance səviyyəsinə gətirir.

### Includes

* Risk/fraud layer
* Rate limiting
* Chargebacks/disputes
* Admin reports
* Observability
* Notification system
* PII masking
* Compliance readiness
* CI/CD
* Advanced Admin Dashboard

---

# Development Priority

Tövsiyə olunan real icra sırası:

1. V1 tamamlanmalıdır
2. V1 deploy olunmalıdır
3. Admin Dashboard ilə configuration idarə olunmalıdır
4. Sonra V2 payment processing başlanmalıdır
5. Payment flow stabil olduqdan sonra V3 webhooks/refunds/settlement əlavə olunmalıdır
6. Real transaction data yığıldıqdan sonra V4 reports/risk/compliance əlavə olunmalıdır

---

# Critical Architecture Rules

## Rule 1: Payment ilə Order qarışdırılmamalıdır

Merchant order id sadəcə external reference-dir. Platformanın öz payment id-si ayrı olmalıdır.

## Rule 2: Payment Attempt mütləq ayrıca olmalıdır

Cascade varsa, bir payment-in bir neçə provider attempt-i ola bilər.

## Rule 3: Secret plain text saxlanmamalıdır

API Secret hash saxlanmalıdır. Signing key və provider credentials encrypted saxlanmalıdır.

## Rule 4: Money movement append-only olmalıdır

Ledger entry edit olunmamalıdır. Correction yeni entry ilə edilməlidir.

## Rule 5: Webhook-lar idempotent olmalıdır

Provider eyni webhook-u bir neçə dəfə göndərə bilər. Platforma bunu təhlükəsiz idarə etməlidir.

## Rule 6: Checkout və Backoffice ayrılmalıdır

Admin Dashboard daxili idarəetmə üçündür. Public Checkout customer-facing hissədir.

## Rule 7: V1-də card data qəbul edilməməlidir

Accept Card Data default false olmalıdır. Direct card data qəbul etmək PCI scope-u ağırlaşdırır.

---

# Recommended Repository Structure

## Backend Repo

```text
payment-orchestration-api
```

### Main Modules

```text
auth
users
business-entities
merchants
providers
terminals
shops
connectors
checkout
api-keys
payments
routing
provider-adapters
webhooks
refunds
withdrawals
settlements
reconciliation
ledger
risk
reports
audit
common
security
```

## Frontend Repo

```text
payment-orchestration-dashboard
```

### Main Modules

```text
auth
business-entities
terminals
shops
connectors
checkout-options
api-keys
payments
refunds
settlements
reconciliation
reports
audit-logs
settings
```

---

# Definition of Done

Hər EPIC yalnız aşağıdakı şərtlər tamam olanda bitmiş sayılır:

* Database migration yazılıb
* Entity/model yazılıb
* DTO-lar yazılıb
* Validation yazılıb
* Service logic yazılıb
* Repository/query logic yazılıb
* REST endpoint yazılıb
* Security rule tətbiq olunub
* Audit log lazımdırsa əlavə edilib
* Swagger documentation əlavə edilib
* Unit/integration test yazılıb
* Frontend API integration hazırdır
* Manual test olunub
* README və ya developer note yazılıb

---

# Final Decision

Bu roadmap tam Payment Orchestration Platform üçün ideal başlanğıc sənədidir.

Əsas tövsiyə:

V1-i tam bitirmədən V2-yə keçmək olmaz.
V2 stabil olmadan V3 settlement/reconciliation yazmaq olmaz.
Real transaction data olmadan V4 risk/reporting-i şişirtmək olmaz.

Əks halda project həddindən artıq böyüyəcək, amma heç bir hissəsi production səviyyəsində tamamlanmayacaq.
