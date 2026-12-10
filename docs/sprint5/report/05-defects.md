<!-- автор: Бугай Д. С. (ТА С5) · рецензент: Гонтар М. П. -->
## 5. Дефекти

Трекер — [GitHub Issues](https://github.com/0ffmama/FinKit/issues): 25 дійсних дефектів (BUG-09 і BUG-11 відхилено в С3: дубль і «не дефект»). Джерела: demo, С3 — 13; модуль v1, С4 — 7; регресія v2, С5 — 5 (BUG-23 у модулі; BUG-24, 25, 26, 27 у demo).

| Bug ID | Вимога | Severity | Priority | Джерело | Статус після регресії |
| :--- | :--- | :--- | :--- | :--- | :--- |
| BUG-01 | GUI-30 | Major | P3 | Demo, С3 (TC-002) | Open |
| BUG-02 | F-30 | Normal | P3 | Demo, С3 (TC-008) | Open |
| BUG-03 | F-90 | Minor | P3 | Demo, С3 (TC-011) | Open |
| BUG-04 | S-20 | Normal | P3 | Demo, С3 (TC-014) | Open |
| BUG-05 | S-10 | Major | P3 | Demo, С3 (TC-017) | Open |
| BUG-06 | F-70 | Critical | P3 | Demo, С3 (TC-022) | Open |
| BUG-07 | F-70 | Critical | P3 | Demo, С3 (TC-040, TC-041) | Open |
| BUG-08 | F-70 | Major | P3 | Demo, С3 (TC-024) | Open |
| BUG-10 | F-80 | Critical | P3 | Demo, С3 (TC-030) | Open |
| BUG-12 | F-110 | Major | P3 | Demo, С3 (TC-032) | Open |
| BUG-13 | F-110 | Minor | P3 | Demo, С3 (TC-035) | Open |
| BUG-14 | GUI-50 | Major | P3 | Demo, С3 (TC-023, TC-039) | Open |
| BUG-15 | F-10 | Critical | P2 | Demo, С3 (TC-008 повтор) | Open |
| BUG-16 | BL-10 | Major | P3 | Модуль v1, С4 (L1) | Closed (verified) |
| BUG-17 | BL-30 | Major | P3 | Модуль v1, С4 (L2) | Closed (verified) |
| BUG-18 | BL-40 | Major | P3 | Модуль v1, С4 (T4) | Reopened |
| BUG-19 | BL-50 | Critical | P3 | Модуль v1, С4 (T9) | Closed (verified) |
| BUG-20 | BL-70 | Major | P3 | Модуль v1, С4 (A3) | Reopened |
| BUG-21 | BL-70 | Normal | P3 | Модуль v1, С4 (A5) | Closed (verified) |
| BUG-22 | BL-70 | Minor | P3 | Модуль v1, С4 (A4) | Reopened |
| BUG-23 | BL-40 | Major | P3 | Регресія v2, модуль (T2, у v1 Passed) | New |
| BUG-24 | F-30 | Critical | P3 | Регресія v2, demo (TC-009, у v1 Passed) | New |
| BUG-25 | F-60 | Major | P3 | Регресія v2, demo (TC-018 та ін., у v1 Passed) | New |
| BUG-26 | F-20 | Critical | P2 | Регресія v2, demo (TC-006, UI-02, у v1 Passed) | New |
| BUG-27 | F-80 | Major | P3 | Регресія v2, demo (TC-027, у v1 Passed) | New |

**Розподіл за severity — усі 25:** Blocker 0 · Critical 7 · Major 12 · Normal 3 · Minor 3 · Trivial 0. **Відкриті 21:** Blocker 0 · Critical 6 · Major 10 · Normal 2 · Minor 3 · Trivial 0.

**Приклад повного звіту — BUG-06** (Critical, F-70): *Переказ коштів: система дозволяє переказ на суму більшу за баланс (X + 0,01) і формує від'ємний баланс.* Кроки: зареєструватися → відкрити рахунок B → «Переказ коштів» на X + 0,01 з A на B. Фактичний результат: «Transfer Complete!», баланс A = −0,01. Очікуваний: переказ відхилено «Недостатньо коштів на рахунку» (F-70, BL-40). Вкладення — знімок екрана; середовище — ParaBank, Chrome/Chromium. Регресія 07.12.2026: відтворюється (TC-022 Failed), статус Open.

Повністю — Issues, [defects-regression.md](../defects-regression.md), аркуш «Дефекти» в [traceability-matrix.xlsx](../traceability-matrix.xlsx).
