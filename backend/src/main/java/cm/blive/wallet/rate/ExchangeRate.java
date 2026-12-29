package cm.blive.wallet.rate;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public record ExchangeRate(
    String source,
    String target,
    BigDecimal rate,
    LocalDateTime effectiveFrom
) {
    public static final MathContext PRECISION =
        MathContext.DECIMAL128;

    private static final Set<String> CURRENCIES =
        Set.of("XAF", "USD", "EUR", "NGN");

    public ExchangeRate {
        source = currency(source);
        target = currency(target);

        Objects.requireNonNull(rate);
        Objects.requireNonNull(effectiveFrom);

        if (rate.signum() <= 0) {
            throw new IllegalArgumentException(
                "Le taux doit être positif."
            );
        }

        if (source.equals(target)
            && rate.compareTo(BigDecimal.ONE) != 0) {
            throw new IllegalArgumentException(
                "Le taux doit être 1 pour une même devise."
            );
        }
    }

    public static String currency(String value) {
        if (value == null) {
            throw new IllegalArgumentException(
                "Devise manquante."
            );
        }

        String code = value.trim().toUpperCase(Locale.ROOT);

        if (!CURRENCIES.contains(code)) {
            throw new IllegalArgumentException(
                "Devise non prise en charge."
            );
        }

        return code;
    }

    public BigDecimal convert(BigDecimal amount) {
        Objects.requireNonNull(amount);

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                "Montant négatif."
            );
        }

        return amount.multiply(rate, PRECISION);
    }
}