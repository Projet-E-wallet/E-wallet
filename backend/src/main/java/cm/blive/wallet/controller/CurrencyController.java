package cm.blive.wallet.controller;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/currencies")
public class CurrencyController {

    private final JdbcTemplate jdbcTemplate;

    public CurrencyController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record Currency(String code, String name) {}

    @GetMapping
    public List<Currency> getCurrencies() {
        String sql = "SELECT code, name FROM currencies ORDER BY code";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new Currency(
                rs.getString("code"),
                rs.getString("name")
            )
        );
    }
}