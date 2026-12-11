# Матриця покриття BL «вимога → правило → тести» (Спринт 4)

**Автор:** Гонтар М. П. (ТА) · **Джерело вимог:** [SRS-1.1 §5](../sprint2/SRS-1.1.md) · **Модуль:** finkit-module v1.0.0
Очікувані значення взято з BL-вимог і перераховано вручну, не з поведінки коду. Результати — [surefire-summary.md](./surefire-summary.md).

## 1. Правила і межі
| BL | Пріоритет | Правило | Межі / класи |
| :--- | :--- | :--- | :--- |
| BL-10 | High | A = P·i / (1 − (1+i)^−n), i = r/12/100, HALF_UP до копійок, без проміжного округлення | «некруглі» ставки 7, 13, 40 % |
| BL-20 | Medium | переплата = A·n − P | 2 еталони |
| BL-30 | High | P 1 000..1 000 000, n 3..60, r 5..40 включно; інакше або null — IAE | 999.99 / 1000 / 1000000 / 1000000.01; n 2/3/60/61; r 4.99/5/40/40.01 |
| BL-40 | High | amount > 0; amount ≤ balance; todaySpent + amount ≤ 50 000; from ≠ to | −0.01 / 0 / null; balance −0.01 / = / +0.01; ліміт 49 999.99 / 50 000 / 50 000.01 |
| BL-50 | High | from і to відповідають `^UA\d{27}$` | 26 / 27 / 28 цифр, малі літери, пробіл, null |
| BL-60 | Medium | перевірка без мережі й зовнішніх залежностей | — |
| BL-70 | High | deposit/withdraw лише > 0, інакше IAE і баланс не змінюється; amount > balance — IAE; історія хронологічна й незмінна | withdraw 99.99 / 100.00 / 100.01 з 100.00 |
| BL-80 | Medium | (а) конструктор з початковим балансом ≥ 0; (б) суми — 2 знаки, HALF_UP | 10.125 → 10.13; 0.005 → 0.01; 2.344 → 2.34 |

## 2. Тести
| # | BL | Тест-клас#метод | Дані → очікувано | Автор | Рецензент | v1 | Дефект |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| L1 | BL-10 | LoanCalculatorTest#monthlyPaymentMatchesAnnuityFormula | 100000/12/12 → 8884.88; 100000/13/12 → 8931.73; 10000/7/6 → 1700.86; 1000000/40/60 → 38751.64 | Гонтар | Бугай | failed [2–4] | BUG-16 |
| L2 | BL-30 | LoanCalculatorTest#boundaryParametersAreAccepted | на межі один параметр, решта всередині: P 1000 / 1000000; r 5 / 40; n 3 / 60 → без винятку | Гонтар | Бугай | failed [5] (n = 3) | BUG-17 |
| L3 | BL-30 | LoanCalculatorTest#outOfRangeParametersThrow | 6 значень за межами → IAE | Гонтар | Бугай | passed | |
| L4 | BL-30 | LoanCalculatorTest#nullArgumentsThrow | null сума / ставка → IAE | Гонтар | Бугай | passed | |
| L5 | BL-20 | LoanCalculatorTest#totalInterestIsPaymentTimesMonthsMinusPrincipal | 100000/12/12 → 6618.56; 50000/18/24 → 9909.04 | Гонтар | Бугай | passed | |
| T1 | BL-40 | TransferValidatorTest#validTransferHasNoErrors | 1000 з 5000 → [] | Бугай | Фомін | passed | |
| T2 | BL-40 | TransferValidatorTest#amountEqualToBalanceIsAllowed | 499.99 і 500.00 при балансі 500.00 → [] | Бугай | Фомін | passed | |
| T3 | BL-40 | TransferValidatorTest#amountAboveBalanceIsRejected | 500.01 → [INSUFFICIENT_FUNDS] | Бугай | Фомін | passed | |
| T4 | BL-40 | TransferValidatorTest#dailyTotalUpToLimitIsAllowed | 40000 + 9999.99 / 10000.00 (баланс 100000) → [] | Бугай | Фомін | failed [2] | BUG-18 |
| T5 | BL-40 | TransferValidatorTest#dailyLimitExceededIsRejected | 40000 + 10000.01 → [DAILY_LIMIT_EXCEEDED] | Бугай | Фомін | passed | |
| T6 | BL-40 | TransferValidatorTest#nonPositiveAmountIsRejected | null, 0, −0.01 → [AMOUNT_NOT_POSITIVE] | Бугай | Фомін | passed | |
| T7 | BL-40 | TransferValidatorTest#sameAccountIsRejected | from = to → [SAME_ACCOUNT] | Бугай | Фомін | passed | |
| T8 | BL-50 | TransferValidatorTest#ibanFormatBoundaries | 26/27/28 цифр, `ua`, пробіл, null | Бугай | Фомін | passed | |
| T9 | BL-50 | TransferValidatorTest#invalidToIbanIsReported | to = UA12 → [INVALID_TO_IBAN] | Бугай | Фомін | failed | BUG-19 |
| A1 | BL-70 | AccountLedgerTest#depositIncreasesBalanceAndAddsEntry | новий рахунок, deposit 500 → 500.00, 1 запис DEPOSIT | Фомін | Гонтар | passed | |
| A2 | BL-70 | AccountLedgerTest#nonPositiveDepositThrowsAndKeepsBalance | deposit null, 0, −0.01 → IAE, баланс 100.00 | Фомін | Гонтар | passed | |
| A3 | BL-70 | AccountLedgerTest#withdrawUpToBalanceIsAllowed | 99.99 → 0.01; 100.00 → 0.00 | Фомін | Гонтар | failed [2] | BUG-20 |
| A4 | BL-70 | AccountLedgerTest#overdraftIsRejectedAndBalanceUnchanged | 100.01 з 100.00 → IAE, баланс 100.00 | Фомін | Гонтар | failed | BUG-22 |
| A5 | BL-70 | AccountLedgerTest#historyIsInChronologicalOrder | deposit, withdraw → [DEPOSIT, WITHDRAWAL] | Фомін | Гонтар | failed | BUG-21 |
| A6 | BL-80 | AccountLedgerTest#amountsAreRoundedHalfUpToCents | 10.125 → +10.13; 0.005 → +0.01; 2.344 → +2.34 | Фомін | Гонтар | passed | |
| A7 | BL-70 | AccountLedgerTest#nonPositiveWithdrawThrowsAndKeepsBalance | withdraw null, 0, −0.01 → IAE, баланс 100.00 | Фомін | Гонтар | passed | |
| A8 | BL-70 | AccountLedgerTest#historyIsUnmodifiable | add до history() → UnsupportedOperationException | Фомін | Гонтар | passed | |

Разом 22 тест-методи: Гонтар 5, Бугай 9, Фомін 8 (норматив ≥ 12, ≥ 3 на особу). Позначки рецензентів і зауваження — [code-review.md](./code-review.md).

## 3. Покриття вимог BL
| BL | Тести | Покрито? |
| :--- | :--- | :--- |
| BL-10 | L1 | так |
| BL-20 | L5 | так |
| BL-30 | L2, L3, L4 | так |
| BL-40 | T1–T7 | так |
| BL-50 | T8, T9 | так |
| BL-60 | — | ні: відсутність мережевих викликів не перевіряється assert-ом; непрямо — набір проходить офлайн |
| BL-70 | A1–A5, A7, A8 | так |
| BL-80 | A6 | частково: конструктора з початковим балансом немає в API модуля (X2, питання до розробників) |

**X1.** SRS-1.1 (BL-70) вимагає для овердрафту `IllegalArgumentException`, модуль кидає `IllegalStateException` → тест A4 написано за SRS, розбіжність зареєстровано як BUG-22 (minor).
