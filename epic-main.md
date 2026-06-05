C:\Users\User\Desktop\Project\payment-orchestration-dashboard bu menim front hissemdi.

Task: Разработка первой части Payment Dashboard / Admin Backoffice
1. Общая цель
Необходимо разработать первую часть административного dashboard для платежной платформы.
Проект разрабатывается на:
•	Java 17
•	Spring Boot
•	PostgreSQL
•	Spring Security
•	JWT
•	2FA
•	REST API
•	Admin Dashboard UI
Основная задача первой части — реализовать внутренний backoffice, через который супер-админ сможет:
1.	Авторизоваться в системе.
2.	Проходить 2FA.
3.	Создавать Merchant или Provider.
4.	Создавать PSP Terminals для Provider.
5.	Создавать Shops для Merchant.
6.	Привязывать Terminals к Shops через Connectors.
7.	Настраивать checkout options.
8.	Создавать API keys для Shop.
Регистрация пользователей не нужна. Пользователи создаются только вручную через систему или через seed-данные.
________________________________________
2. Auth / Login / Super Admin
2.1. Требования
В системе должен быть заранее создан Super Admin.
Регистрация через UI/API не требуется.
Super Admin должен иметь возможность:
•	войти по email/login и password;
•	пройти 2FA;
•	получить access token;
•	работать в dashboard;
•	после истечения токена повторно авторизоваться.
2.2. Token expiration
Access token должен быть действителен строго 1 час.
После истечения 1 часа пользователь должен заново выполнить login и 2FA.
Refresh token на первой версии не использовать.
Это требование важно для безопасности.
2.3. Login flow
Flow авторизации:
1.	Super Admin вводит login/email и password.
2.	Backend проверяет credentials.
3.	Если credentials верные, backend требует 2FA.
4.	Super Admin вводит 2FA code.
5.	Если 2FA code верный, backend выдает JWT access token.
6.	JWT действует 1 час.
7.	После expiration token становится недействительным.
8.	Пользователь должен заново пройти login и 2FA.
2.4. Roles
На первой версии нужна роль:
•	SUPER_ADMIN
В будущем можно расширить:
•	ADMIN
•	________________________________________
3. Создание Merchant / Provider
3.1. Общая логика
В системе должна быть единая форма создания business entity.
При создании пользователь выбирает checkbox/type:
•	Merchant
•	Provider
Одна и та же форма используется и для Merchant, и для Provider.
3.2. Fields
Форма создания должна содержать поля:
•	Name
•	Registration Flow
•	Registration Date
•	Registry Name
•	Business Email
•	Registered Address
•	Registered Country
•	Base Currency
•	Entity Type: Merchant / Provider
3.3. Required fields
Обязательные поля:
•	Name
•	Registry Name
•	Registration Flow
•	Entity Type
Если одно из обязательных полей не заполнено, entity не должна создаваться.
3.4. Entity types
Если выбран Merchant:
•	запись создается как Merchant;
•	в дальнейшем к Merchant можно создавать Shops.
Если выбран Provider:
•	запись создается как Provider;
•	в дальнейшем к Provider можно создавать PSP Terminals.
3.5. Возможные состояния
Для Merchant/Provider желательно предусмотреть state/status:
•	ACTIVE
•	INACTIVE
•	DISABLED
________________________________________
4. Создание PSP Terminal
4.1. Назначение
Terminal создается для Provider.
Terminal — это конкретный платежный метод/шлюз/интеграция, который потом можно подключать к Shop.
4.2. Fields
Форма создания Terminal должна содержать:
•	State
•	Provider Brand
•	Name
•	Provider
4.3. State
State должен иметь значения:
•	ACTIVE
•	DISABLED
Это критически важно, чтобы можно было быстро остановить метод, если шлюз не работает.
Если Terminal находится в DISABLED, он не должен участвовать в routing/cascade.
4.4. Provider selection
В поле Provider должен отображаться список Providers, которые были созданы в пункте 3.
Нельзя создать Terminal без Provider.
4.5. Required fields
Обязательные поля:
•	State
•	Provider Brand
•	Name
•	Provider
________________________________________
5. Создание Shop
5.1. Назначение
Shop создается для Merchant.
Один Merchant может иметь несколько Shops.
5.2. Fields
Форма создания Shop должна содержать:
•	Name
•	Display Name
•	Merchant
•	Shop State
•	Shop URL
•	Address Country
•	Return URL
•	Webhook URL
•	Signing Key
5.3. Merchant selection
В поле Merchant должен отображаться список Merchants, которые были созданы в пункте 3.
Нельзя создать Shop без Merchant.
5.4. Shop State
Shop State должен иметь значения:
•	ACTIVE
•	INACTIVE
Если Shop находится в INACTIVE, платежи по нему не должны обрабатываться.
5.5. Signing Key
В форме должна быть кнопка:
•	Generate Signing Key
При нажатии система генерирует signing key для Shop.
Signing key используется для подписи запросов/callbacks/webhooks.
5.6. Edit Shop
Внутри страницы Shop в верхнем углу должна быть кнопка:
•	Edit
Через Edit можно изменять настройки Shop.
________________________________________
6. Shop Processing Settings
Внутри Shop должна быть секция:
Processing Settings
Поля/настройки:
•	Accept Card Data
•	Terminal Via API
•	Terminal Amount Via API
6.1. Accept Card Data
Если включено, система может принимать card data через API.
Если выключено, card data не принимается напрямую и должен использоваться checkout/redirect flow.
6.2. Terminal Via API
Если включено, Merchant может передавать terminal identifier через API.
Если выключено, terminal выбирается системой через routing/cascade.
6.3. Terminal Amount Via API
Если включено, amount может зависеть от terminal/API logic.
Если выключено, используется стандартный amount из payment request.
________________________________________
7. Shop Connectors
7.1. Назначение
Внутри Shop должна быть секция:
•	Connectors
Connectors — это терминалы, подключенные к Shop.
Один Shop может иметь несколько Connectors/Terminals.
Это нужно для каскадинга и routing.
Связь:
Merchant → Shop → Connectors → Terminal → Provider
7.2. Create Connector
В секции Connectors должна быть кнопка:
•	Create
При создании Connector пользователь выбирает Terminal из списка PSP Terminals.
7.3. Connector fields
Форма создания Connector должна содержать:
•	Payment Method
•	Terminal
•	Priority
•	Weight
•	Terminal Currency
•	DP Min Commission
•	DP Commission %
•	WD Min Commission
•	WD Commission %
7.4. Terminal selection
В поле Terminal должен приходить список терминалов, которые были созданы в PSP Terminals.
Нельзя создать Connector без Terminal.
7.5. Priority
Priority используется для порядка routing/cascade.
Пример:
•	Priority 1 — основной терминал
•	Priority 2 — fallback terminal
•	Priority 3 — резервный terminal
7.6. Weight
Weight используется для процентного распределения внутри одного priority level.
Пример:
•	Terminal A: priority 1, weight 70
•	Terminal B: priority 1, weight 30
В таком случае система распределяет платежи 70/30. (Не совсем обьясню как работает потом)
7.7. Connector filters
Для Connector должны быть доступны фильтры:
•	Amount
•	Payment Type
•	Customer Country
•	Currency
•	IP Version
•	IP Country
•	Emails Whitelist
•	Emails Blacklist
•	Routing Group(s)
7.8. Filter logic
Connector должен участвовать в routing только если payment request подходит под его filters.
Примеры:
•	Если amount меньше min amount — connector не подходит.
•	Если currency не совпадает — connector не подходит.
•	Если customer country не разрешен — connector не подходит.
•	Если email находится в blacklist — connector не подходит.
•	Если задан routing group, payment должен соответствовать routing group.
________________________________________
8. Checkout Options
8.1. Назначение
Необходимо реализовать секцию Checkout Options.
Checkout Options используются для настройки собственной checkout page платформы.
Когда merchant создает payment через ваш API, customer может быть направлен на вашу checkout page, а уже оттуда платеж будет отправляться через подключенные connectors/providers.
8.2. Checkout Option fields
Форма создания Checkout Option должна содержать:
•	Payment Method
•	Payment Type
•	Currency
•	State
•	Sort Order
•	Min Amount
•	Max Amount
•	Predefined Amount 1
•	Predefined Amount 2
•	Predefined Amount 3
•	Default Amount
•	Customer Country
•	Routing Group
•	Additional Fields
•	Footer Text
•	Exit Iframe
•	Custom Name
•	Connector
8.3. Payment Type
На первой версии обязательно поддержать:
•	Deposit
В будущем можно добавить:
•	Withdrawal
•	Refund
8.4. State
State должен иметь значения:
•	ENABLED
•	DISABLED
Если Checkout Option DISABLED, она не должна отображаться на checkout page.
8.6. Amount settings
Поля:
•	Min Amount
•	Max Amount
•	Predefined Amount 1
•	Predefined Amount 2
•	Predefined Amount 3
•	Default Amount
Используются для отображения и валидации суммы на checkout page.
8.7. Additional Fields
В Checkout Option должна быть возможность выбрать дополнительные поля, которые будут отображаться/запрашиваться на checkout page.
Список доступных additional fields:
•	Customer Citizenship Country
•	Customer First Name
•	Customer Last Name
•	Customer Date of Birth
•	Customer Email
•	Customer Phone
•	Customer Account Number
•	Billing Country
•	Billing Address Line 1
•	Billing Address Line 2
•	Billing City
•	Billing Postal Code
•	Billing State
•	Billing State Code CA
•	Billing State Code US
•	Document Number BR_CPF
•	Document Number MX_CURP
•	Document Number VN_TIN
•	Optional PIN
8.8. Connector
Checkout Option может быть связан с Connector.
Это нужно, чтобы конкретный checkout payment method направлял платеж в конкретный connector/terminal.

8.9. Checkout Settings
Внутри Checkout Options / Checkout Settings необходимо дополнительно реализовать следующие настройки:
•	Exit Iframe
•	Back to Shop Button
•	Cancel Button
•	Show Logo
•	Show Shop Info
•	Show Decline Reason
•	Show Creation Date
•	Skip Checkout Page
•	Customer Cards
•	Customer Profile
•	Use JWT
•	Pre-fill Checkout Fields
•	Checkout Timeout Minutes
•	In Progress Timeout Sec
•	Cascading Confirmation Timeout Sec
•	Result Page Redirect Timeout Sec
•	Checkout URL
•	Checkout Theme Code
8.10. Checkout Settings field description
Exit Iframe
Boolean setting.
Если включено, checkout page должна иметь возможность выйти из iframe и открыть страницу в основном окне браузера.
Back to Shop Button
Boolean setting.
Если включено, на checkout page должна отображаться кнопка Back to Shop.
Кнопка должна вести пользователя на return URL или shop URL.
Cancel Button
Boolean setting.
Если включено, на checkout page должна отображаться кнопка Cancel.
При нажатии платеж должен быть отменен или переведен в соответствующий cancel flow, если это будет реализовано в payment processing part.
Show Logo
Boolean setting.
Если включено, на checkout page должен отображаться logo shop/merchant.
Show Shop Info
Boolean setting.
Если включено, на checkout page должна отображаться информация о shop.
Например:
•	display name
•	shop URL
•	merchant name
Show Decline Reason
Boolean setting.
Если включено, на result page можно показывать decline reason customer-у.
Если выключено, decline reason не должен отображаться на checkout/result page.
Show Creation Date
Boolean setting.
Если включено, на checkout/result page должна отображаться дата создания платежа.
Skip Checkout Page
Boolean setting.
Если включено, система должна пропускать промежуточную checkout page и сразу направлять customer-а на provider/payment flow, если это возможно.
Customer Cards
Boolean setting.
Если включено, checkout может отображать или использовать сохраненные карты customer-а.
На первой версии можно подготовить поле без реализации card storage.
Customer Profile
Boolean setting.
Если включено, checkout может использовать customer profile data.
На первой версии можно подготовить поле без полноценной реализации customer profile.
Use JWT
Boolean setting.
Если включено, checkout session должна использовать JWT для защиты checkout flow.
Pre-fill Checkout Fields
Boolean setting.
Если включено, checkout fields должны быть автоматически заполнены данными, которые пришли в create payment request.
Например:
•	customer first name
•	customer last name
•	customer email
•	customer phone
•	billing country
•	billing address
Checkout Timeout Minutes
Integer setting.
Время жизни checkout page/session в минутах.
После истечения timeout checkout session должна считаться expired.
In Progress Timeout Sec
Integer setting.
Timeout в секундах для статуса IN_PROGRESS.
Если платеж слишком долго находится в IN_PROGRESS, система в будущем должна обработать это через timeout logic.
Cascading Confirmation Timeout Sec
Integer setting.
Timeout в секундах для ожидания результата при cascade/fallback confirmation.
Используется для будущей логики каскадинга.
Result Page Redirect Timeout Sec
Integer setting.
Timeout в секундах перед автоматическим redirect customer-а с result page обратно на return URL/shop URL.
Checkout URL
String setting.
URL checkout page, который будет использоваться для платежей по данному Shop/Checkout Option.
Пример:
https://checkout.yourdomain.com/pay/{paymentId}
Checkout Theme Code
String setting.
Код темы checkout page.
Используется для кастомизации внешнего вида checkout.
Пример:
•	default
•	dark
•	light
•	goldbet_theme
•	merchant_custom_theme
8.11. Default values
Для Checkout Settings необходимо предусмотреть default values:
•	Exit Iframe: false
•	Back to Shop Button: true
•	Cancel Button: true
•	Show Logo: true
•	Show Shop Info: true
•	Show Decline Reason: false
•	Show Creation Date: true
•	Skip Checkout Page: false
•	Customer Cards: false
•	Customer Profile: false
•	Use JWT: true
•	Pre-fill Checkout Fields: true
•	Checkout Timeout Minutes: 30
•	In Progress Timeout Sec: 300
•	Cascading Confirmation Timeout Sec: 30
•	Result Page Redirect Timeout Sec: 5
•	Checkout URL: empty/null
•	Checkout Theme Code: default

________________________________________
9. API Keys
9.1. Назначение
Внутри Shop должна быть секция:
•	API Keys
Через эту секцию Super Admin может создавать API keys для Shop.
Эти API keys будут передаваться merchant/client для работы с вашим API.
9.2. Create API Key
Должна быть кнопка:
•	Create API Key
При создании API key система должна сгенерировать:
•	Public API Key
•	Secret Key
9.3. One-time secret view
Secret Key можно показать пользователю только один раз — сразу после создания.
После закрытия окна secret key больше нельзя посмотреть полностью.
В дальнейшем в UI отображаются только последние символы secret key, остальные символы должны быть скрыты звездочками.
Пример:
Original:
1234567890abcdef
Display after creation modal closed:
************cdef
9.4. API Key status
API Key должен иметь status:
•	ACTIVE
•	DISABLED
Если API Key DISABLED, запросы с ним не должны приниматься.
9.5. API Key security
Secret Key нельзя хранить в базе в открытом виде.
Нужно хранить hash или encrypted value.
Рекомендуемый подход:
•	Public API Key хранится открыто.
•	Secret Key показывается один раз.
•	В базе хранится hash Secret Key.
•	Для проверки подписи/API authentication используется hash validation.
________________________________________
10. Main entity relationships
Необходимо реализовать следующие связи:
Provider → PSP Terminal
Merchant → Shop
Shop → Connector
Connector → Terminal
Terminal → Provider
Shop → API Keys
Shop → Checkout Options
Shop → Processing Settings
Главная схема:
Merchant
→ Shop
→ Connector
→ Terminal
→ Provider
Один Merchant может иметь много Shops.
Один Provider может иметь много Terminals.
Один Shop может иметь много Connectors.
Один Connector связан с одним Terminal.
Один Terminal принадлежит одному Provider.
________________________________________
11. Routing / Cascade readiness
В первой части не обязательно реализовывать полноценную обработку платежей, но структура должна быть подготовлена под routing/cascade.
Обязательно предусмотреть поля:
•	priority
•	weight
•	terminal state
•	connector filters
•	connector currency
•	payment method
•	payment type
•	routing group
В будущем payment service будет выбирать connector по этой логике.
________________________________________
12. Backend modules
Рекомендуемая структура backend:
•	auth
•	users
•	merchants
•	providers
•	terminals
•	shops
•	shop-processing-settings
•	connectors
•	checkout-options
•	api-keys
•	audit-logs
________________________________________

________________________________________
13. Database tables
Необходимо создать таблицы:
•	admin_users
•	admin_user_2fa
•	business_entities
•	providers
•	merchants
•	psp_terminals
•	shops
•	shop_processing_settings
•	shop_connectors
•	connector_filters
•	checkout_options
•	checkout_option_additional_fields
•	shop_api_keys
•	audit_logs
________________________________________
14. Security requirements
1.	Все admin endpoints должны быть доступны только авторизованному SUPER_ADMIN.
2.	JWT token expiration: 1 hour.
3.	После token expiration пользователь должен заново пройти login и 2FA.
4.	API secret keys должны отображаться только один раз.
5.	Secret keys нельзя хранить в базе в plain text.
6.	Provider credentials в будущем должны храниться encrypted.
7.	Все важные действия должны логироваться в audit_logs:
o	create merchant
o	create provider
o	create terminal
o	disable terminal
o	create shop
o	edit shop
o	create connector
o	disable connector
o	create api key
o	disable api key
o	generate signing key
________________________________________

