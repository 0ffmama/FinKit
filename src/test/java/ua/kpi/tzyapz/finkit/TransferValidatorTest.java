package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static ua.kpi.tzyapz.finkit.TransferError.*;

@DisplayName("TransferValidator: BL-40, BL-50")
class TransferValidatorTest {

    private static final String FROM = "UA213223130000026007233566001";
    private static final String TO = "UA903052992990004149123456789";
    private final TransferValidator v = new TransferValidator();

    private List<TransferError> check(String amount, String balance, String spent) {
        return v.validate(FROM, TO, amount == null ? null : new BigDecimal(amount), new BigDecimal(balance), new BigDecimal(spent));
    }

    @Test
    @DisplayName("BL-40: переказ 1000 з балансу 5000 — без порушень")
    void validTransferHasNoErrors() {
        assertEquals(List.of(), check("1000", "5000", "0"));
    }

    @ParameterizedTest(name = "BL-40: сума {0} при балансі 500.00 дозволена")
    @ValueSource(strings = {"499.99", "500.00"})
    void amountEqualToBalanceIsAllowed(String amount) {
        assertEquals(List.of(), check(amount, "500.00", "0"));
    }

    @Test
    @DisplayName("BL-40: 500.01 при балансі 500.00 — INSUFFICIENT_FUNDS")
    void amountAboveBalanceIsRejected() {
        assertEquals(List.of(INSUFFICIENT_FUNDS), check("500.01", "500.00", "0"));
    }

    // BUG-18: рівно 50 000 вважається перевищенням
    @ParameterizedTest(name = "BL-40: 40000 + {0} у межах ліміту")
    @ValueSource(strings = {"9999.99", "10000.00"})
    void dailyTotalUpToLimitIsAllowed(String amount) {
        assertEquals(List.of(), check(amount, "100000", "40000"));
    }

    @Test
    @DisplayName("BL-40: 40000 + 10000.01 — DAILY_LIMIT_EXCEEDED")
    void dailyLimitExceededIsRejected() {
        assertEquals(List.of(DAILY_LIMIT_EXCEEDED), check("10000.01", "100000", "40000"));
    }

    @ParameterizedTest(name = "BL-40: сума {0} — AMOUNT_NOT_POSITIVE")
    @NullSource
    @ValueSource(strings = {"0", "-0.01"})
    void nonPositiveAmountIsRejected(String amount) {
        assertEquals(List.of(AMOUNT_NOT_POSITIVE), check(amount, "500", "0"));
    }

    @Test
    @DisplayName("BL-40: з рахунку на той самий рахунок — SAME_ACCOUNT")
    void sameAccountIsRejected() {
        assertEquals(List.of(SAME_ACCOUNT), v.validate(FROM, FROM, BigDecimal.TEN, new BigDecimal("500"), BigDecimal.ZERO));
    }

    @ParameterizedTest(name = "BL-50: «{0}» → {1}")
    @CsvSource(value = {
            "UA21322313000002600723356600, false",    // 26 цифр
            "UA213223130000026007233566001, true",    // 27
            "UA2132231300000260072335660012, false",  // 28
            "ua213223130000026007233566001, false",
            "UA21 3223130000026007233566001, false",
            "NULL, false"}, nullValues = "NULL")
    void ibanFormatBoundaries(String iban, boolean valid) {
        assertEquals(valid, TransferValidator.isValidIban(iban));
    }

    // BUG-19: IBAN одержувача не перевіряється
    @Test
    @DisplayName("BL-50: IBAN одержувача «UA12» — INVALID_TO_IBAN")
    void invalidToIbanIsReported() {
        assertEquals(List.of(INVALID_TO_IBAN), v.validate(FROM, "UA12", BigDecimal.TEN, new BigDecimal("500"), BigDecimal.ZERO));
    }
}
