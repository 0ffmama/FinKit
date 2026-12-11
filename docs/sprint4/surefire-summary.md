# Протокол запуску автотестів — Спринт 4 (модуль v1)

**Дата:** 11.12.2026 (перший прогін — 24.11.2026) · **Виконавець:** Фомін Т. В. (ІТ) · **Середовище:** Arch Linux, OpenJDK 21 (`release 17`), Maven 3.10, Chromium 158 (headless)
**Команда:** `mvn clean test -DexcludedGroups=none` · **Повні звіти:** `target/surefire-reports/` після запуску
**Модуль:** v1 — тег `v1-sprint4`; на `main` уже v2, тому для повторення: `git checkout v1-sprint4 -- src/main pom.xml` (повернути: `git checkout main -- src/main pom.xml`).

Після рев'ю викладача тести розділено так, щоб кожен мав одну причину впасти ([code-review.md](./code-review.md)), і набір прогнано заново. Було 24.11.2026: 54 запуски, 10 падінь; стало 61 і 9. Дефекти ті самі — BUG-16…22: BUG-17 тепер дає одне падіння замість двох.

## Підсумок
```
[ERROR] Tests run: 61, Failures: 9, Errors: 0, Skipped: 0
```
| Клас | Tests run | Failures | Примітка |
| :--- | :--- | :--- | :--- |
| LoanCalculatorTest | 20 | 4 | BUG-16, BUG-17 |
| TransferValidatorTest | 18 | 2 | BUG-18, BUG-19 |
| AccountLedgerTest | 15 | 3 | BUG-20, BUG-21, BUG-22 |
| ExampleTest (зразок пакета) | 2 | 0 | |
| ui.LoginTest, RegistrationTest, OpenAccountTest, TransferTest | 5 | 0 | UI-01…UI-05 |
| ui.SmokeUiTest | 1 | 0 | заготовка, поза нормативом |

`Tests run` рахує кожен рядок параметризованого тесту; тест-методів за нормативом — 22 юніт + 5 UI.
Лише юніт-тести (`mvn clean test`): `Tests run: 55, Failures: 9`.

## Тести, що падають (кожен = дефект модуля v1)
| Тест | Очікувано (з вимоги) | Фактично | Дефект |
| :--- | :--- | :--- | :--- |
| `LoanCalculatorTest.monthlyPaymentMatchesAnnuityFormula[2]` (100000, 13 %, 12) | 8931.73 | 8929.85 | BUG-16 (BL-10) |
| `…monthlyPaymentMatchesAnnuityFormula[3]` (10000, 7 %, 6) | 1700.86 | 1700.66 | BUG-16 |
| `…monthlyPaymentMatchesAnnuityFormula[4]` (1000000, 40 %, 60) | 38751.64 | 38725.09 | BUG-16 |
| `LoanCalculatorTest.boundaryParametersAreAccepted[5]` (100000, 12 %, n = 3) | без винятку | IllegalArgumentException «Строк має бути в межах 3..60» | BUG-17 (BL-30) |
| `TransferValidatorTest.dailyTotalUpToLimitIsAllowed[2]` (40000 + 10000.00) | `[]` | `[DAILY_LIMIT_EXCEEDED]` | BUG-18 (BL-40) |
| `TransferValidatorTest.invalidToIbanIsReported` | `[INVALID_TO_IBAN]` | `[]` | BUG-19 (BL-50) |
| `AccountLedgerTest.withdrawUpToBalanceIsAllowed[2]` (100.00 з 100.00) | баланс 0.00 | IllegalStateException | BUG-20 (BL-70) |
| `AccountLedgerTest.historyIsInChronologicalOrder` | DEPOSIT, WITHDRAWAL | WITHDRAWAL, DEPOSIT | BUG-21 (BL-70) |
| `AccountLedgerTest.overdraftIsRejectedAndBalanceUnchanged` | IllegalArgumentException | IllegalStateException | BUG-22 (BL-70) |

## Стабільність UI-набору
24.11.2026 — 3 прогони поспіль, 11.12.2026 (з перевіркою балансів) — ще 3: UI-тести 6/6 passed у кожному.
