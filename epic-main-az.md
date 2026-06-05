C:\Users\User\Desktop\Project\payment-orchestration-dashboard bu mənim frontend hissəmdir.

# Task: Payment Dashboard / Admin Backoffice birinci hissəsinin hazırlanması

## 1. Ümumi məqsəd

Ödəniş platforması üçün administrativ dashboard-un birinci hissəsini hazırlamaq lazımdır.

Layihə aşağıdakı texnologiyalar üzərində hazırlanır:

- Java 17
- Spring Boot
- PostgreSQL
- Spring Security
- JWT
- 2FA
- REST API
- Admin Dashboard UI

Birinci hissənin əsas məqsədi daxili backoffice yaratmaqdır. Bu backoffice vasitəsilə Super Admin aşağıdakı əməliyyatları edə bilməlidir:

1. Sistemə daxil olmaq.
2. 2FA yoxlamasından keçmək.
3. Merchant və ya Provider yaratmaq.
4. Provider üçün PSP Terminal yaratmaq.
5. Merchant üçün Shop yaratmaq.
6. Terminals-ları Connectors vasitəsilə Shops-a bağlamaq.
7. Checkout options sazlamalarını etmək.
8. Shop üçün API keys yaratmaq.

İstifadəçi qeydiyyatı lazım deyil. İstifadəçilər yalnız sistem daxilindən manual şəkildə və ya seed data vasitəsilə yaradılır.

---

## 2. Auth / Login / Super Admin

### 2.1. Tələblər

Sistemdə əvvəlcədən yaradılmış Super Admin olmalıdır.

UI/API vasitəsilə qeydiyyat tələb olunmur.

Super Admin aşağıdakıları edə bilməlidir:

- email/login və password ilə daxil olmaq;
- 2FA yoxlamasından keçmək;
- access token almaq;
- dashboard-da işləmək;
- token müddəti bitdikdən sonra yenidən login olmaq.

### 2.2. Token expiration

Access token-in etibarlılıq müddəti dəqiq 1 saat olmalıdır.

1 saat bitdikdən sonra istifadəçi yenidən login və 2FA prosesindən keçməlidir.

Birinci versiyada refresh token istifadə edilməməlidir.

Bu tələb təhlükəsizlik baxımından vacibdir.

### 2.3. Login flow

Avtorizasiya axışı:

1. Super Admin login/email və password daxil edir.
2. Backend credentials məlumatlarını yoxlayır.
3. Credentials düzgündürsə, backend 2FA tələb edir.
4. Super Admin 2FA code daxil edir.
5. 2FA code düzgündürsə, backend JWT access token qaytarır.
6. JWT 1 saat etibarlı olur.
7. Müddət bitdikdən sonra token etibarsız olur.
8. İstifadəçi yenidən login və 2FA-dan keçməlidir.

### 2.4. Roles

Birinci versiyada lazım olan rol:

- SUPER_ADMIN

Gələcəkdə genişləndirilə bilər:

- ADMIN

---

## 3. Merchant / Provider yaradılması

### 3.1. Ümumi məntiq

Sistemdə business entity yaratmaq üçün vahid forma olmalıdır.

Yaradılarkən istifadəçi checkbox/type ilə seçim edir:

- Merchant
- Provider

Eyni forma həm Merchant, həm də Provider üçün istifadə olunur.

### 3.2. Fields

Yaratma forması aşağıdakı sahələri ehtiva etməlidir:

- Name
- Registration Flow
- Registration Date
- Registry Name
- Business Email
- Registered Address
- Registered Country
- Base Currency
- Entity Type: Merchant / Provider

### 3.3. Required fields

Məcburi sahələr:

- Name
- Registry Name
- Registration Flow
- Entity Type

Bu sahələrdən biri doldurulmayıbsa, entity yaradılmamalıdır.

### 3.4. Entity types

Merchant seçilərsə:

- qeyd Merchant kimi yaradılır;
- gələcəkdə həmin Merchant üçün Shops yaratmaq olar.

Provider seçilərsə:

- qeyd Provider kimi yaradılır;
- gələcəkdə həmin Provider üçün PSP Terminals yaratmaq olar.

### 3.5. Mümkün statuslar

Merchant/Provider üçün aşağıdakı state/status-ların nəzərdə tutulması məqsədəuyğundur:

- ACTIVE
- INACTIVE
- DISABLED

---

## 4. PSP Terminal yaradılması

### 4.1. Təyinat

Terminal Provider üçün yaradılır.

Terminal sonradan Shop-a qoşula bilən konkret payment method/gateway/integration obyektidir.

### 4.2. Fields

Terminal yaratma forması aşağıdakı sahələri ehtiva etməlidir:

- State
- Provider Brand
- Name
- Provider

### 4.3. State

State aşağıdakı dəyərlərə malik olmalıdır:

- ACTIVE
- DISABLED

Bu, kritik vacibdir. Çünki gateway işləmədikdə payment method-u tez dayandırmaq mümkün olmalıdır.

Terminal DISABLED vəziyyətindədirsə, routing/cascade prosesində iştirak etməməlidir.

### 4.4. Provider selection

Provider sahəsində 3-cü bölmədə yaradılmış Providers siyahısı göstərilməlidir.

Provider olmadan Terminal yaratmaq olmaz.

### 4.5. Required fields

Məcburi sahələr:

- State
- Provider Brand
- Name
- Provider

---

## 5. Shop yaradılması

### 5.1. Təyinat

Shop Merchant üçün yaradılır.

Bir Merchant-ın bir neçə Shop-u ola bilər.

### 5.2. Fields

Shop yaratma forması aşağıdakı sahələri ehtiva etməlidir:

- Name
- Display Name
- Merchant
- Shop State
- Shop URL
- Address Country
- Return URL
- Webhook URL
- Signing Key

### 5.3. Merchant selection

Merchant sahəsində 3-cü bölmədə yaradılmış Merchants siyahısı göstərilməlidir.

Merchant olmadan Shop yaratmaq olmaz.

### 5.4. Shop State

Shop State aşağıdakı dəyərlərə malik olmalıdır:

- ACTIVE
- INACTIVE

Shop INACTIVE vəziyyətindədirsə, onun üzrə ödənişlər emal edilməməlidir.

### 5.5. Signing Key

Formada aşağıdakı düymə olmalıdır:

- Generate Signing Key

Düyməyə klik edildikdə sistem Shop üçün signing key generasiya edir.

Signing key request/callback/webhook imzalamaq üçün istifadə olunur.

### 5.6. Edit Shop

Shop səhifəsinin yuxarı küncündə aşağıdakı düymə olmalıdır:

- Edit

Edit vasitəsilə Shop sazlamalarını dəyişmək mümkün olmalıdır.

---

## 6. Shop Processing Settings

Shop daxilində aşağıdakı section olmalıdır:

**Processing Settings**

Sahələr/sazlamalar:

- Accept Card Data
- Terminal Via API
- Terminal Amount Via API

### 6.1. Accept Card Data

Aktivdirsə, sistem API vasitəsilə card data qəbul edə bilər.

Deaktivdirsə, card data birbaşa qəbul edilmir və checkout/redirect flow istifadə olunmalıdır.

### 6.2. Terminal Via API

Aktivdirsə, Merchant API vasitəsilə terminal identifier göndərə bilər.

Deaktivdirsə, terminal sistem tərəfindən routing/cascade vasitəsilə seçilir.

### 6.3. Terminal Amount Via API

Aktivdirsə, amount terminal/API logic-dən asılı ola bilər.

Deaktivdirsə, payment request-dən gələn standart amount istifadə olunur.

---

## 7. Shop Connectors

### 7.1. Təyinat

Shop daxilində aşağıdakı section olmalıdır:

- Connectors

Connectors Shop-a qoşulmuş terminallardır.

Bir Shop-un bir neçə Connector/Terminal-ı ola bilər.

Bu, cascading və routing üçün lazımdır.

Əlaqə:

```text
Merchant → Shop → Connectors → Terminal → Provider
```

### 7.2. Create Connector

Connectors section-da aşağıdakı düymə olmalıdır:

- Create

Connector yaradılarkən istifadəçi PSP Terminals siyahısından Terminal seçir.

### 7.3. Connector fields

Connector yaratma forması aşağıdakı sahələri ehtiva etməlidir:

- Payment Method
- Terminal
- Priority
- Weight
- Terminal Currency
- DP Min Commission
- DP Commission %
- WD Min Commission
- WD Commission %

### 7.4. Terminal selection

Terminal sahəsində PSP Terminals bölməsində yaradılmış terminalların siyahısı gəlməlidir.

Terminal olmadan Connector yaratmaq olmaz.

### 7.5. Priority

Priority routing/cascade sırasını müəyyən etmək üçün istifadə olunur.

Nümunə:

- Priority 1 — əsas terminal
- Priority 2 — fallback terminal
- Priority 3 — ehtiyat terminal

### 7.6. Weight

Weight eyni priority level daxilində faizlə paylama üçün istifadə olunur.

Nümunə:

- Terminal A: priority 1, weight 70
- Terminal B: priority 1, weight 30

Bu halda sistem ödənişləri 70/30 nisbətində bölüşdürür.

Bu mexanizmin dəqiq işləmə qaydası sonradan routing logic hissəsində izah edilməlidir.

### 7.7. Connector filters

Connector üçün aşağıdakı filter-lər mövcud olmalıdır:

- Amount
- Payment Type
- Customer Country
- Currency
- IP Version
- IP Country
- Emails Whitelist
- Emails Blacklist
- Routing Group(s)

### 7.8. Filter logic

Connector yalnız payment request onun filter-lərinə uyğun olduqda routing prosesində iştirak etməlidir.

Nümunələr:

- Amount min amount-dan kiçikdirsə, connector uyğun deyil.
- Currency uyğun gəlmirsə, connector uyğun deyil.
- Customer country icazəli deyilsə, connector uyğun deyil.
- Email blacklist-dədirsə, connector uyğun deyil.
- Routing group verilibsə, payment həmin routing group-a uyğun olmalıdır.

---

## 8. Checkout Options

### 8.1. Təyinat

Checkout Options section-u hazırlanmalıdır.

Checkout Options platformanın öz checkout page-ni sazlamaq üçün istifadə olunur.

Merchant sizin API vasitəsilə payment yaratdıqda customer sizin checkout page-ə yönləndirilə bilər. Daha sonra ödəniş qoşulmuş connectors/providers vasitəsilə göndərilir.

### 8.2. Checkout Option fields

Checkout Option yaratma forması aşağıdakı sahələri ehtiva etməlidir:

- Payment Method
- Payment Type
- Currency
- State
- Sort Order
- Min Amount
- Max Amount
- Predefined Amount 1
- Predefined Amount 2
- Predefined Amount 3
- Default Amount
- Customer Country
- Routing Group
- Additional Fields
- Footer Text
- Exit Iframe
- Custom Name
- Connector

### 8.3. Payment Type

Birinci versiyada mütləq dəstəklənməlidir:

- Deposit

Gələcəkdə əlavə etmək olar:

- Withdrawal
- Refund

### 8.4. State

State aşağıdakı dəyərlərə malik olmalıdır:

- ENABLED
- DISABLED

Checkout Option DISABLED vəziyyətindədirsə, checkout page-də görünməməlidir.

### 8.6. Amount settings

Sahələr:

- Min Amount
- Max Amount
- Predefined Amount 1
- Predefined Amount 2
- Predefined Amount 3
- Default Amount

Bu sahələr checkout page-də məbləğin göstərilməsi və validasiyası üçün istifadə olunur.

### 8.7. Additional Fields

Checkout Option daxilində checkout page-də göstəriləcək/tələb olunacaq əlavə sahələri seçmək imkanı olmalıdır.

Mövcud additional fields siyahısı:

- Customer Citizenship Country
- Customer First Name
- Customer Last Name
- Customer Date of Birth
- Customer Email
- Customer Phone
- Customer Account Number
- Billing Country
- Billing Address Line 1
- Billing Address Line 2
- Billing City
- Billing Postal Code
- Billing State
- Billing State Code CA
- Billing State Code US
- Document Number BR_CPF
- Document Number MX_CURP
- Document Number VN_TIN
- Optional PIN

### 8.8. Connector

Checkout Option Connector ilə əlaqələndirilə bilər.

Bu, konkret checkout payment method-un ödənişi konkret connector/terminal-a yönləndirməsi üçün lazımdır.

### 8.9. Checkout Settings

Checkout Options / Checkout Settings daxilində əlavə olaraq aşağıdakı sazlamalar hazırlanmalıdır:

- Exit Iframe
- Back to Shop Button
- Cancel Button
- Show Logo
- Show Shop Info
- Show Decline Reason
- Show Creation Date
- Skip Checkout Page
- Customer Cards
- Customer Profile
- Use JWT
- Pre-fill Checkout Fields
- Checkout Timeout Minutes
- In Progress Timeout Sec
- Cascading Confirmation Timeout Sec
- Result Page Redirect Timeout Sec
- Checkout URL
- Checkout Theme Code

### 8.10. Checkout Settings field description

#### Exit Iframe

Boolean setting.

Aktivdirsə, checkout page iframe-dən çıxıb əsas browser pəncərəsində açıla bilməlidir.

#### Back to Shop Button

Boolean setting.

Aktivdirsə, checkout page-də Back to Shop düyməsi görünməlidir.

Düymə istifadəçini return URL və ya shop URL-ə aparmalıdır.

#### Cancel Button

Boolean setting.

Aktivdirsə, checkout page-də Cancel düyməsi görünməlidir.

Klik edildikdə payment ləğv edilməli və ya payment processing hissəsində reallaşdırılacaq uyğun cancel flow-a keçirilməlidir.

#### Show Logo

Boolean setting.

Aktivdirsə, checkout page-də shop/merchant logosu göstərilməlidir.

#### Show Shop Info

Boolean setting.

Aktivdirsə, checkout page-də shop haqqında məlumat göstərilməlidir.

Məsələn:

- display name
- shop URL
- merchant name

#### Show Decline Reason

Boolean setting.

Aktivdirsə, result page-də decline reason customer-a göstərilə bilər.

Deaktivdirsə, decline reason checkout/result page-də göstərilməməlidir.

#### Show Creation Date

Boolean setting.

Aktivdirsə, checkout/result page-də payment-in yaradılma tarixi göstərilməlidir.

#### Skip Checkout Page

Boolean setting.

Aktivdirsə və texniki olaraq mümkündürsə, sistem aralıq checkout page-i keçməli və customer-i birbaşa provider/payment flow-a yönləndirməlidir.

#### Customer Cards

Boolean setting.

Aktivdirsə, checkout customer-in saxlanmış kartlarını göstərə və ya istifadə edə bilər.

Birinci versiyada card storage tam reallaşdırılmadan yalnız sahə hazırlana bilər.

#### Customer Profile

Boolean setting.

Aktivdirsə, checkout customer profile data-dan istifadə edə bilər.

Birinci versiyada tam customer profile reallaşdırılmadan yalnız sahə hazırlana bilər.

#### Use JWT

Boolean setting.

Aktivdirsə, checkout session checkout flow-u qorumaq üçün JWT istifadə etməlidir.

#### Pre-fill Checkout Fields

Boolean setting.

Aktivdirsə, create payment request-dən gələn məlumatlarla checkout fields avtomatik doldurulmalıdır.

Məsələn:

- customer first name
- customer last name
- customer email
- customer phone
- billing country
- billing address

#### Checkout Timeout Minutes

Integer setting.

Checkout page/session-un dəqiqə ilə yaşama müddəti.

Timeout bitdikdən sonra checkout session expired sayılmalıdır.

#### In Progress Timeout Sec

Integer setting.

IN_PROGRESS statusu üçün saniyə ilə timeout.

Payment çox uzun müddət IN_PROGRESS qalarsa, gələcəkdə sistem bunu timeout logic vasitəsilə emal etməlidir.

#### Cascading Confirmation Timeout Sec

Integer setting.

Cascade/fallback confirmation zamanı nəticəni gözləmə müddəti, saniyə ilə.

Gələcək cascading logic üçün istifadə olunur.

#### Result Page Redirect Timeout Sec

Integer setting.

Result page-dən customer-in return URL/shop URL-ə avtomatik redirect olunmasına qədər gözləmə müddəti, saniyə ilə.

#### Checkout URL

String setting.

Bu Shop/Checkout Option üzrə payment-lər üçün istifadə ediləcək checkout page URL-i.

Nümunə:

```text
https://checkout.yourdomain.com/pay/{paymentId}
```

#### Checkout Theme Code

String setting.

Checkout page görünüşünün fərdiləşdirilməsi üçün theme code.

Nümunə:

- default
- dark
- light
- goldbet_theme
- merchant_custom_theme

### 8.11. Default values

Checkout Settings üçün aşağıdakı default values nəzərdə tutulmalıdır:

- Exit Iframe: false
- Back to Shop Button: true
- Cancel Button: true
- Show Logo: true
- Show Shop Info: true
- Show Decline Reason: false
- Show Creation Date: true
- Skip Checkout Page: false
- Customer Cards: false
- Customer Profile: false
- Use JWT: true
- Pre-fill Checkout Fields: true
- Checkout Timeout Minutes: 30
- In Progress Timeout Sec: 300
- Cascading Confirmation Timeout Sec: 30
- Result Page Redirect Timeout Sec: 5
- Checkout URL: empty/null
- Checkout Theme Code: default

---

## 9. API Keys

### 9.1. Təyinat

Shop daxilində aşağıdakı section olmalıdır:

- API Keys

Bu section vasitəsilə Super Admin Shop üçün API keys yarada bilər.

Bu API keys merchant/client-ə sizin API ilə işləmək üçün veriləcək.

### 9.2. Create API Key

Aşağıdakı düymə olmalıdır:

- Create API Key

API key yaradılarkən sistem aşağıdakıları generasiya etməlidir:

- Public API Key
- Secret Key

### 9.3. One-time secret view

Secret Key istifadəçiyə yalnız bir dəfə — yaradıldıqdan dərhal sonra göstərilə bilər.

Modal/pəncərə bağlandıqdan sonra secret key artıq tam formada göstərilməməlidir.

Sonradan UI-da yalnız secret key-in son simvolları göstərilməli, qalan hissə ulduzlarla gizlədilməlidir.

Nümunə:

Original:

```text
1234567890abcdef
```

Creation modal bağlandıqdan sonra display:

```text
************cdef
```

### 9.4. API Key status

API Key aşağıdakı statuslara malik olmalıdır:

- ACTIVE
- DISABLED

API Key DISABLED vəziyyətindədirsə, onunla gələn request-lər qəbul edilməməlidir.

### 9.5. API Key security

Secret Key bazada açıq formada saxlanmamalıdır.

Hash və ya encrypted value saxlanmalıdır.

Tövsiyə olunan yanaşma:

- Public API Key açıq formada saxlanır.
- Secret Key yalnız bir dəfə göstərilir.
- Bazada Secret Key-in hash-i saxlanılır.
- Signature/API authentication yoxlaması üçün hash validation istifadə olunur.

---

## 10. Main entity relationships

Aşağıdakı əlaqələr reallaşdırılmalıdır:

- Provider → PSP Terminal
- Merchant → Shop
- Shop → Connector
- Connector → Terminal
- Terminal → Provider
- Shop → API Keys
- Shop → Checkout Options
- Shop → Processing Settings

Əsas sxem:

```text
Merchant
→ Shop
→ Connector
→ Terminal
→ Provider
```

Bir Merchant-ın çox Shop-u ola bilər.

Bir Provider-in çox Terminal-ı ola bilər.

Bir Shop-un çox Connector-u ola bilər.

Bir Connector bir Terminal ilə əlaqəlidir.

Bir Terminal bir Provider-ə məxsusdur.

---

## 11. Routing / Cascade readiness

Birinci hissədə tam payment processing reallaşdırmaq məcburi deyil, amma struktur routing/cascade üçün hazır olmalıdır.

Mütləq nəzərdə tutulmalı sahələr:

- priority
- weight
- terminal state
- connector filters
- connector currency
- payment method
- payment type
- routing group

Gələcəkdə payment service connector-u bu məntiq əsasında seçəcək.

---

## 12. Backend modules

Tövsiyə olunan backend strukturu:

- auth
- users
- merchants
- providers
- terminals
- shops
- shop-processing-settings
- connectors
- checkout-options
- api-keys
- audit-logs

---

## 13. Database tables

Aşağıdakı cədvəllər yaradılmalıdır:

- admin_users
- admin_user_2fa
- business_entities
- providers
- merchants
- psp_terminals
- shops
- shop_processing_settings
- shop_connectors
- connector_filters
- checkout_options
- checkout_option_additional_fields
- shop_api_keys
- audit_logs

---

## 14. Security requirements

1. Bütün admin endpoint-lər yalnız avtorizasiya olunmuş SUPER_ADMIN üçün əlçatan olmalıdır.
2. JWT token expiration: 1 hour.
3. Token expiration-dan sonra istifadəçi yenidən login və 2FA-dan keçməlidir.
4. API secret keys yalnız bir dəfə göstərilməlidir.
5. Secret keys bazada plain text saxlanmamalıdır.
6. Provider credentials gələcəkdə encrypted saxlanmalıdır.
7. Bütün vacib əməliyyatlar audit_logs cədvəlinə yazılmalıdır:

   - create merchant
   - create provider
   - create terminal
   - disable terminal
   - create shop
   - edit shop
   - create connector
   - disable connector
   - create api key
   - disable api key
   - generate signing key
