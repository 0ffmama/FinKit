package ua.kpi.tzyapz.finkit.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.openqa.selenium.support.ui.ExpectedConditions.textToBePresentInElementLocated;

@Tag("ui")
@DisplayName("UI: переказ коштів (F-70)")
class TransferTest extends ParaBankUiBase {

    @Test
    @DisplayName("TC-020: переказ 10.00 між власними рахунками — «Transfer Complete!» і нові баланси")
    void transferBetweenOwnAccounts() {
        newCustomer();
        String to = openAccount("SAVINGS");
        Map<String, BigDecimal> before = overview();
        String from = before.keySet().stream().filter(n -> !n.equals(to)).findFirst().orElseThrow();

        driver.get(URL + "transfer.htm");
        wait.until(d -> new Select(d.findElement(By.id("toAccountId"))).getOptions().size() >= 2);
        new Select(driver.findElement(By.id("fromAccountId"))).selectByVisibleText(from);
        new Select(driver.findElement(By.id("toAccountId"))).selectByVisibleText(to);
        driver.findElement(By.id("amount")).sendKeys("10.00");
        driver.findElement(By.cssSelector("input[value='Transfer']")).click();

        wait.until(textToBePresentInElementLocated(By.cssSelector("#showResult h1.title"), "Transfer Complete!"));
        String amount = driver.findElement(By.id("amountResult")).getText();
        String fromResult = driver.findElement(By.id("fromAccountIdResult")).getText();
        String toResult = driver.findElement(By.id("toAccountIdResult")).getText();
        Map<String, BigDecimal> after = overview();

        assertAll(
                () -> assertEquals("$10.00", amount),
                () -> assertEquals(from, fromResult),
                () -> assertEquals(to, toResult),
                () -> assertEquals(before.get(from).subtract(new BigDecimal("10.00")), after.get(from), "баланс A = X − 10.00"),
                () -> assertEquals(new BigDecimal("110.00"), after.get(to), "баланс B = 110.00"));
    }
}
