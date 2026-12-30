package cm.blive.wallet.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @GetMapping
    public List<Rate> getRates() {
        String sql = """
            SELECT id, from_currency, to_currency,
                   rate, created_at
            FROM exchange_rates
            ORDER BY created_at DESC, id DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Rate(
                rs.getLong("id"),
                rs.getString("from_currency"),
                rs.getString("to_currency"),
                rs.getBigDecimal("rate"),
                rs.getTimestamp("created_at").toLocalDateTime()
            )
        );
    }
}