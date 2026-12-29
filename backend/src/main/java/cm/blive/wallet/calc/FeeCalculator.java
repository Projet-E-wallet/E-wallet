package cm.blive.wallet.calc;

import cm.blive.wallet.rate.ExchangeRate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class FeeCalculator {

    private FeeCalculator() {}

    public record Rules(
        BigDecimal feeRate,
        BigDecimal fixedFeeXaf,
        BigDecimal taxRate,
        BigDecimal commissionRate
    ) {
        public Rules {
            fraction(feeRate);
            fraction(taxRate);
            fraction(commissionRate);
            Objects.requireNonNull(fixedFeeXaf);

            if (fixedFeeXaf.signum() < 0) {
                throw new IllegalArgumentException(
                    "Frais fixes négatifs."
                );
            }
        }

        public static Rules defaults() {
            return new Rules(
                new BigDecimal("0.025"),
                new BigDecimal("100"),
                new BigDecimal("0.1925"),
                new BigDecimal("0.01")
            );
        }
    }

    public record Quote(
        String source,
        String target,
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal converted,
        BigDecimal proportionalFee,
        BigDecimal fixedFee,
        BigDecimal totalFees,
        BigDecimal tax,
        BigDecimal commission,
        BigDecimal debit,
        BigDecimal credit
    ) {}

    private static void fraction(BigDecimal value) {
        Objects.requireNonNull(value);

        if (value.signum() < 0 ||
            value.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException(
                "Le taux doit être compris entre 0 et 1."
            );
        }
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    public static Quote calculate(
        BigDecimal amount,
        ExchangeRate rate,
        BigDecimal xafToSource,
        Rules rules,
        boolean merchant
    ) {
        Objects.requireNonNull(amount);
        Objects.requireNonNull(rate);
        Objects.requireNonNull(xafToSource);
        Objects.requireNonNull(rules);

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être positif."
            );
        }

        try {
            amount = amount.setScale(
                2, RoundingMode.UNNECESSARY
            );
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException(
                "Deux décimales maximum.", e
            );
        }

        if (xafToSource.signum() <= 0) {
            throw new IllegalArgumentException(
                "Taux XAF invalide."
            );
        }

        BigDecimal converted =
            money(rate.convert(amount));

        BigDecimal proportional =
            money(amount.multiply(rules.feeRate()));

        BigDecimal fixed =
            money(rules.fixedFeeXaf().multiply(xafToSource));

        BigDecimal fees = proportional.add(fixed);

        BigDecimal tax =
            money(fees.multiply(rules.taxRate()));

        BigDecimal commission = merchant
            ? money(converted.multiply(rules.commissionRate()))
            : money(BigDecimal.ZERO);

        BigDecimal credit = converted.subtract(commission);

        if (credit.signum() <= 0) {
            throw new IllegalArgumentException(
                "Le crédit final doit être positif."
            );
        }

        BigDecimal debit = amount.add(fees).add(tax);

        return new Quote(
            rate.source(), rate.target(), amount,
            rate.rate(), converted, proportional,
            fixed, fees, tax, commission, debit, credit
        );
    }
}