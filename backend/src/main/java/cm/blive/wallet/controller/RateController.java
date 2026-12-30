package cm.blive.wallet.controller;

import cm.blive.wallet.rate.ExchangeRate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/rates")
public class RateController {

    private final JdbcTemplate jdbcTemplate;

    public RateController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Rate(
        long id,
        String fromCurrency,
        String toCurrency,
        BigDecimal rate,
        LocalDateTime createdAt
    ) {}

    public record RateRequest(
        String fromCurrency,
        String toCurrency,
        BigDecimal rate
    ) {}

    private final RowMapper<Rate> mapper = (rs, rowNum) ->
        new Rate(
            rs.getLong("id"),
            rs.getString("from_currency"),
            rs.getString("to_currency"),
            rs.getBigDecimal("rate"),
            rs.getTimestamp("created_at").toLocalDateTime()
        );

    @GetMapping
    public List<Rate> getRates() {
        return jdbcTemplate.query("""
            SELECT id, from_currency, to_currency, rate, created_at
            FROM exchange_rates
            ORDER BY from_currency, to_currency
            """, mapper);
    }

    @PutMapping
    public Rate saveRate(@RequestBody RateRequest request) {
        String source;
        String target;
        BigDecimal rate = request.rate();

        try {
            source = ExchangeRate.currency(request.fromCurrency());
            target = ExchangeRate.currency(request.toCurrency());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, e.getMessage()
            );
        }

        if (source.equals(target) || rate == null ||
            rate.signum() <= 0 || rate.scale() > 8 ||
            rate.compareTo(new BigDecimal("10000000000")) >= 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Paire ou taux invalide."
            );
        }

        return jdbcTemplate.queryForObject("""
            INSERT INTO exchange_rates
                (from_currency, to_currency, rate)
            VALUES (?, ?, ?)
            ON CONFLICT (from_currency, to_currency)
            DO UPDATE SET rate = EXCLUDED.rate
            RETURNING id, from_currency, to_currency,
                      rate, created_at
            """, mapper, source, target, rate);
    }
}