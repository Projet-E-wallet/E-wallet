package cm.blive.wallet.controller;

import cm.blive.wallet.calc.FeeCalculator;
import cm.blive.wallet.rate.ExchangeRate;
import cm.blive.wallet.rate.RateService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/devis")
public class DevisController {

    private final JdbcTemplate jdbcTemplate;

    public DevisController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record DevisRequest(
        BigDecimal amount,
        String source,
        String target,
        boolean merchant
    ) {}

    @PostMapping
    public FeeCalculator.Quote createQuote(
        @RequestBody DevisRequest request
    ) {
        List<ExchangeRate> rates = jdbcTemplate.query(
            """
            SELECT from_currency, to_currency,
                   rate, created_at
            FROM exchange_rates
            """,
            (rs, rowNum) -> new ExchangeRate(
                rs.getString("from_currency"),
                rs.getString("to_currency"),
                rs.getBigDecimal("rate"),
                rs.getTimestamp("created_at").toLocalDateTime()
            )
        );

        Map<String, BigDecimal> settings = new HashMap<>();

        jdbcTemplate.query(
            "SELECT name, value FROM settings",
            rs -> {
                settings.put(
                    rs.getString("name"),
                    rs.getBigDecimal("value")
                );
            }
        );

        FeeCalculator.Rules rules = new FeeCalculator.Rules(
            settings.get("fee_percent"),
            settings.get("fee_fixed_xaf"),
            settings.get("tax_percent"),
            settings.get("commission_percent")
        );

        RateService service = new RateService(rates, rules);

        if (request.amount() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Le montant est obligatoire."
            );
        }

        try {
            return service.quote(
                request.amount(),
                request.source(),
                request.target(),
                LocalDateTime.now(),
                request.merchant()
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                e.getMessage(),
                e
            );
        }
    }
}