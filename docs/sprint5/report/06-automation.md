<!-- автор: Гонтар М. П. (ІТ С5) · рецензент: Бугай Д. С. -->
## 6. Автоматизація

**Склад автонабору (спринт 4):**

| Набір | Клас | Тест-методів | Запусків | Вимоги | Автор |
| :--- | :--- | ---: | ---: | :--- | :--- |
| JUnit 5 | `LoanCalculatorTest` (L1–L5) | 5 | 17 | BL-10, BL-20, BL-30 | Гонтар |
| JUnit 5 | `TransferValidatorTest` (T1–T9) | 9 | 18 | BL-40, BL-50 | Бугай |
| JUnit 5 | `AccountLedgerTest` (A1–A6) | 6 | 11 | BL-70, BL-80 | Фомін |
| WebDriver | `ui/*Test` (UI-01…UI-05 ↔ TC-005, 006, 003, 018, 020) | 5 | 5 | F-20, F-40, F-60, F-70, GUI-30 | Фомін |
| **Разом у метриках** | | **25** | **51** | | |

Поза метриками: `ExampleTest` (2 зразки з пакета) і `ui/SmokeUiTest` (заготовка) — виконуються, але не є кейсами команди. Додатково — 2 сценарії Selenium IDE (`selenium-ide/finkit.side`).

**Структура репозиторію:** `src/main/java/ua/kpi/tzyapz/finkit/` — модуль; `src/test/java/…/finkit/` — юніт-тести; `…/finkit/ui/` — WebDriver (`@Tag("ui")`, база `ParaBankUiBase`); `docs/sprintN/` — досьє.

**Як запустити:**
```
mvn clean test                          # лише юніт-тести (UI виключено excludedGroups=ui)
mvn clean test -DexcludedGroups=none    # + WebDriver на ParaBank (headless; -Dheaded=true — з вікном)
```

**Результати на v1** (спринт 4, [surefire-v1/](../surefire-v1/)): `Tests run: 54, Failures: 10, Errors: 0` — усі 10 падінь відповідають 7 дефектам модуля BUG-16…BUG-22; UI 6/6 passed. Порядок тестів і дані незалежні: кожен UI-тест створює свого клієнта (`gd<час>`), кожен юніт-тест — свій об'єкт.

**Результати на v2** (спринт 5, [surefire-v2/](../surefire-v2/)): `Tests run: 54, Failures: 4, Errors: 1` — 4 падіння модуля (BUG-18, 20, 22 Reopened; BUG-23 регресія) і 1 UI: `LoginTest.wrongPasswordShowsError` (UI-02) — на поточному demo вхід із неправильним паролем відкриває кабінет (BUG-26); інші UI 5/6 passed.
