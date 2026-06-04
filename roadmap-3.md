Goal

Platformanın kim üçün və hansı problemi həll etdiyini konkretləşdirmək.

Sənə lazım olan cavablar
Bu sistem kim üçündür?
Merchant-lər üçün?
Payment provider-lər üçün?
Marketplace-lər üçün?
High-risk merchant-lər üçün?
Regional PSP aggregation üçün?
Acceptance Criteria
Platformanın 1 cümləlik izahı var
Target customer tipi aydındır
Rəqiblərdən fərqi yazılıb
“Niyə bunu istifadə etsinlər?” sualına cavab var
Example
Payment Orchestration Platform helps merchants connect multiple payment providers,
route transactions intelligently, reduce failed payments, and manage settlement,
refunds, webhooks, and reconciliation from one dashboard.
EPIC 72: Pricing Model
Goal

Sistemdən necə pul qazanılacağı müəyyən edilməlidir.

Possible Pricing Models
Monthly SaaS subscription
Transaction fee
Hybrid: monthly + transaction fee
Setup fee
Enterprise custom pricing
Provider integration fee
Mənim tövsiyəm

Başlanğıc üçün ən sadə model:

Base monthly fee + transaction fee

Məsələn:

Starter: $99/month + 0.20% per successful transaction
Growth: $299/month + 0.15%
Enterprise: custom
Acceptance Criteria
Pricing sadədir
Merchant üçün başa düşüləndir
Sən xərclərini hesablaya bilirsən
Settlement/reporting xərcləri nəzərə alınıb
EPIC 73: Legal Agreements
Goal

Merchant-lərlə işləmək üçün hüquqi sənədlər hazır olmalıdır.

Lazım olan sənədlər
Terms of Service
Privacy Policy
Data Processing Agreement
Merchant Agreement
Refund Policy
Acceptable Use Policy
SLA Agreement
Critical Point

Payment sahəsində “sonra yazarıq” təhlükəlidir. Xüsusilə bunlar aydın olmalıdır:

Sən payment processor-san, yoxsa orchestration layer?
Pul sənin hesabından keçir, yoxsa provider-dən?
Chargeback riskini kim daşıyır?
Settlement gecikəndə məsuliyyət kimdədir?
Merchant fraud etsə nə olur?

Əgər bu sualların cavabı yoxdursa, texniki sistem hazır olsa da biznes hazır deyil.

EPIC 74: Provider Partnership Process
Goal

Real provider-lərlə inteqrasiya üçün proses qurmaq.

Tasks
Provider contact list yaratmaq
Provider API documentation toplamaq
Sandbox access almaq
Test credentials almaq
Commercial terms öyrənmək
Settlement formatlarını almaq
Webhook documentation almaq
Production approval prosesini yazmaq
Acceptance Criteria
Ən azı 1 real provider sandbox inteqrasiyası var
Provider-in production açılış şərtləri məlumdur
Fee, settlement və chargeback qaydaları sənədləşib
Provider support contact var
EPIC 75: Merchant Integration Kit
Goal

Merchant-lər sistemə rahat qoşula bilsin.

Lazım olanlar
API documentation
Postman collection
Sample cURL requests
PHP SDK
JavaScript SDK
Java/Spring example
Webhook verification examples
Test card/test payment guide
Go-live checklist
Acceptance Criteria
Merchant developer sənə zəng etmədən test payment yarada bilir
Webhook signature verification nümunəsi var
Error code-lar izah olunub
Integration guide copy-paste səviyyəsində aydındır
EPIC 76: Demo Environment
Goal

Satış və test üçün ayrıca demo mühit olsun.

Tasks
Demo backend deploy
Demo frontend deploy
Mock provider aktiv
Seed merchants/providers/shops
Demo credentials
Demo payment scenarios
Resettable demo data
Public demo documentation
Acceptance Criteria
Potensial müştəriyə demo göstərmək olur
Real pul flow-u olmadan payment lifecycle görünür
Demo environment production data ilə qarışmır
Demo istənilən vaxt reset edilə bilir
EPIC 77: Sales & Onboarding Process
Goal

Yeni müştəri gələndə xaos olmasın.

Merchant onboarding mərhələləri
Lead
Demo
Technical review
Contract
Sandbox integration
Test payment
Webhook verification
Production approval
Go-live
Monitoring
Acceptance Criteria
Hər merchant-in onboarding statusu izlənir
Kim nə etməlidir aydındır
Go-live üçün checklist var
Merchant production-a nəzarətsiz buraxılmır
EPIC 78: SLA & Support Model
Goal

Müştəri problem yaşayanda dəstək prosesi hazır olsun.

SLA nümunəsi
SEV1 — Payment flow stopped: response within 15 min
SEV2 — Provider degraded: response within 1 hour
SEV3 — Reporting/webhook delay: response within 4 hours
SEV4 — General question: response within 1 business day
Tasks
Support email/channel
Incident severity rules
Response time policy
Escalation path
Support knowledge base
Merchant-facing status page
Acceptance Criteria
Merchant problem olanda hara yazacağını bilir
SEV1 incident-lər ayrıca idarə olunur
Support developer-dən tam asılı deyil
Status page və incident updates var
EPIC 79: Competitive Analysis
Goal

Sistem bazarda kimlərlə müqayisə olunacağını bilsin.

Araşdırılacaq kateqoriyalar
Payment orchestration platforms
PSP aggregators
Merchant acquiring platforms
Checkout providers
Fraud/risk platforms
Müqayisə meyarları
Provider routing
Cascade
Checkout customization
Refunds
Settlement
Reconciliation
Risk tools
Webhook reliability
Pricing
Regional coverage
Acceptance Criteria
Ən azı 5 rəqib analiz olunub
Güclü/zəif tərəflər yazılıb
Sənin fərqin konkret göstərilib
Roadmap real bazar ehtiyacına görə düzəldilib
EPIC 80: Investor / Partner Deck
Goal

Layihəni investor, provider və ya merchant partner-ə göstərmək üçün təqdimat hazır olsun.

Slides
Problem
Market
Solution
Product architecture
Merchant flow
Provider flow
Dashboard screenshots
Business model
Go-to-market
Security/compliance
Roadmap
Team
Ask / partnership request
Acceptance Criteria
10–12 slide-lıq qısa deck var
Texniki olmayan adam da başa düşür
Demo link əlavə olunub
Pricing və target market aydındır