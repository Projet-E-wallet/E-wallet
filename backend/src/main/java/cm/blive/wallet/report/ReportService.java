package cm.blive.wallet.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportService {

    public record Operation(
        Long id,
        Long senderId,
        Long receiverId,
        String sourceCurrency,
        String targetCurrency,
        BigDecimal amount,
        BigDecimal rate,
        BigDecimal fee,
        BigDecimal tax,
        BigDecimal commission,
        BigDecimal totalPaid,
        BigDecimal receivedAmount,
        String type,
        String status,
        LocalDateTime createdAt
    ) {}

    public record HistoryLine(
        Long id,
        LocalDateTime date,
        String type,
        String direction,
        Long otherUserId,
        String amount,
        String currency,
        String status
    ) {}

    public record Report(
        int count,
        Map<String, BigDecimal> amounts,
        Map<String, BigDecimal> fees,
        Map<String, BigDecimal> taxes,
        Map<String, BigDecimal> commissions
    ) {}

    public List<HistoryLine> history(
        List<Operation> operations, Long userId
    ) {
        return operations.stream()
            .filter(o -> belongsTo(o, userId))
            .sorted(Comparator
                .comparing(Operation::createdAt)
                .reversed())
            .map(o -> line(o, userId))
            .toList();
    }

    public Operation receipt(
        List<Operation> operations, Long id, Long userId
    ) {
        return operations.stream()
            .filter(o -> o.id().equals(id))
            .filter(o -> belongsTo(o, userId))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Reçu introuvable."
            ));
    }

    public Report report(
        List<Operation> operations,
        LocalDate from,
        LocalDate to
    ) {
        Map<String, BigDecimal> amounts = new TreeMap<>();
        Map<String, BigDecimal> fees = new TreeMap<>();
        Map<String, BigDecimal> taxes = new TreeMap<>();
        Map<String, BigDecimal> commissions = new TreeMap<>();
        int count = 0;

        for (Operation o : operations) {
            LocalDate day = o.createdAt().toLocalDate();

            if (!"COMPLETED".equals(o.status())
                || day.isBefore(from)
                || day.isAfter(to)) {
                continue;
            }

            count++;
            add(amounts, o.sourceCurrency(), o.amount());
            add(fees, o.sourceCurrency(), o.fee());
            add(taxes, o.sourceCurrency(), o.tax());
            add(commissions, o.targetCurrency(),
                o.commission());
        }

        return new Report(
            count, amounts, fees, taxes, commissions
        );
    }

    private boolean belongsTo(Operation o, Long userId) {
        return o.senderId().equals(userId)
            || o.receiverId().equals(userId);
    }

    private HistoryLine line(Operation o, Long userId) {
        boolean sent = o.senderId().equals(userId);

        BigDecimal amount = sent
            ? o.totalPaid()
            : o.receivedAmount();

        return new HistoryLine(
            o.id(),
            o.createdAt(),
            o.type(),
            sent ? "ENVOI" : "RECEPTION",
            sent ? o.receiverId() : o.senderId(),
            amount.toPlainString(),
            sent ? o.sourceCurrency() : o.targetCurrency(),
            o.status()
        );
    }

    private void add(
        Map<String, BigDecimal> totals,
        String currency,
        BigDecimal value
    ) {
        totals.merge(currency, value, BigDecimal::add);
    }
}
