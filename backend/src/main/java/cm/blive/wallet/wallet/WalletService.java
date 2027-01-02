package cm.blive.wallet.wallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {

    private static final Set<String> CURRENCIES =
            Set.of("XAF", "USD", "EUR", "NGN");

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Transactional
    public void createWalletsForUser(Long userId) {
        for (String currency : CURRENCIES) {
            if (!walletRepository
                    .existsByUserIdAndCurrency(userId, currency)) {
                walletRepository.save(new Wallet(userId, currency));
            }
        }
    }

    @Transactional
    public Wallet find(Long userId, String currency) {
        if (!CURRENCIES.contains(currency)) {
            throw new IllegalArgumentException(
                    "Devise non prise en charge."
            );
        }

        return walletRepository
                .findByUserIdAndCurrency(userId, currency)
                .orElseGet(() -> walletRepository.save(
                        new Wallet(userId, currency)
                ));
    }

    @Transactional
    public List<Wallet> balances(Long userId) {
        createWalletsForUser(userId);
        return walletRepository
                .findByUserIdOrderByCurrencyAsc(userId);
    }

    @Transactional
    public Wallet deposit(
            Long userId, String currency, BigDecimal amount
    ) {
        Wallet wallet = find(userId, currency);
        wallet.credit(amount);
        return walletRepository.save(wallet);
    }
}
