package cm.blive.wallet.wallet;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WalletService {

    private static final Set<String> CURRENCIES =
        Set.of("XAF", "USD", "EUR", "NGN");

    private final List<Wallet> wallets = new ArrayList<>();

    public Wallet find(Long userId, String currency) {
        if (!CURRENCIES.contains(currency)) {
            throw new IllegalArgumentException(
                "Devise non prise en charge."
            );
        }

        for (Wallet w : wallets) {
            if (w.getUserId().equals(userId)
                && w.getCurrency().equals(currency)) {
                return w;
            }
        }

        Wallet wallet = new Wallet(userId, currency);
        wallets.add(wallet);
        return wallet;
    }

    public List<Wallet> balances(Long userId) {
        return wallets.stream()
            .filter(w -> w.getUserId().equals(userId))
            .toList();
    }

    public Wallet deposit(
        Long userId, String currency, BigDecimal amount
    ) {
        Wallet wallet = find(userId, currency);
        wallet.credit(amount);
        return wallet;
    }
}
