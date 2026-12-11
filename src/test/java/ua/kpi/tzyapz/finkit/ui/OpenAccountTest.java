package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.textToBePresentInElementLocated;

@Tag("ui")
@DisplayName("UI: відкриття рахунку (F-60)")
class OpenAccountTest extends ParaBankUiBase {

    @Test
    @DisplayName("TC-018: новий рахунок SAVINGS з внеском 100.00 — номер, деталі, баланси і рядок «Разом»")
    void openSavingsAccountShowsNewNumber() {
        newCustomer();
        Map<String, BigDecimal> before = overview();
        String a = before.keySet().iterator().next();
        String b = openAccount("SAVINGS");
        String title = driver.findElement(By.cssSelector("#openAccountResult h1.title")).getText();

        driver.findElement(By.id("newAccountId")).click();
        wait.until(textToBePresentInElementLocated(By.id("accountId"), b));
        String type = driver.findElement(By.id("accountType")).getText();
        BigDecimal balance = money(driver.findElement(By.id("balance")).getText());
        Map<String, BigDecimal> after = overview();

        assertAll(
                () -> assertEquals("Account Opened!", title),
                () -> assertEquals("SAVINGS", type),
                () -> assertEquals(new BigDecimal("100.00"), balance, "баланс B у деталях"),
                () -> assertEquals(before.get(a).subtract(new BigDecimal("100.00")), after.get(a), "баланс A = X − 100.00"),
                () -> assertEquals(after.get(a).add(after.get(b)), after.get("Total"), "«Разом» = A + B"));
    }
}
