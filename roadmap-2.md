C:\Users\User\Desktop\Project\payment-orchestration-dashboard bu menim front hissemdi.

Amma düzünü deyim: bu sənəd feature roadmap kimi güclüdür, amma “production-da real pul işlədəcək sistem” üçün hələ bəzi yarımçıq qalan mühüm engineering sənədləri var. Bunlar olmasa project işləyər, amma problem çıxanda debug, audit, rollback, dispute və support çətin olacaq.

Aşağıdakıları sənə həmin üslubda əlavə kimi verirəm.

ADDITIONAL PRODUCTION HARDENING ROADMAP
EPIC 56: Environment & Configuration Governance
Goal

Bütün environment-lərdə config-lərin qarışmaması, secret-lərin hardcoded olmaması və sandbox/prod davranışının aydın ayrılması.

Tasks
Define environment list: local, dev, staging, production
Create configuration matrix
Separate sandbox provider credentials from production credentials
Add required environment variable validation on startup
Add startup failure if critical secrets are missing
Add config documentation
Add safe default values for local only
Prevent production from running with local/test secrets
Acceptance Criteria
Production app local secret-lə açılmır
Missing secret varsa app startup-da fail olur
Sandbox və production provider config-ləri qarışmır
Developer hansı env variable-ın nə üçün lazım olduğunu bilir
Notes

Bu hissə çox vaxt yazılmır, sonra production-da ən pis bug-lar buradan çıxır. Payment sistemində “default config işləsin” yanaşması təhlükəlidir.

EPIC 57: Permission & Role Matrix
Goal

Admin paneldə hər adminin hər şeyi görməməsi və dəyişməməsi.

Roles
SUPER_ADMIN
OPERATIONS_ADMIN
FINANCE_ADMIN
SUPPORT_ADMIN
RISK_ADMIN
READ_ONLY_ADMIN
Tasks
Create roles table
Create permissions table
Create role_permissions table
Assign permissions to admin users
Protect endpoints by permission
Add frontend permission-based menu rendering
Add permission matrix document
Add audit log for permission changes
Example Permissions
merchant.create
merchant.view
provider.create
provider.view
payment.view
payment.refund
settlement.confirm
settlement.export
risk.rule.update
admin.user.manage
Acceptance Criteria
Support admin refund edə bilmir
Finance admin settlement görə və təsdiqləyə bilir
Read-only admin heç nə dəyişə bilmir
Frontend menyuda icazəsi olmayan section görünmür
Backend frontend-ə güvənmir, permission yoxlamanı özü edir
Critical Rule

Frontend permission sadəcə UI üçündür. Real qoruma backend-də olmalıdır.

EPIC 58: Admin User Management
Goal

Super Admin digər adminləri yarada, deaktiv edə və rol verə bilsin.

Tasks
Create admin user list API
Create admin user detail API
Create admin user invite/create API
Implement admin user disable API
Implement password reset flow
Implement 2FA reset flow
Implement role assignment
Add audit log for admin user actions
Prevent disabling last Super Admin
Endpoints
POST  /api/admin/users
GET   /api/admin/users
GET   /api/admin/users/{id}
PATCH /api/admin/users/{id}/disable
PATCH /api/admin/users/{id}/roles
POST  /api/admin/users/{id}/reset-2fa
Acceptance Criteria
Super Admin yeni admin yarada bilir
Sonuncu Super Admin disable edilə bilmir
Role dəyişiklikləri audit olunur
Disabled admin login edə bilmir
2FA reset manual və auditli işləyir
EPIC 59: Payment Error Code Standardization
Goal

Provider-lərin fərqli error-larını platformanın standart error code sisteminə çevirmək.

Tasks
Define internal payment error codes
Map provider-specific errors to internal codes
Separate retryable and non-retryable errors
Store provider raw error
Store normalized internal error
Show safe error to merchant/customer
Hide provider internal technical messages from public checkout
Example Internal Codes
INSUFFICIENT_FUNDS
CARD_DECLINED
INVALID_CARD
PROVIDER_TIMEOUT
PROVIDER_UNAVAILABLE
FRAUD_SUSPECTED
LIMIT_EXCEEDED
INVALID_CUSTOMER_DATA
UNKNOWN_PROVIDER_ERROR
Acceptance Criteria
Provider A və Provider B fərqli mesaj versə də internal status eynidir
Cascade yalnız retryable error-larda davam edir
Customer-a texniki provider error göstərilmir
Admin raw provider response-u görə bilir
Merchant webhook normalized error code alır
Critical Rule

Provider mesajını olduğu kimi customer-a göstərmək olmaz. Həm security, həm UX baxımından pisdir.

EPIC 60: Retry Policy & Timeout Matrix
Goal

Payment, webhook, refund və provider call-lar üçün retry və timeout qaydalarının standartlaşdırılması.

Tasks
Define provider connection timeout
Define provider read timeout
Define checkout confirmation timeout
Define webhook retry intervals
Define refund retry policy
Define retryable error list
Add retry policy config table or config file
Add exponential backoff for webhook delivery
Add max retry count
Example Policy
Provider create payment timeout: 10 sec
Provider status check timeout: 10 sec
Merchant webhook retry: 1m, 5m, 15m, 1h, 6h
Max webhook retry: 5
Refund retry: manual after provider failure
Acceptance Criteria
Timeout-lar hardcoded deyil
Retry sonsuz getmir
Non-retryable decline cascade yaratmır
Webhook retry-lar loglanır
Admin failed webhook-u manual resend edə bilir
EPIC 61: Manual Operations Panel
Goal

Problemli payment-ləri admin paneldən təhlükəsiz idarə etmək.

Tasks
Add stuck payments page
Add failed webhook page
Add payment manual status review page
Add manual webhook resend
Add manual provider status refresh
Add manual reconciliation match
Add manual refund review
Add operation note field
Add dual-control requirement for critical actions if needed
Acceptance Criteria
Admin stuck payment-ləri görə bilir
Admin provider-dən status refresh edə bilir
Manual müdaxilə audit olunur
Manual status change yalnız icazəli role ilə mümkündür
Pul hərəkətinə təsir edən manual əməliyyatlar ledger qaydasını pozmur
Critical Rule

Manual əməliyyat lazımdır, amma sərbəst “status update” təhlükəlidir. Hər manual action ayrıca event kimi saxlanmalıdır.

EPIC 62: Support & Investigation View
Goal

Support komandası payment problemini developer çağırmadan analiz edə bilsin.

Tasks
Create payment investigation screen
Show payment timeline
Show attempts
Show provider request/response summary
Show webhook delivery status
Show customer-safe details
Show merchant order id
Show correlation id
Show audit events
Add copyable IDs for support
Acceptance Criteria
Support payment ID ilə bütün hadisələri görə bilir
Provider raw sensitive data maskalanır
Timeline hadisələri ardıcıl göstərir
Correlation ID ilə log tapmaq mümkündür
Support admin pul dəyişən action edə bilmir
EPIC 63: Data Retention & Archiving
Goal

Payment və audit data-larını limitsiz böyütməmək, amma qanuni və audit ehtiyaclarını qorumaq.

Tasks
Define retention policy per table
Archive old provider webhook raw payloads
Archive old merchant webhook responses
Define audit log retention
Define customer PII retention
Add anonymization job
Add archived data access rule
Add storage cost estimation
Example Retention
Payment records: 5 years
Audit logs: 5 years
Webhook raw payload: 12 months
Customer PII: minimum required period
Checkout sessions: 90 days
Idempotency keys: 24–72 hours
Acceptance Criteria
Böyük cədvəllər nəzarətsiz şişmir
Audit üçün lazım olan data qalır
PII lazımsız saxlanmır
Archive prosesi payment logic-i pozmur
EPIC 64: Database Performance & Partitioning
Goal

Payment, payment_events, webhook_events kimi böyüyən cədvəllərin performansını qorumaq.

Tasks
Identify high-growth tables
Add proper indexes
Add composite indexes for reports
Add created_at-based partitioning plan
Add query performance review
Add slow query logging
Add migration strategy for large tables
Add pagination hard limits
High-Growth Tables
payments
payment_attempts
payment_events
provider_webhook_events
merchant_webhook_events
ledger_entries
audit_logs
Acceptance Criteria
Payment list API böyük datada yavaşlamır
Report query-lər index istifadə edir
Unbounded query yoxdur
Pagination məcburidir
Böyük table migration-ları riskli şəkildə yazılmır
EPIC 65: Backup & Restore Strategy
Goal

Database və file storage itkisində sistemi bərpa etmək.

Tasks
Define PostgreSQL backup frequency
Define backup retention
Define restore procedure
Test restore on staging
Backup encryption
Backup access control
Add file storage backup strategy
Document disaster recovery steps
Acceptance Criteria
Backup var deməklə kifayətlənmir, restore test olunub
Restore addımları sənəddə var
Production secret-lər backup-da açıq saxlanmır
File storage və DB uyğun vəziyyətə gətirilə bilir
Critical Rule

Test olunmamış backup backup deyil. Sadəcə ümid etməkdir.

EPIC 66: Incident Response Runbook
Goal

Provider down, webhook storm, DB problem, yanlış settlement kimi hadisələrdə nə ediləcəyi əvvəlcədən yazılsın.

Tasks
Create provider down runbook
Create database outage runbook
Create webhook failure runbook
Create payment stuck runbook
Create settlement mismatch runbook
Create fraud spike runbook
Define severity levels
Define escalation contacts
Define rollback procedure
Define communication template
Severity Levels
SEV1 — Real money flow stopped
SEV2 — One provider unavailable
SEV3 — Delayed webhook/settlement
SEV4 — Non-critical admin UI issue
Acceptance Criteria
Problem çıxanda developer nə edəcəyini bilir
Operations komandası nəyi yoxlamalı olduğunu bilir
SEV1/SEV2 fərqi aydındır
Manual müdaxilə qaydası sənədlidir
EPIC 67: Provider Onboarding Checklist
Goal

Yeni provider əlavə ediləndə eyni səhvlər təkrar olunmasın.

Tasks
Define provider technical checklist
Define credential checklist
Define webhook checklist
Define status mapping checklist
Define refund capability checklist
Define sandbox testing checklist
Define production go-live checklist
Add provider adapter template
Checklist
Provider supports payment create?
Provider supports refund?
Provider supports webhook?
Webhook signature var?
Idempotency dəstəklənir?
Sandbox var?
Status list məlumdur?
Timeout davranışı məlumdur?
Settlement file formatı var?
Acceptance Criteria
Yeni provider qoşulanda core payment logic dəyişmir
Provider adapter standart interface-i implement edir
Status mapping sənədlidir
Sandbox test case-lər keçmədən production aktiv edilmir
EPIC 68: Merchant Onboarding Flow
Goal

Merchant sistemə qoşulanda API key, webhook, checkout və test payment prosesi aydın olsun.

Tasks
Create merchant onboarding status
Add merchant technical contact fields
Add webhook URL validation
Add test payment mode
Add API key generation guide
Add merchant integration documentation
Add sample API requests
Add sample webhook verification code
Add go-live checklist
Merchant Statuses
DRAFT
CONFIGURED
TESTING
READY_FOR_PRODUCTION
LIVE
SUSPENDED
Acceptance Criteria
Merchant production-a təsadüfən keçmir
Webhook URL test edilir
Merchant test payment yarada bilir
API documentation merchant üçün oxunaqlıdır
Go-live approval prosesi var
EPIC 69: Financial Consistency Checks
Goal

Payment, fee, refund, settlement və ledger arasında uyğunsuzluqları avtomatik tapmaq.

Tasks
Add daily financial consistency job
Compare successful payments with ledger entries
Compare refunds with balance movements
Compare settlements with settled payments
Detect negative balances
Detect duplicate ledger entries
Detect unsettled old payments
Generate consistency report
Acceptance Criteria
SUCCEEDED payment ledger-siz qala bilmir
Refund balance-a təsir etmədən tamamlanmış sayılmır
Eyni payment iki dəfə settlement-ə düşmür
Uyğunsuzluqlar admin report-da görünür
Critical mismatch notification yaradır
Critical Rule

Maliyyə sistemində “status düz görünür” kifayət deyil. Ledger və settlement də uyğun olmalıdır.

EPIC 70: Release Management & Versioning
Goal

Backend, frontend, DB migration və API dəyişiklikləri idarəli şəkildə release olunsun.

Tasks
Add semantic versioning
Add release notes template
Add database migration review checklist
Add backward-compatible API change rule
Add feature flag support for risky features
Add staging validation checklist
Add rollback checklist
Add API deprecation policy
Acceptance Criteria
Production release təsadüfi olmur
DB migration rollback riski əvvəlcədən analiz edilir
Breaking API change sənədsiz edilmir
Riskli feature flag ilə açılır
Release note olmadan deploy edilmir