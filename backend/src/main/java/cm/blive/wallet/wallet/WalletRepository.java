package cm.blive.wallet.wallet;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletRepository extends JpaRepository<Wallet, Long> {

    Optional<Wallet> findByUserIdAndCurrency(Long userId, String currency);

    List<Wallet> findByUserIdOrderByCurrencyAsc(Long userId);

    boolean existsByUserIdAndCurrency(Long userId, String currency);
}
