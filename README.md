# FinKit — забезпечення якості продукту «ФінКит»

**Дисципліна:** Технології забезпечення якості програмних засобів · **Команда:** Група F · **Продукт:** П2 «ФінКит» (`finkit`)
**Модуль:** `finkit-module` v2.0.0 (бізнес-логіка, вимоги BL-10…BL-80; v1.0.0 — до спринта 5, тег `v1-sprint4`) · **Demo:** [ParaBank](https://parabank.parasoft.com/parabank/index.htm)
**Трекер дефектів:** [GitHub Issues](https://github.com/0ffmama/FinKit/issues) (дефекти модуля — мітка `module`)

## Команда
| Учасник | GitHub | Роль у Спринті 4 | Роль у Спринті 5 |
| :--- | :--- | :--- | :--- |
| Фомін Т. В. | `@0ffmama` | Інженер з тестування (ІТ) | Керівник тестування + Скрам-майстер (КТ/СМ) |
| Гонтар М. П. | `@riply-a` | Тест-аналітик (ТА) | Інженер з тестування (ІТ) |
| Бугай Д. С. | `@fialkaaw` | Керівник тестування + Скрам-майстер (КТ/СМ) | Тест-аналітик (ТА) |

## 1. Вимоги до робочого місця
| Що | Версія | Перевірка |
| :--- | :--- | :--- |
| JDK | 17 або новіша (збірка йде з `release 17`) | `java -version` |
| Maven | 3.9+ | `mvn -v` |
| Chrome або Chromium | актуальна; драйвер завантажує Selenium Manager | — |
| Інтернет | перший запуск (залежності Maven) і UI-тести | — |

## 2. Збирання і запуск
```bash
git clone https://github.com/0ffmama/FinKit.git && cd FinKit
mvn clean test                                   # юніт-тести (UI-тести з тегом ui виключено)
mvn test -DexcludedGroups=none                   # юніт + UI (headless)
mvn test -Dtest=AccountLedgerTest                # один клас
mvn test -DexcludedGroups=none -Dtest=SmokeUiTest -Dheaded=true   # UI з видимим браузером
```
`BUILD FAILURE` після `mvn clean test` очікуваний: на v2 його дають 4 червоні тести — 3 невиправлені дефекти модуля і 1 регресія (розділ 5). Звіти: `target/surefire-reports/`. Збережені звіти обох версій — [docs/sprint5/surefire-v1/](docs/sprint5/surefire-v1/) і [surefire-v2/](docs/sprint5/surefire-v2/); протокол v1 — [docs/sprint4/surefire-summary.md](docs/sprint4/surefire-summary.md).

## 3. Структура
```
pom.xml                                   JDK 17, JUnit 5.10, Selenium 4.21, Surefire 3.2
src/main/java/ua/kpi/tzyapz/finkit/       модуль v2: LoanCalculator, TransferValidator, AccountLedger (+ TransferError, LedgerEntry)
src/test/java/ua/kpi/tzyapz/finkit/       юніт-тести: по класу на клас модуля
src/test/java/ua/kpi/tzyapz/finkit/ui/    WebDriver-тести (тег ui)
selenium-ide/                             проєкт Selenium IDE (*.side) і експорт у Java (export/, не збирається)
docs/sprint1 … sprint5/                   досьє якості за спринтами
```

## 4. Тести та автори
| Тест-клас | Вимоги | Тестів | Автор | Рецензент |
| :--- | :--- | :--- | :--- | :--- |
| LoanCalculatorTest | BL-10, BL-20, BL-30 | 5 | Гонтар М. П. | Бугай Д. С. |
| TransferValidatorTest | BL-40, BL-50 | 9 | Бугай Д. С. | Фомін Т. В. |
| AccountLedgerTest | BL-70, BL-80 | 8 | Фомін Т. В. | Гонтар М. П. |
| ui/LoginTest, RegistrationTest, OpenAccountTest, TransferTest | TC-005, 006, 003, 018, 020 | 5 | Фомін Т. В. | Гонтар М. П. |
| ExampleTest, ui/SmokeUiTest | зразки пакета, у норматив не входять | 3 | — | — |

Поточний набір (11.12.2026, `-DexcludedGroups=none`): на v1 — `Tests run: 61, Failures: 9`, на v2 — `Tests run: 61, Failures: 4`.

Регресію спринта 5 виконано 07.12.2026 набором до розділення тестів (коміт `8278f3d`), тому в її журналі й звіті — 20 юніт-методів: v1 — `Tests run: 54, Failures: 10`, v2 — `Tests run: 54, Failures: 4, Errors: 1` (Error — UI-02, дефект demo BUG-26). Статуси дефектів модуля на новому наборі ті самі; кожне падіння відповідає дефекту (порівняння по тестах — [regression-log.xlsx](docs/sprint5/regression-log.xlsx), аркуш «JUnit v1↔v2»).

## 5. Дефекти модуля (статус після регресії v2, 07.12.2026)
| Bug ID | Вимога | Тест | Severity | Статус |
| :--- | :--- | :--- | :--- | :--- |
| [BUG-16](https://github.com/0ffmama/FinKit/issues/16) | BL-10 | LoanCalculatorTest#monthlyPaymentMatchesAnnuityFormula | Major | Closed (verified) |
| [BUG-17](https://github.com/0ffmama/FinKit/issues/17) | BL-30 | LoanCalculatorTest#boundaryParametersAreAccepted | Major | Closed (verified) |
| [BUG-18](https://github.com/0ffmama/FinKit/issues/18) | BL-40 | TransferValidatorTest#dailyTotalUpToLimitIsAllowed | Major | **Reopened** |
| [BUG-19](https://github.com/0ffmama/FinKit/issues/19) | BL-50 | TransferValidatorTest#invalidToIbanIsReported | Critical | Closed (verified) |
| [BUG-20](https://github.com/0ffmama/FinKit/issues/20) | BL-70 | AccountLedgerTest#withdrawUpToBalanceIsAllowed | Major | **Reopened** |
| [BUG-21](https://github.com/0ffmama/FinKit/issues/21) | BL-70 | AccountLedgerTest#historyIsInChronologicalOrder | Normal | Closed (verified) |
| [BUG-22](https://github.com/0ffmama/FinKit/issues/22) | BL-70 | AccountLedgerTest#overdraftIsRejectedAndBalanceUnchanged | Minor | **Reopened** |
| BUG-23 (регресія v2) | BL-40 | TransferValidatorTest#amountEqualToBalanceIsAllowed | Major | **New** |

Дефекти demo-застосунку (BUG-01…15) — у трекері з міткою `sprint:3`; регресійні дефекти demo BUG-24…27 — [defects-regression.md](docs/sprint5/defects-regression.md). Зведення всіх 25 дефектів і статусів — [traceability-matrix.xlsx](docs/sprint5/traceability-matrix.xlsx), аркуш «Дефекти».

## 6. Документи
- **Команда:** [статут](docs/team/charter.md)
- **Спринт 1 — процеси й беклог:** [продукт](docs/sprint1/product.md) · [BPMN-моделі](docs/sprint1/bpmn/README.md) · [беклог](docs/sprint1/bpmn/backlog.md) · [задачі](docs/sprint1/tasks.md) · [ретро](docs/sprint1/retro.md)
- **Спринт 2 — аудит вимог і стратегія:** [досьє](docs/sprint2/README.md) · [SRS 1.0](docs/sprint2/SRS-1.0.pdf) · [дефекти вимог](docs/sprint2/requirements-defects.md) · [SRS 1.1](docs/sprint2/SRS-1.1.md) · [план тестування](docs/sprint2/test-plan.md) · [презентація](docs/sprint2/dossier-v2.pptx) · [ретро](docs/sprint2/retro.md)
- **Спринт 3 — тест-кейси й дефекти:** [досьє](docs/sprint3/README.md) · [тест-кейси](docs/sprint3/test-cases.xlsx) · [таблиця задач](docs/sprint3/task-board.xlsx) · [ретро](docs/sprint3/retro.md)
- **Спринт 4 — автоматизація:** [досьє](docs/sprint4/README.md) · [план](docs/sprint4/plan.md) · [матриця покриття BL](docs/sprint4/coverage-matrix.md) · [UI-сценарії](docs/sprint4/ui-scenarios.md) · [протокол Surefire](docs/sprint4/surefire-summary.md) · [code review](docs/sprint4/code-review.md) · [задачі](docs/sprint4/task-board.md) · [ретро](docs/sprint4/retro.md)
- **Спринт 5 — регресія і звіт:** [**звіт про якість**](docs/sprint5/quality-report.pdf) ([docx](docs/sprint5/quality-report.docx)) · [презентація](docs/sprint5/presentation.pdf) · [план](docs/sprint5/plan.md) · [план регресії](docs/sprint5/regression-plan.md) · [журнал регресії](docs/sprint5/regression-log.xlsx) · [матриця простежуваності](docs/sprint5/traceability-matrix.xlsx) · [регресійні дефекти](docs/sprint5/defects-regression.md) · [рецензія](docs/sprint5/review-checklist.md) · [ретро семестру](docs/sprint5/retro-semester.md) · [задачі](docs/sprint5/tasks.md)
