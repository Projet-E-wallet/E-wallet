package cm.blive.wallet.report;

import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ReportController {

    private final JdbcTemplate jdbcTemplate;
    private final ReportService service = new ReportService();

    public ReportController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/api/transactions")
    public List<ReportService.HistoryLine> historique(
        Principal principal
    ) {
        return service.history(
            operations(), userId(principal)
        );
    }

    @GetMapping("/api/transactions/{id}/recu")
    public ReportService.Operation recu(
        @PathVariable("id") Long id,
        Principal principal
    ) {
        try {
            return service.receipt(
                operations(), id, userId(principal)
            );
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, e.getMessage(), e
            );
        }
    }

    @GetMapping("/api/admin/rapports")
    public ReportService.Report rapport(
        @RequestParam("from")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate from,
        @RequestParam("to")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate to,
        HttpServletRequest request
    ) {
        if (!request.isUserInRole("ADMIN")) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Reserve a l'administrateur"
            );
        }
        return service.report(operations(), from, to);
    }

    private Long userId(Principal principal) {
        return jdbcTemplate.queryForObject(
            "SELECT id FROM users WHERE email = ?",
            Long.class,
            principal.getName()
        );
    }

    private List<ReportService.Operation> operations() {
        String sql = """
            SELECT id, sender_id, receiver_id,
                   source_currency, target_currency,
                   amount, rate, fee, tax, commission,
                   total_paid, received_amount,
                   type, status, created_at
            FROM transactions
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
            new ReportService.Operation(
                rs.getLong("id"),
                rs.getLong("sender_id"),
                rs.getLong("receiver_id"),
                rs.getString("source_currency"),
                rs.getString("target_currency"),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("rate"),
                rs.getBigDecimal("fee"),
                rs.getBigDecimal("tax"),
                rs.getBigDecimal("commission"),
                rs.getBigDecimal("total_paid"),
                rs.getBigDecimal("received_amount"),
                rs.getString("type"),
                rs.getString("status"),
                rs.getTimestamp("created_at")
                    .toLocalDateTime()
            )
        );
    }
}
