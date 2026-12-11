# UI-сценарії для автоматизації (Спринт 4)

**Вибір і опис:** Гонтар М. П. (ТА) · **Реалізація:** Фомін Т. В. (ІТ) · **Demo:** `https://parabank.parasoft.com/parabank/`
Критерії вибору: High-пріоритет, passed у Run 1 спринта 3, повторюється в кожній регресії; правила BL (сума, ліміт) перевіряють юніт-тести, не UI.
Локатори перевірено на ParaBank 24.11.2026; після доповнення перевірок балансів — 11.12.2026 (3 прогони поспіль без падінь). Атрибутів `data-test` у ParaBank немає → `id` / `name` / CSS за атрибутом.

## 1. Перелік
| UI-ID | TC (С3) | Вимоги | Тест-клас#метод |
| :--- | :--- | :--- | :--- |
| UI-01 | TC-005 вхід із коректними даними | F-20, GUI-10, GUI-40 | `ui/LoginTest#validLoginOpensAccountsOverview` |
| UI-02 | TC-006 неправильний пароль | F-20 | `ui/LoginTest#wrongPasswordShowsError` |
| UI-03 | TC-003 різні пароль і підтвердження | GUI-30, GUI-75 | `ui/RegistrationTest#passwordMismatchIsRejected` |
| UI-04 | TC-018 відкриття ощадного рахунку | F-60, F-40, GUI-45 | `ui/OpenAccountTest#openSavingsAccountShowsNewNumber` |
| UI-05 | TC-020 переказ 10.00 між власними рахунками | F-70 | `ui/TransferTest#transferBetweenOwnAccounts` |

## 2. Спільне (`ui/ParaBankUiBase`)
- Новий браузер у `@BeforeEach`, `quit()` у `@AfterEach`; headless, `--window-size=1280,900`; `-Dheaded=true` — з вікном (для демо).
- `newCustomer()` реєструє клієнта з унікальним логіном `gd<мілісекунди>` латиницею (кирилицю блокує BUG-15) — тести незалежні.
- Лише явні очікування `WebDriverWait` 15 с; `Thread.sleep` і `implicitlyWait` не використовуються.

## 3. Кроки, локатори, перевірки
| UI | Кроки (дія → локатор) | Очікування | Перевірка |
| :--- | :--- | :--- | :--- |
| UI-01 | реєстрація → `a[href*='logout.htm']` → `name=username`, `name=password`, `input[value='Log In']` | `textToBePresent(#rightPanel h1.title, "Accounts Overview")` | assertAll: URL містить `overview.htm`; `#leftPanel p.smallText` містить «Andrii Testenko»; є посилання Log Out |
| UI-02 | як UI-01, пароль `Wrong#999` | `visibilityOf(#rightPanel p.error)` | assertAll: текст містить «could not be verified»; посилання Log Out немає |
| UI-03 | `register.htm` → поля `id=customer.*`, `id=repeatedPassword` = інший пароль → `input[value='Register']` | `visibilityOf(id=repeatedPassword.errors)` | assertAll: «Passwords did not match.»; вхід не виконано |
| UI-04 | реєстрація → `openaccount.htm` → `select#type` = SAVINGS → `input[value='Open New Account']` | лямбда: `#fromAccountId` має опції; `visibilityOf(id=newAccountId)` | assertAll: «Account Opened!»; деталі B (клік на `id=newAccountId`): `#accountType` = SAVINGS, `#balance` = 100.00; `overview.htm`: A = X − 100.00, «Total» = A + B (ОР кроків 5–7 TC-018) |
| UI-05 | реєстрація + новий рахунок SAVINGS → `overview.htm` (X) → `transfer.htm` → `id=amount` = 10.00, `select#fromAccountId`, `select#toAccountId` → `input[value='Transfer']` | лямбда: `#toAccountId` ≥ 2 опції; `textToBePresent(#showResult h1.title, "Transfer Complete!")` | assertAll: `#amountResult` = «$10.00»; `#fromAccountIdResult`, `#toAccountIdResult` = обрані рахунки; `overview.htm`: A = X − 10.00, B = 110.00 (ОР кроків 6–7 TC-020) |

## 4. Selenium IDE
Проєкт [selenium-ide/finkit.side](../../selenium-ide/finkit.side), набір «Вхід клієнта»: «TC-005 login» і «TC-006 wrong password».
Кожен тест сам реєструє клієнта (`executeScript` → змінна `${user}`), далі: `assert text` (жорстка перевірка заголовка), `verify text` / `verify element present` (м'які), `wait for element visible` перед перевірками.
Експорт Java JUnit → [selenium-ide/export/Tc005loginTest.java](../../selenium-ide/export/Tc005loginTest.java) (JUnit 4, без очікувань — чернетка). Адаптовано в `ui/LoginTest` за README стартового проєкту §6: JUnit 5, `@Tag("ui")`, headless, `WebDriverWait`, `assertEquals` замість Hamcrest.

## 5. Запуск
`mvn test -DexcludedGroups=none` — усі; `mvn test -DexcludedGroups=none -Dtest=LoginTest -Dheaded=true` — з вікном.
