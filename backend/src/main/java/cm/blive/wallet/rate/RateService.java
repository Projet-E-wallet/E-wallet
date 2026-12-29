package cm.blive.wallet.rate;

import cm.blive.wallet.calc.FeeCalculator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class RateService {

    private final List<ExchangeRate> rates;
    private final FeeCalculator.Rules rules;

    public RateService(List<ExchangeRate> rates,
                       FeeCalculator.Rules rules) {
        this.rates = new ArrayList<>(Objects.requireNonNull(rates));
        this.rules = Objects.requireNonNull(rules);
    }

    private ExchangeRate direct(String source, String target,
                                LocalDateTime at) {
        return rates.stream()
            .filter(r -> r.source().equals(source)
                && r.target().equals(target)
                && !r.effectiveFrom().isAfter(at))
            .max(Comparator.comparing(ExchangeRate::effectiveFrom))
            .orElse(null);
    }

    private BigDecimal xafLeg(String source, String target,
                              LocalDateTime at) {
        ExchangeRate direct = direct(source, target, at);

        if (direct != null) {
            return direct.rate();
        }

        ExchangeRate inverse = direct(target, source, at);

        if (inverse != null) {
            return BigDecimal.ONE.divide(
                inverse.rate(), ExchangeRate.PRECISION
            );
        }

        throw new IllegalArgumentException(
            "Taux de change indisponible."
        );
    }

    public ExchangeRate rate(String source, String target,
                             LocalDateTime at) {
        source = ExchangeRate.currency(source);
        target = ExchangeRate.currency(target);
        Objects.requireNonNull(at);

        if (source.equals(target)) {
            return new ExchangeRate(
                source, target, BigDecimal.ONE, at
            );
        }

        BigDecimal value;

        if (source.equals("XAF") || target.equals("XAF")) {
            value = xafLeg(source, target, at);
        } else {
            value = xafLeg(source, "XAF", at)
                .multiply(
                    xafLeg("XAF", target, at),
                    ExchangeRate.PRECISION
                );
        }

        return new ExchangeRate(source, target, value, at);
    }

    public FeeCalculator.Quote quote(
        BigDecimal amount, String source, String target,
        LocalDateTime at, boolean merchant
    ) {
        ExchangeRate rate = rate(source, target, at);
        BigDecimal xafToSource = rate("XAF", rate.source(), at).rate();

        return FeeCalculator.calculate(
            amount, rate, xafToSource, rules, merchant
        );
    }
}