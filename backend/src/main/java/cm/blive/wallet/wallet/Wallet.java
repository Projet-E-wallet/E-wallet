package cm.blive.wallet.wallet;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currency;

    @Column(name = "balance", nullable = false, precision = 18, scale = 2)
    private BigDecimal balance = new BigDecimal("0.00");

    public Wallet() {
    }

    public Wallet(Long userId, String currency) {
        this.userId = userId;
        this.currency = currency;
    }

    public Long getId() {
        return id;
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
