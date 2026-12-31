package cm.blive.wallet.merchant;

import cm.blive.wallet.transaction.Transaction;
import cm.blive.wallet.transaction.Transaction.StatutTransaction;
import cm.blive.wallet.transaction.Transaction.TypeTransaction;
import cm.blive.wallet.transfer.TransferService;
import cm.blive.wallet.transfer.TransferService.DevisTransfert;
import cm.blive.wallet.transfer.TransferService.WalletPort;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Mon service de paiement commercant : je calcule la commission (1% par defaut),
 * je debite le client, je credite le commercant et j'enregistre l'operation dans TransferService.
 */
public class MerchantService {

    public static final BigDecimal TAUX_COMMISSION_DEFAUT = new BigDecimal("0.01"); // 1%[span_10](start_span)[span_10](end_span)[span_11](start_span)[span_11](end_span)

    private final TransferService transferService;

    public MerchantService(TransferService transferService) {
        this.transferService = Objects.requireNonNull(transferService, "TransferService est requis");
    }

    public Transaction payerCommercant(
            Long idClient,
            Long idCommercant,
            BigDecimal montantSource,
            String deviseSource,
            String deviseCible,
            BigDecimal tauxChange,
            BigDecimal tauxCommission,
            boolean commissionDeduiteDuVersement,
            String cleIdempotence,
            WalletPort walletPort
    ) {
        Objects.requireNonNull(walletPort, "Le port de portefeuilles est requis");

        // Je verifie d'abord l'idempotence pour eviter de faire payer deux fois le client
        Transaction existante = transferService.trouverParCleIdempotence(cleIdempotence);
        if (existante != null) {
            return existante;
        }

        BigDecimal tauxCom = (tauxCommission != null) ? tauxCommission : TAUX_COMMISSION_DEFAUT;
        if (tauxCom.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le taux de commission ne peut pas etre negatif");
        }

        // Je reutilise la simulation de TransferService pour garder les memes frais et taxes
        DevisTransfert devis = transferService.simulerTransfert(
                idClient, idCommercant, montantSource, deviseSource, deviseCible, tauxChange
        );

        BigDecimal montantCommission = devis.montantCible()
                .multiply(tauxCom)
                .setScale(2, RoundingMode.HALF_UP);

        // Je choisis si la commission est retenue sur le versement du commercant ou non
        BigDecimal versementCommercant = commissionDeduiteDuVersement
                ? devis.montantCible().subtract(montantCommission).max(BigDecimal.ZERO)
                : devis.montantCible();

        Transaction tx = new Transaction();
        tx.setIdUtilisateurExpediteur(idClient);
        tx.setIdUtilisateurDestinataire(idCommercant);
        tx.setTypeTransaction(TypeTransaction.PAIEMENT);
        tx.setMontantSource(devis.montantSource());
        tx.setDeviseSource(devis.deviseSource());
        tx.setMontantCible(devis.montantCible());
        tx.setDeviseCible(devis.deviseCible());
        tx.setTauxDeChangeUtilise(devis.tauxUtilise());
        tx.setFraisProportionnels(devis.fraisProportionnels());
        tx.setFraisFixes(devis.fraisFixes());
        tx.setFraisTotaux(devis.fraisTotaux());
        tx.setTauxDeTaxe(devis.tauxTaxe());
        tx.setMontantTaxe(devis.montantTaxe());
        tx.setTauxCommission(tauxCom);
        tx.setMontantCommission(montantCommission);
        tx.setDebitExpediteur(devis.debitTotal());
        tx.setCreditDestinataire(versementCommercant);
        tx.setCleIdempotence(cleIdempotence);

        try {
            if (!walletPort.existePortefeuille(idClient, devis.deviseSource())
                    || !walletPort.existePortefeuille(idCommercant, devis.deviseCible())) {
                throw new IllegalArgumentException("Portefeuille client ou commercant introuvable");
            }

            BigDecimal soldeClient = walletPort.lireSolde(idClient, devis.deviseSource());
            if (soldeClient.compareTo(devis.debitTotal()) < 0) {
                throw new IllegalStateException("Solde client insuffisant pour le paiement");
            }

            walletPort.debiter(idClient, devis.deviseSource(), devis.debitTotal());
            try {
                walletPort.crediter(idCommercant, devis.deviseCible(), versementCommercant);
            } catch (RuntimeException e) {
                // Rollback manuel si le versement au commercant echoue
                walletPort.crediter(idClient, devis.deviseSource(), devis.debitTotal());
                throw e;
            }

            tx.setStatut(StatutTransaction.REUSSI);
            transferService.enregistrerTransaction(tx);
            return tx;
        } catch (RuntimeException ex) {
            tx.setStatut(StatutTransaction.ECHOUE);
            tx.setMotifEchecOuAnnulation(ex.getMessage());
            transferService.enregistrerTransaction(tx);
            throw ex;
        }
    }
}