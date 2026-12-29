package cm.blive.wallet.calc;

import cm.blive.wallet.rate.ExchangeRate;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    private ExchangeRate exampleRate() {
        BigDecimal rate = BigDecimal.ONE.divide(
            new BigDecimal("600"),
            ExchangeRate.PRECISION
        );

        return new ExchangeRate(
            "XAF", "USD", rate,
            LocalDateTime.of(2026, 1, 1, 0, 0)
        );
    }

    @Test
    void shouldCalculateTransfer() {
        FeeCalculator.Quote quote = FeeCalculator.calculate(
            new BigDecimal("10000"),
            exampleRate(),
            BigDecimal.ONE,
            FeeCalculator.Rules.defaults(),
            false
        );

        assertEquals(new BigDecimal("16.67"), quote.converted());
        assertEquals(new BigDecimal("250.00"), quote.proportionalFee());
        assertEquals(new BigDecimal("100.00"), quote.fixedFee());
        assertEquals(new BigDecimal("350.00"), quote.totalFees());
        assertEquals(new BigDecimal("67.38"), quote.tax());
        assertEquals(new BigDecimal("10417.38"), quote.debit());
        assertEquals(new BigDecimal("16.67"), quote.credit());
    }

    @Test
    void shouldCalculateMerchantCommission() {
        FeeCalculator.Quote quote = FeeCalculator.calculate(
            new BigDecimal("10000"),
            exampleRate(),
            BigDecimal.ONE,
            FeeCalculator.Rules.defaults(),
            true
        );

        assertEquals(new BigDecimal("0.17"), quote.commission());
        assertEquals(new BigDecimal("16.50"), quote.credit());
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () ->
            FeeCalculator.calculate(
                new BigDecimal("-100"),
                exampleRate(),
                BigDecimal.ONE,
                FeeCalculator.Rules.defaults(),
                false
            )
        );
    }
}