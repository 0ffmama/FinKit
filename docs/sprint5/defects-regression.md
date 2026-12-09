# Дефекти, знайдені регресією v2 (Спринт 5)

Формат — як у звітах спринтів 3–4 (шаблон `.github/ISSUE_TEMPLATE/module_bug_report.md`).
Трекер: https://github.com/0ffmama/FinKit/issues (Issues BUG-23…BUG-27).

---

## BUG-23: TransferValidator: переказ суми, що дорівнює балансу, відхиляється з INSUFFICIENT_FUNDS (регресія v2) (BL-40)

**Bug ID:** BUG-23
**Severity:** Major    **Priority:** P3
**Linked:** requirement BL-40; test `TransferValidatorTest#amountEqualToBalanceIsAllowed [2]` (amount = 500.00, balance = 500.00)
**Reporter:** Гонтар М. П., 07.12.2026    **Status:** New    **Reviewer:** Фомін Т. В., 07.12.2026

### Description
BL-40 дозволяє переказ, якщо amount ≤ balance (межа включно). У v1 тест проходив: суму, рівну балансу, дозволено.
У v2 той самий тест падає: модуль повертає `INSUFFICIENT_FUNDS`. Розробники не заявляли змін у перевірці балансу —
змінено умову `amount.compareTo(balance) > 0` на `>= 0` (видно з порівняння джерел v1 і v2).
Це перехід **Passed (v1) → Failed (v2)**, тобто регресія: v2 гірша за v1.
Severity Major: клієнт не може переказати весь залишок рахунку. Priority P3: виконання інших кейсів не блокує.

### Steps to reproduce
1. `git checkout main` після коміту «Спринт 5: модуль v2» (pom `2.0.0`).
2. `mvn test -Dtest=TransferValidatorTest#amountEqualToBalanceIsAllowed`
3. Виклик: `validator.validate("UA213223130000026007233566001", "UA903052992990004149123456789", new BigDecimal("500.00"), new BigDecimal("500.00"), BigDecimal.ZERO)`

### Actual result
v2: `expected: <[]> but was: <[INSUFFICIENT_FUNDS]>` (`docs/sprint5/surefire-v2/ua.kpi.tzyapz.finkit.TransferValidatorTest.txt`)

### Expected result
`[]` — переказ дозволено (BL-40, SRS-1.1).

### Result of the same test on v1
**Passed** — `docs/sprint5/surefire-v1/TEST-ua.kpi.tzyapz.finkit.TransferValidatorTest.xml`, рядок `amountEqualToBalanceIsAllowed(String)[2]` без `<failure>`.

### Environment
finkit-module v2.0.0; OpenJDK 21 (release 17), Maven 3.10; Arch Linux; `mvn clean test -DexcludedGroups=none`, 07.12.2026.

### Attachments
`docs/sprint5/surefire-v1/`, `docs/sprint5/surefire-v2/`; журнал `docs/sprint5/regression-log.xlsx` → аркуш «JUnit v1↔v2».

---

## BUG-24: «Пошук клієнта» показує логін і пароль, якщо збігся лише РНОКПП — решта 6 полів ігнорується (регресія v2) (F-30)

**Bug ID:** BUG-24
**Severity:** Critical    **Priority:** P3
**Linked:** requirement F-30 (також GUI-20, S-20); test case TC-009
**Reporter:** Гонтар М. П., 07.12.2026    **Status:** New    **Reviewer:** Фомін Т. В., 07.12.2026

### Description
F-30: облікові дані показуються лише за збігу **всіх семи** полів форми «Пошук клієнта». На поточному demo пошук спрацьовує, коли збігається тільки РНОКПП: з неправильним поштовим індексом (TC-009), неправильним прізвищем і навіть із вигаданими ім'ям, адресою, містом та індексом показано логін і **пароль** клієнта.
Перехід TC-009: **Passed (Run 1, 17.11.2026) → Failed (регресія, 07.12.2026)**. У Run 1 використовувався спільний РНОКПП 1234567890 (багато клієнтів), і пошук повертав «не знайдено» через BUG-02 — тож дефект міг бути замаскований; demo — «чорна скринька», чи змінював його постачальник, встановити неможливо. За правилом журналу Passed → Failed оформлено як новий дефект з позначкою «регресія v2».
Severity Critical: будь-хто, хто знає РНОКПП клієнта, отримує його логін і пароль (порушення S-20). Priority P3: виконання інших кейсів не блокує.

### Steps to reproduce
1. Відкрити https://parabank.parasoft.com/parabank/index.htm (нова сесія, Chromium).
2. «Register»: First Name = Andrii, Last Name = Testenko, Address = Testova 10, City = Dnipro, State = Dnipropetrovska, Zip Code = 49000, Phone # = +380001234567, SSN = 1234567009, Username = GD-TC009-<дата>, Password/Confirm = TestPass2026!; «Register». (Латиниця — кирилицю блокує BUG-15.)
3. «Log Out».
4. «Forgot login info?»: ті самі дані, але Zip Code = 99999; «Find My Login Info».
5. Повторити крок 4, вказавши First Name = Zqxw, Last Name = Vbnm, Address = Nowhere 1, City = Atlantis, State = Xx, Zip Code = 11111 і **той самий** SSN.

### Actual result
Крок 4 і 5: «Your login information was located successfully. You are now logged in.» + `Username: GD-TC009-… Password: TestPass2026!`. З вигаданими даними і **іншим** SSN — «The customer information provided could not be found.» (тобто перевіряється лише SSN).

### Expected result
Крок 4 і 5: «Клієнта з такими даними не знайдено»; логін і пароль не показано (F-30, TC-009).

### Result of TC-009 in Run 1
Passed (17.11.2026, Фомін Т. В.) — `docs/sprint3/test-cases.xlsx`, аркуш «Run 1».

### Environment
ParaBank (публічний стенд, стан 07.12.2026); Chromium 158.0.8127.88; Arch Linux x86_64.

### Attachments
Знімки екрана: [attachments/BUG-24-1.png](./attachments/BUG-24-1.png) (крок 4), [attachments/BUG-24-2.png](./attachments/BUG-24-2.png) (лише збіг SSN) — прикріпити і до Issue.

---

## BUG-25: Відкриття нового рахунку переказує 90,00 замість 100,00 (регресія v2) (F-60)

**Bug ID:** BUG-25
**Severity:** Major    **Priority:** P3
**Linked:** requirement F-60; test cases TC-018 (основний), TC-010, TC-019, TC-020, TC-021, TC-037 (той самий крок у передумові)
**Reporter:** Гонтар М. П., 07.12.2026    **Status:** New    **Reviewer:** Фомін Т. В., 07.12.2026

### Description
F-60: при відкритті нового рахунку з наявного рахунку переказується початковий внесок 100 грн. На поточному demo переказується 90,00: новий рахунок має баланс 90,00, з рахунку-джерела списано 90,00.
Перехід TC-018: **Passed (Run 1, 17.11.2026) → Failed (регресія, 07.12.2026)**. Через цей самий крок падають кейси, у яких відкриття рахунку — передумова з очікуваним «баланс B = 100,00» (TC-010, 019, 020, 021, 037); самі пошук, перегляд і перекази в цих кейсах працюють правильно. Окремі дефекти на них не заводились (один дефект — одна причина).
Severity Major: клієнт отримує рахунок з іншою сумою, ніж обіцяно, усі подальші баланси відрізняються від очікуваних. Priority P3.

### Steps to reproduce
1. Відкрити https://parabank.parasoft.com/parabank/index.htm, зареєструвати нового клієнта (латиниця, унікальні логін і SSN).
2. «Accounts Overview»: записати рахунок A і баланс X.
3. «Open New Account»: тип SAVINGS, з рахунку A → «Open New Account».
4. Клацнути номер нового рахунку B; повернутися в «Accounts Overview».

### Actual result
Деталі B: «Balance: $90.00»; в огляді A = X − 90,00.

### Expected result
Баланс B = 100,00; A = X − 100,00 (F-60, TC-018 кроки 6–7).

### Result of TC-018 in Run 1
Passed (17.11.2026, Фомін Т. В.) — `docs/sprint3/test-cases.xlsx`, аркуш «Run 1».

### Environment
ParaBank (публічний стенд, стан 07.12.2026); Chromium 158.0.8127.88; Arch Linux x86_64.

### Attachments
[attachments/BUG-25-1.png](./attachments/BUG-25-1.png) (деталі B), [attachments/BUG-25-2.png](./attachments/BUG-25-2.png) (огляд рахунків).

---

## BUG-26: Вхід із неправильним паролем відкриває «Огляд рахунків» іншого клієнта (регресія v2) (F-20)

**Bug ID:** BUG-26
**Severity:** Critical    **Priority:** P2
**Linked:** requirement F-20 (також S-20); test case TC-006; WebDriver UI-02 `LoginTest#wrongPasswordShowsError`
**Reporter:** Гонтар М. П., 07.12.2026    **Status:** New    **Reviewer:** Фомін Т. В., 07.12.2026

### Description
F-20: якщо пара логін/пароль не відповідає обліковому запису, система показує помилку і не відкриває кабінет. На поточному demo вхід з правильним логіном і неправильним паролем відкриває «Огляд рахунків» — причому з рахунками **іншого** клієнта (того, хто входив перед цим у тому ж браузері). Повідомлення про помилку немає.
Перехід: TC-006 і UI-02 **Passed (v1) → Failed (v2)**; відтворено 3 рази з 3 спроб. Priority P2: блокує перевірку автентифікації і є порушенням конфіденційності.

### Steps to reproduce
1. Зареєструвати клієнта K1 (латиниця), відкрити йому рахунок, «Log Out».
2. Зареєструвати клієнта K2 з логіном GD-TC006-<дата>, паролем TestPass2026!; «Log Out».
3. У блоці «Customer Login» ввести логін K2 і пароль Wrong#999; «Log In».

### Actual result
Відкрито «Accounts Overview» з рахунками K1; помилки немає; є посилання «Log Out».

### Expected result
«The username and password could not be verified.» (F-20), кабінет не відкрито.

### Result in Run 1 / v1
TC-006 Passed (17.11.2026, Фомін Т. В.); UI-02 Passed (`docs/sprint5/surefire-v1/`). v2: `docs/sprint5/surefire-v2/ua.kpi.tzyapz.finkit.ui.LoginTest.txt` — TimeoutException очікування `#rightPanel p.error`.

### Environment
ParaBank (публічний стенд, стан 07.12.2026); Chromium 158.0.8127.88; Arch Linux x86_64.

### Attachments
[attachments/BUG-26-1.png](./attachments/BUG-26-1.png).

---

## BUG-27: «Bill Payment Complete», але суму з рахунку не списано (регресія v2) (F-80)

**Bug ID:** BUG-27
**Severity:** Major    **Priority:** P3
**Linked:** requirement F-80; test case TC-027
**Reporter:** Бугай Д. С., 07.12.2026    **Status:** New    **Reviewer:** Фомін Т. В., 07.12.2026

### Description
F-80: після оплати система списує суму з обраного рахунку. На поточному demo оплата 15,00 з усіма коректними реквізитами показує «Bill Payment Complete … was successful», але баланс рахунку не змінюється. Перехід TC-027: **Passed (Run 1) → Failed (регресія)**; відтворено 3 рази з 3.
Severity Major: облік коштів некоректний (платіж «виконано» без списання). Priority P3.

### Steps to reproduce
1. Зареєструвати нового клієнта; «Accounts Overview» — записати рахунок A і баланс X.
2. «Bill Pay»: Payee Name = GD-TOV KomunServis, Address = Prykladova 5, City = Dnipro, State = Dnipropetrovska, Zip Code = 49001, Phone # = +380007654321, Account # = 998877, Verify Account # = 998877, Amount = 15.00, From account = A; «Send Payment».
3. «Accounts Overview».

### Actual result
Крок 2: «Bill Payment Complete»; крок 3: баланс A = X (не змінився).

### Expected result
Баланс A = X − 15,00 (F-80, TC-027 крок 7).

### Result of TC-027 in Run 1
Passed (22.11.2026, Бугай Д. С.) — `docs/sprint3/test-cases.xlsx`, аркуш «Run 1».

### Environment
ParaBank (публічний стенд, стан 07.12.2026); Chromium 158.0.8127.88; Arch Linux x86_64.

### Attachments
[attachments/BUG-27-1.png](./attachments/BUG-27-1.png) (підтвердження), [attachments/BUG-27-2.png](./attachments/BUG-27-2.png) (баланс після оплати).

---

## Інші дефекти demo
Решта Failed у ручному прогоні відтворюють уже зареєстровані дефекти спринта 3 (колонка «Дефект» журналу регресії); BUG-02 і BUG-15 додатково перевірено за кроками їхніх звітів — відтворюються.
