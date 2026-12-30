package cm.blive.wallet.wallet;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Wallet {

    private final Long userId;
    private final String currency;
    private BigDecimal balance = new BigDecimal("0.00");

    public Wallet(Long userId, String currency) {
        this.userId = userId;
        this.currency = currency;
    }

    public Long getUserId() {
        return userId;
    }

    public String getCurrency() {
        return currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void credit(BigDecimal amount) {
        balance = balance.add(check(amount));
    }

    public void debit(BigDecimal amount) {
        BigDecimal value = check(amount);

        if (balance.compareTo(value) < 0) {
            throw new IllegalArgumentException(
                "Solde insuffisant."
            );
        }

        balance = balance.subtract(value);
    }

    private BigDecimal check(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être positif."
            );
        }

        return amount.setScale(2, RoundingMode.HALF_UP);
    }
}
