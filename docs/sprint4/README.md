# Спринт 4 — «Автоматизація: JUnit 5 і Selenium WebDriver» (Досьє якості v4)

**Команда:** Група F · **Продукт:** П2 «ФінКит» (`finkit`) · **Модуль:** finkit-module v1.0.0 · **Demo:** ParaBank
**Репозиторій:** https://github.com/0ffmama/FinKit · **Трекер:** [дефекти модуля (мітка `module`)](https://github.com/0ffmama/FinKit/issues?q=is%3Aissue+label%3Amodule)

## 1. Ролі (за статутом)
| Учасник | GitHub | Роль | Тест-клас | Рецензує |
| :--- | :--- | :--- | :--- | :--- |
| Бугай Д. С. | `@fialkaaw` | КТ + СМ | TransferValidatorTest | LoanCalculatorTest, звіти про дефекти |
| Гонтар М. П. | `@riply-a` | ТА | LoanCalculatorTest | AccountLedgerTest, ui/* |
| Фомін Т. В. | `@0ffmama` | ІТ | AccountLedgerTest, ui/*, Selenium IDE | TransferValidatorTest |

## 2. Артефакти
* [README репозиторію](../../README.md) — збірка, запуск, структура, автори тестів
* [plan.md](./plan.md) — план спринта · [task-board.md](./task-board.md) — таблиця задач (Google Sheets)
* [coverage-matrix.md](./coverage-matrix.md) — матриця «BL-вимога → правило → тести → рецензент»
* [ui-scenarios.md](./ui-scenarios.md) — UI-сценарії: TC → кроки, локатори, очікування, тест-метод
* [surefire-summary.md](./surefire-summary.md) — протокол запуску; повні звіти — `target/surefire-reports/` після `mvn clean test`
* [code-review.md](./code-review.md) — рецензія тест-класів за чек-листом 5.3
* [selenium-ide/](../../selenium-ide/) — проєкт `finkit.side` і експорт у Java · [retro.md](./retro.md) — ретроспектива

## 3. Норматив (3 особи) — план / факт
| Норматив | Мінімум | Факт |
| :--- | :--- | :--- |
| Юніт-тестів JUnit 5 (параметризований метод = 1) | ≥ 12 | **22** (53 запуски з рядками) |
| Юніт-тестів на особу | ≥ 3 | Гонтар 5 · Бугай 9 · Фомін 8 |
| UI-сценаріїв WebDriver | ≥ 4 | **5** (UI-01…UI-05 ↔ TC-005, 006, 003, 018, 020) |
| Дефектів модуля із 6 закладених | ≥ 3 | **6** + 1 розбіжність SRS/модуль (BUG-22) |
| Сценаріїв Selenium IDE | 1–2 | **2** (TC-005, TC-006) |

## 4. Підсумок запуску
`mvn clean test -DexcludedGroups=none` → `Tests run: 61, Failures: 9, Errors: 0, Skipped: 0` (v1, 11.12.2026). Усі 9 падінь — 7 дефектів модуля; UI-набір 6/6 passed у 3 прогонах поспіль.

## 5. Дефекти модуля v1
| Bug ID | Вимога | Тест | Severity | Суть |
| :--- | :--- | :--- | :--- | :--- |
| BUG-16 | BL-10 | LoanCalculatorTest#monthlyPaymentMatchesAnnuityFormula | Major | ставка округлюється до 4 знаків до формули |
| BUG-17 | BL-30 | LoanCalculatorTest#boundaryParametersAreAccepted | Major | строк 3 міс. відхиляється |
| BUG-18 | BL-40 | TransferValidatorTest#dailyTotalUpToLimitIsAllowed | Major | рівно 50 000 вважається перевищенням ліміту |
| BUG-19 | BL-50 | TransferValidatorTest#invalidToIbanIsReported | Critical | IBAN одержувача не перевіряється |
| BUG-20 | BL-70 | AccountLedgerTest#withdrawUpToBalanceIsAllowed | Major | не можна списати весь баланс |
| BUG-21 | BL-70 | AccountLedgerTest#historyIsInChronologicalOrder | Normal | історія у зворотному порядку |
| BUG-22 | BL-70 | AccountLedgerTest#overdraftIsRejectedAndBalanceUnchanged | Minor | тип винятку овердрафту не відповідає SRS-1.1 |

Priority усіх — P3 (виконання тестів не блокують). Червоні тести залишено в наборі: у Спринті 5 вони перевірять виправлення у v2 (Verified / Reopened).

## 6. Висновок про модуль v1
Покрито BL-10…BL-50, BL-70 і частину BL-80 (7 із 8 вимог BL; BL-60 — без окремого тесту, причина в матриці). Дефекти є в усіх трьох класах модуля, найсерйозніший — BUG-19 (Critical): переказ на рахунок із недійсним IBAN. Модуль v1 не готовий до випуску; набір запускається однією командою і буде основою регресії v2.
