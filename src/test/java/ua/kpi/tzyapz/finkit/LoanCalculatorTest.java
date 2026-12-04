package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LoanCalculator: BL-10, BL-20, BL-30")
class LoanCalculatorTest {

    private final LoanCalculator calc = new LoanCalculator();

    // BUG-16: ставка округлюється до 4 знаків до формули
    @ParameterizedTest(name = "BL-10: P={0}, r={1}%, n={2} → {3}")
    @CsvSource({"100000,12,12,8884.88", "100000,13,12,8931.73", "10000,7,6,1700.86", "1000000,40,60,38751.64"})
    void monthlyPaymentMatchesAnnuityFormula(String p, String r, int n, String expected) {
        assertEquals(new BigDecimal(expected), calc.monthlyPayment(new BigDecimal(p), new BigDecimal(r), n));
    }

    // BUG-17: строк 3 міс. відхиляється
    @ParameterizedTest(name = "BL-30: межі включно P={0}, r={1}%, n={2}")
    @CsvSource({"1000,5,3", "1000,40,3", "1000000,5,60", "1000000,40,60"})
    void boundaryParametersAreAccepted(String p, String r, int n) {
        assertDoesNotThrow(() -> calc.monthlyPayment(new BigDecimal(p), new BigDecimal(r), n));
    }

    @ParameterizedTest(name = "BL-30: поза межами P={0}, r={1}%, n={2}")
    @CsvSource({"999.99,12,12", "1000000.01,12,12", "100000,12,2", "100000,12,61", "100000,4.99,12", "100000,40.01,12"})
    void outOfRangeParametersThrow(String p, String r, int n) {
        assertThrows(IllegalArgumentException.class, () -> calc.monthlyPayment(new BigDecimal(p), new BigDecimal(r), n));
    }

    @Test
    @DisplayName("BL-30: null як сума або ставка — IllegalArgumentException")
    void nullArgumentsThrow() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> calc.monthlyPayment(null, BigDecimal.TEN, 12)),
                () -> assertThrows(IllegalArgumentException.class, () -> calc.monthlyPayment(new BigDecimal("100000"), null, 12)));
    }

    @ParameterizedTest(name = "BL-20: P={0}, r={1}%, n={2} → переплата {3}")
    @CsvSource({"100000,12,12,6618.56", "50000,18,24,9909.04"})
    void totalInterestIsPaymentTimesMonthsMinusPrincipal(String p, String r, int n, String expected) {
        assertEquals(new BigDecimal(expected), calc.totalInterest(new BigDecimal(p), new BigDecimal(r), n));
    }
}
