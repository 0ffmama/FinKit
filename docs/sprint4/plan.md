# Спринт 4 — «Автоматизація: JUnit 5 і Selenium WebDriver». План команди

**Команда:** Група F · **Продукт:** П2 «ФінКит» (`finkit`) · **Demo:** ParaBank · **Репозиторій:** https://github.com/0ffmama/FinKit
**Інкремент:** Досьє якості v4 — репозиторій автотестів + протокол запуску (Surefire) + звіти про дефекти модуля.

> Дати нижче — припущення: заняття щопонеділка, Planning С4 = **30.11.2026 (W8)**, Demo С4 = **07.12.2026 (W9)**.
> Якщо розклад інший — змініть дату старту на аркуші «Параметри» у [таблиці задач](./task-board.md): усі терміни перерахуються.

## 1. Ролі (за ротацією статуту)

| Учасник | GitHub | Роль у С4 | Головне |
| :--- | :--- | :--- | :--- |
| Бугай Д. С. | `@fialkaaw` | **КТ + СМ** | план покриття і розподіл тестів, README, протокол Surefire, розділ досьє, standup, review дефектів, демо, ретро; `TransferValidatorTest` |
| Гонтар М. П. | `@riply-a` | **ТА** | матриця «BL → правило → тести», вибір і опис UI-сценаріїв з локаторами; `LoanCalculatorTest` |
| Фомін Т. В. | `@0ffmama` | **ІТ** | репозиторій і збірка, Selenium IDE, WebDriver-тести, Surefire; `AccountLedgerTest` |

Code review перехресно (у С3 усе рецензувала Гонтар → тепер по колу):
`LoanCalculatorTest` (Гонтар) → рецензує **Бугай**; `TransferValidatorTest` (Бугай) → рецензує **Фомін**; `AccountLedgerTest` + `ui/*` (Фомін) → рецензує **Гонтар**.

## 2. Нормативи (3 особи) — план / факт

| Норматив | Мінімум | План команди | Факт |
| :--- | :--- | :--- | :--- |
| Юніт-тестів JUnit 5 (параметризований метод = 1) | ≥ 12 | **20** (Гонтар 5, Бугай 9, Фомін 6) | 20 |
| Юніт-тестів на особу (за комітами) | ≥ 3 | 5 / 9 / 6 | 5 / 9 / 6 |
| UI-сценаріїв WebDriver (1 метод = 1 TC спринта 3) | ≥ 4 | **5** (UI-01…UI-05) | 5, стабільні у 3 прогонах |
| Дефектів модуля із 6 закладених | ≥ 3 | **6** | 6 + BUG-22 (розбіжність SRS/модуль) |
| Сценаріїв Selenium IDE | 1–2 | **2** (TC-005, TC-006) | 2 |

Запас над нормативом навмисний: якщо щось не стабілізується (UI) або тест виявиться «підігнаним» — норматив не падає.

## 3. Рішення, які треба зафіксувати на Planning (30.11)

1. **Структура репозиторію — варіант А, Maven-проєкт у корені `FinKit/`** (корінь зараз містить лише `docs/` і `.github/`):
   ```
   FinKit/
   ├── README.md            # нове: збірка, запуск, структура, автори тестів
   ├── .gitignore           # target/, .idea/, *.iml, .DS_Store
   ├── pom.xml              # із code/modules/finkit/v1 + selenium-java 4.21 і excludedGroups=ui зі starter/pom.xml
   ├── docs/                # sprint1..sprint4 (папка на кожен спринт)
   ├── selenium-ide/finkit.side, selenium-ide/export/*.java
   └── src/main/java/ua/kpi/tzyapz/finkit/        # модуль v1 (5 файлів)
       src/test/java/ua/kpi/tzyapz/finkit/        # ExampleTest + 3 тест-класи
       src/test/java/ua/kpi/tzyapz/finkit/ui/     # WebDriver-тести
   ```
   `pom.xml` модуля вже містить junit-jupiter 5.10.2, selenium-java 4.21.0, Surefire 3.2.5 і `excludedGroups=ui` — копіюємо як є. Зі `starter/` додатково беремо `.gitignore`, `SmokeUiTest.java` як заготовку UI-тесту (змінити пакет на `ua.kpi.tzyapz.finkit.ui`, URL на ParaBank) і розділи README про запуск.
   Методичка §5.1 п. 1 вимагає ще й **на кожній машині зібрати сам `code/starter`** (`mvn test` → «Tests run: 7») — це перевірка робочого місця, окремо від репозиторію.
2. **Гілки і PR:** гілка на автора `s4/<login>/<тема>` (напр. `s4/riply-a/loan-tests`) → PR у `main` → approve рецензента за чек-листом 5.3 → merge. Коміти — лише зі своїх акаунтів.
3. **Іменування:** `@DisplayName("BL-40: …")` для юніт-тестів, `@DisplayName("TC-005: …")` для UI; методи — опис поведінки (`withdrawExactBalanceIsAllowed`).
4. **Дефекти модуля:** продовжуємо нумерацію трекера — **BUG-16, BUG-17, …** (GitHub Issues #16+). Шаблон — новий `.github/ISSUE_TEMPLATE/module_bug_report.md` (поля С3 + клас#метод, тест, версія модуля, команда запуску); мітки `module`, `sprint:4`, `status:new`, `severity:*`, `priority:*`. Мітки `module`, `sprint:4`, `sprint:5` створено 24.11.2026; звіти — Issues #16…#22. Звіт пише **автор тесту, що впав**; рецензує Бугай (СМ). У коментарі над тестом — `// BUG-NN`.
   **Тестові IBAN:** в усіх тестах `TransferValidator` використовувати дві валідні різні константи (як у `ExampleTest`: `UA213223130000026007233566001`, `UA903052992990004149123456789`), а баланс брати з запасом, якщо тест перевіряє не баланс. Інакше у v2 (де додано перевірку `toIban` і змінено умову балансу) тести впадуть «не з тієї причини», і порівняння v1/v2 стане незрозумілим.
5. **Червоні тести не вимикаємо і не «підганяємо»** — у С5 вони покажуть Verified / Reopened.
6. **Відкриті питання SRS-1.1 ↔ API модуля** (вирішити і записати в README):
   - **X1. BL-70 овердрафт:** SRS-1.1 вимагає `IllegalArgumentException`, модуль кидає `IllegalStateException` (так і в README модуля). Пропозиція: тест пишемо за SRS (`assertThrows(IllegalArgumentException…)`), якщо падає — окремий звіт severity `minor` із поясненням розбіжності (не входить у «6 закладених»). Альтернатива — визнати SRS неточною і перевіряти лише факт відмови + незмінний баланс.
   - **X2. BL-80 конструктор із початковим балансом:** у v1 його немає (лише конструктор без параметрів) → частина BL-80 не тестується; у матриці — «не покрито: API не надає конструктора», окремо питання до «розробників». Тестуємо лише другу частину BL-80 (округлення HALF_UP до 2 знаків).
7. **Тестові дані UI:** кожен UI-тест у `@BeforeEach` реєструє нового користувача з латинськими даними `gd<час>` (кирилиця зараз блокована BUG-15) — тести незалежні від чужих акаунтів і від скидання БД ParaBank.
8. **Дії з ретро С3, які продовжуємо:** перехресна перевірка (автор ≠ рецензент), один дефект = одна перевірка (урок BUG-07), статус «Виконано» лише після review.

## 4. Розподіл юніт-тестів

Повна матриця з граничними значеннями — [coverage-matrix.md](./coverage-matrix.md). Коротко:

| Тест-клас | Автор | Рецензент | BL | Тестів | Які закладені дефекти має зловити |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `LoanCalculatorTest` | Гонтар | Бугай | BL-10, BL-20, BL-30 | 5 | платіж для ставок ≠ 12 %; строк n = 3 |
| `TransferValidatorTest` | Бугай | Фомін | BL-40, BL-50, BL-60 | 9 | денний ліміт рівно 50 000; IBAN одержувача не перевіряється |
| `AccountLedgerTest` | Фомін | Гонтар | BL-70, BL-80 | 6 | списання рівно всього балансу; порядок історії |

## 5. Графік (день 0 = Planning)

| День | Дата* | Що має бути готово | Хто |
| :--- | :--- | :--- | :--- |
| 0 | 30.11 | Planning: ролі, рішення §3, таблиця задач заповнена, дії ретро С3 вписані у `docs/sprint3/retro.md` §3; мітки `module`, `sprint:4`; перевірка робочих місць (JDK 17, `code/starter` → 7 тестів, Chrome, Selenium IDE) — хто не встиг, задача на дні 1–2 | усі, веде Бугай |
| 1 | 01.12 | Репозиторій: `pom.xml`, модуль v1, `mvn clean test` зелений (2 тести `ExampleTest`); **у кожного** `mvn -v` = JDK 17 і перший коміт (ім'я в README); `coverage-matrix.md` | Фомін; усі; Гонтар |
| 2 | 02.12 | `ui-scenarios.md` з локаторами, перевіреними в DevTools; перша половина юніт-тестів (PR) | Гонтар; усі |
| 3 | 03.12 | Selenium IDE: 2 сценарії, `finkit.side`, експорт у `selenium-ide/export/`, адаптований `LoginTest`; перші червоні тести звірено з BL → Issues BUG-16+ | Фомін; автори тестів |
| 4 | 04.12 | Усі юніт-тести в PR; усі звіти про дефекти модуля; standup (чт 19:00) | усі |
| 5 | 05.12 | WebDriver UI-01…UI-05 стабільно проходять 3 прогони поспіль; code review всіх класів (коментарі в PR); standup (сб) | Фомін; рецензенти |
| 6 | 06.12 | Зауваження виправлено, усе в `main`; `README.md`; `docs/sprint4/surefire-summary.md`; Гонтар виконує README у порожній папці; розділ «Автоматизація» досьє; репетиція демо + бліц | Бугай; Фомін; Гонтар |
| 7 | 07.12 | **Demo** + бліц + ретро (`docs/sprint4/retro.md`) | Бугай веде, Фомін — UI без headless |

\* при зміні дати старту рахуйте від неї.

## 6. Інфраструктура — команди

```bash
# Підходить JDK 17 або новіша: pom.xml збирає з release 17 (перевірено на OpenJDK 21 + Maven 3.10)
# Arch Linux: sudo pacman -S maven  (за потреби jdk17-openjdk)
mvn -v

# Windows (Temurin 17 + Maven 3.9): $env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-17…"

mvn clean test                                   # лише юніт-тести (тег ui виключено)
mvn test -DexcludedGroups=none                   # юніт + UI
mvn test -Dtest=TransferValidatorTest            # один клас
mvn test -DexcludedGroups=none -Dtest=LoginTest  # один UI-клас
```
Перед демо: `git clone … /tmp/finkit-clean && cd /tmp/finkit-clean && mvn clean test` — так перевіряє викладач.

## 7. Знайдені дефекти модуля v1 (підтверджено прогоном 24.11.2026: M1–M6 → BUG-16…21, X1 → BUG-22)

Це **підказка, які межі обов'язково мають бути в тестах**, а не готові результати: дефект реєструється лише після того, як тест упав і очікуване значення перераховано з вимоги вручну.

| # | Вимога | Клас.метод | Що у коді v1 | Тест, що має впасти | Очікувано / фактично (v1) | Severity (пропозиція) |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| M1 | BL-10 | `LoanCalculator.monthlyPayment` | місячна ставка `i` округлюється до 4 знаків до формули | `monthlyPaymentMatchesAnnuityFormula` (100 000; 13 %; 12) | 8 931,73 / 8 929,85 | major |
| M2 | BL-30 | `LoanCalculator` (validate) | `months <= 3` — строк 3 міс. відхиляється | `boundaryParametersAreAccepted` (n = 3) | без винятку / `IllegalArgumentException` | major |
| M3 | BL-40 | `TransferValidator.validate` | `todaySpent + amount >= 50 000` | `dailyTotalUpToLimitIsAllowed` (50 000,00) | `[]` / `[DAILY_LIMIT_EXCEEDED]` | major |
| M4 | BL-50 | `TransferValidator.validate` | `toIban` не перевіряється взагалі | `invalidToIbanIsReported` | `[INVALID_TO_IBAN]` / `[]` | critical |
| M5 | BL-70 | `AccountLedger.withdraw` | `amount >= balance` — не можна списати весь баланс | `withdrawUpToBalanceIsAllowed` (100,00 з 100,00) | баланс 0,00 / `IllegalStateException` | major |
| M6 | BL-70 | `AccountLedger.history` | список розвернуто (новіші першими) | `historyIsInChronologicalOrder` | DEPOSIT, WITHDRAWAL / WITHDRAWAL, DEPOSIT | normal |
| X1 | BL-70 | `AccountLedger.withdraw` | овердрафт → `IllegalStateException`, SRS-1.1 — `IllegalArgumentException` | `overdraftIsRejectedAndBalanceUnchanged` | див. рішення §3.6 | minor |

Еталонні значення BL-10 (обчислено точно, HALF_UP): 100 000 / 12 % / 12 → **8 884,88**; 100 000 / 13 % / 12 → **8 931,73**; 10 000 / 7 % / 6 → **1 700,86**; 1 000 000 / 40 % / 60 → **38 751,64**; 1 000 / 5 % / 3 → **336,11**. BL-20: 100 000 / 12 % / 12 → **6 618,56**.
Перед комітом перерахуйте хоча б одне значення самостійно (калькулятор / таблиця) — на бліці питатимуть «звідки це число».

**Важливо для С5:** `TransferValidatorTest` обов'язково має окремий тест «сума = баланс дозволена» (`amountEqualToBalanceIsAllowed`). У v1 він зелений — без нього регресію v2 не знайти.

## 8. Definition of Done — чек-лист перед демо

- [x] `mvn clean test` у чистій копії за README проходить збірку; `mvn test -DexcludedGroups=none` — UI-набір зелений
- [x] ≥ 12 юніт-тестів, ≥ 3 у кожного за `git log --author`; ≥ 4 UI-тести; 1–2 сценарії `.side` + експорт у репозиторії
- [x] кожен юніт-тест має BL-ID у `@DisplayName`, кожен UI — TC-ID; усе є в `coverage-matrix.md` і `ui-scenarios.md`
- [x] кожен червоний тест ↔ Issue BUG-NN (мітка `module`), у звіті: вимога, клас#метод, вхідні дані, очікувано/фактично, `mvn test -Dtest=…`, версія v1
- [x] немає `@Disabled` без причини, `Thread.sleep`, `implicitlyWait`, абсолютних XPath
- [x] кожен тест-клас має approve рецензента (у `code-review.md`; PR не використовувались — коміти напряму в `main`) + позначку в матриці
- [x] README, `docs/sprint4/surefire-summary.md`, розділ «Автоматизація» досьє, таблиця задач (факт годин, статуси), retro.md
- [x] звіти Surefire v1 збережено локально (основа «до» для С5, у git — на Спринті 5)

## 9. Сценарій демо (10 хв)

1. Бугай: `git clone` у порожню папку → `mvn clean test` → підсумок Surefire (`Tests run: N, Failures: 6…`) → для кожного червоного тесту відкрити Issue BUG-NN.
2. Фомін: один WebDriver-тест без headless (браузер видно) → відтворення сценарію в Selenium IDE.
3. Гонтар: матриця покриття, хто рецензував; `git log` з внеском кожного.
4. Бліц: кожен готовий пояснити свій тест (значення, межі, звідки очікуване) і 12 питань розділу 11 методички.
