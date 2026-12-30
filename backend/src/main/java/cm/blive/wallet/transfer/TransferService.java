package cm.blive.wallet.transfer;

import cm.blive.wallet.transaction.Transaction;
import cm.blive.wallet.transaction.Transaction.StatutTransaction;
import cm.blive.wallet.transaction.Transaction.TypeTransaction;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Mon service de transfert : je calcule le devis, je verifie les soldes,
 * j'execute le debit/credit de facon atomique et je gere l'annulation admin.
 */
public class TransferService {

    // Devises acceptees dans le TP (avec NGN si active pour la reception)[span_3](start_span)[span_3](end_span)[span_4](start_span)[span_4](end_span)[span_5](start_span)[span_5](end_span)
    private static final Set<String> DEVISES_SUPPORTEES = Set.of("XAF", "USD", "EUR", "NGN");

    // Parametres de calcul imposes par le cahier des charges[span_6](start_span)[span_6](end_span)[span_7](start_span)[span_7](end_span)
    private static final BigDecimal TAUX_FRAIS_PROP = new BigDecimal("0.025"); // 2,5%
    private static final BigDecimal FRAIS_FIXES_XAF = new BigDecimal("100");    // 100 XAF
    private static final BigDecimal TAUX_TAXE = new BigDecimal("0.1925");       // 19,25%

    // Stockage temporaire en memoire (je brancherai la base ensuite lors de l'integration)
    private final Map<String, Transaction> transactionsParId = new ConcurrentHashMap<>();
    private final Map<String, String> idempotenceIndex = new ConcurrentHashMap<>();

    // Je retrouve une transaction deja validee si la meme cle d'idempotence revient
    public Transaction trouverParCleIdempotence(String cleIdempotence) {
        if (cleIdempotence == null || cleIdempotence.isBlank()) {
            return null;
        }
        String txId = idempotenceIndex.get(cleIdempotence);
        return txId != null ? transactionsParId.get(txId) : null;
    }

    // J'enregistre la transaction et j'indexe sa cle uniquement si elle a reussi
    public void enregistrerTransaction(Transaction tx) {
        Objects.requireNonNull(tx, "Transaction requise");
        transactionsParId.put(tx.getId(), tx);
        if (tx.getCleIdempotence() != null && !tx.getCleIdempotence().isBlank()
                && tx.getStatut() == StatutTransaction.REUSSI) {
            idempotenceIndex.putIfAbsent(tx.getCleIdempotence(), tx.getId());
        }
    }

    // Je simule le transfert pour afficher le devis avant confirmation
    public DevisTransfert simulerTransfert(
            Long idExpediteur,
            Long idDestinataire,
            BigDecimal montantSource,
            String deviseSource,
            String deviseCible,
            BigDecimal tauxChange
    ) {
        validerParametresDeBase(idExpediteur, idDestinataire, montantSource, deviseSource, deviseCible);

        String src = deviseSource.toUpperCase();
        String dst = deviseCible.toUpperCase();
        BigDecimal tauxEffectif = src.equals(dst) ? BigDecimal.ONE : validerTaux(tauxChange);

        // Calcul des frais, de la taxe et du debit total cote expediteur
        BigDecimal fraisProportionnels = montantSource.multiply(TAUX_FRAIS_PROP).setScale(2, RoundingMode.HALF_UP);
        BigDecimal fraisFixes = calculerFraisFixesDansDeviseSource(src, dst, tauxEffectif);
        BigDecimal fraisTotaux = fraisProportionnels.add(fraisFixes).setScale(2, RoundingMode.HALF_UP);

        BigDecimal montantTaxe = fraisTotaux.multiply(TAUX_TAXE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal debitTotal = montantSource.add(fraisTotaux).add(montantTaxe).setScale(2, RoundingMode.HALF_UP);
        BigDecimal montantCible = convertirMontant(montantSource, src, dst, tauxEffectif);

        return new DevisTransfert(
                montantSource.setScale(2, RoundingMode.HALF_UP),
                src,
                montantCible,
                dst,
                tauxEffectif,
                fraisProportionnels,
                fraisFixes,
                fraisTotaux,
                TAUX_TAXE,
                montantTaxe,
                debitTotal
        );
    }

    // J'execute le transfert : si le credit echoue, je compense pour ne rien laisser a moitie
    public Transaction effectuerTransfert(
            Long idExpediteur,
            Long idDestinataire,
            BigDecimal montantSource,
            String deviseSource,
            String deviseCible,
            BigDecimal tauxChange,
            String cleIdempotence,
            WalletPort walletPort
    ) {
        Objects.requireNonNull(walletPort, "Le port de portefeuilles est requis");

        Transaction existante = trouverParCleIdempotence(cleIdempotence);
        if (existante != null) {
            return existante;
        }

        Transaction tx = new Transaction();
        tx.setIdUtilisateurExpediteur(idExpediteur);
        tx.setIdUtilisateurDestinataire(idDestinataire);
        tx.setTypeTransaction(TypeTransaction.TRANSFERT);
        tx.setDeviseSource(deviseSource != null ? deviseSource.toUpperCase() : null);
        tx.setDeviseCible(deviseCible != null ? deviseCible.toUpperCase() : null);
        tx.setMontantSource(montantSource);
        tx.setCleIdempotence(cleIdempotence);

        try {
            DevisTransfert devis = simulerTransfert(
                    idExpediteur, idDestinataire, montantSource, deviseSource, deviseCible, tauxChange
            );

            // Je fige toutes les valeurs calculees dans l'objet Transaction
            tx.setTauxDeChangeUtilise(devis.tauxUtilise());
            tx.setFraisProportionnels(devis.fraisProportionnels());
            tx.setFraisFixes(devis.fraisFixes());
            tx.setFraisTotaux(devis.fraisTotaux());
            tx.setTauxDeTaxe(devis.tauxTaxe());
            tx.setMontantTaxe(devis.montantTaxe());
            tx.setTauxCommission(BigDecimal.ZERO);
            tx.setMontantCommission(BigDecimal.ZERO);
            tx.setDebitExpediteur(devis.debitTotal());
            tx.setCreditDestinataire(devis.montantCible());
            tx.setMontantCible(devis.montantCible());

            if (!walletPort.existePortefeuille(idExpediteur, devis.deviseSource())
                    || !walletPort.existePortefeuille(idDestinataire, devis.deviseCible())) {
                throw new IllegalArgumentException("Portefeuille expediteur ou destinataire introuvable");
            }

            BigDecimal soldeExpediteur = walletPort.lireSolde(idExpediteur, devis.deviseSource());
            if (soldeExpediteur.compareTo(devis.debitTotal()) < 0) {
                throw new IllegalStateException("Solde insuffisant pour couvrir le montant, les frais et la taxe");
            }

            walletPort.debiter(idExpediteur, devis.deviseSource(), devis.debitTotal());
            try {
                walletPort.crediter(idDestinataire, devis.deviseCible(), devis.montantCible());
            } catch (RuntimeException e) {
                // Rollback manuel : je recrédite l'expediteur si le credit destinataire echoue
                walletPort.crediter(idExpediteur, devis.deviseSource(), devis.debitTotal());
                throw e;
            }

            tx.setStatut(StatutTransaction.REUSSI);
            enregistrerTransaction(tx);
            return tx;
        } catch (RuntimeException ex) {
            tx.setStatut(StatutTransaction.ECHOUE);
            tx.setMotifEchecOuAnnulation(ex.getMessage());
            transactionsParId.put(tx.getId(), tx);
            throw ex;
        }
    }

    // Annulation admin : je reprends le credit au destinataire et je rembourse l'expediteur
    public synchronized Transaction annulerTransactionParAdmin(String transactionId, String motif, WalletPort walletPort) {
        Objects.requireNonNull(walletPort, "Le port de portefeuilles est requis");

        Transaction tx = transactionsParId.get(transactionId);
        if (tx == null) {
            throw new IllegalArgumentException("Transaction introuvable : " + transactionId);
        }
        if (tx.getStatut() != StatutTransaction.REUSSI) {
            throw new IllegalStateException("Seule une transaction REUSSIE peut etre annulee");
        }

        BigDecimal soldeDest = walletPort.lireSolde(tx.getIdUtilisateurDestinataire(), tx.getDeviseCible());
        if (soldeDest.compareTo(tx.getCreditDestinataire()) < 0) {
            throw new IllegalStateException("Impossible d'annuler : solde du destinataire insuffisant");
        }

        walletPort.debiter(tx.getIdUtilisateurDestinataire(), tx.getDeviseCible(), tx.getCreditDestinataire());
        try {
            walletPort.crediter(tx.getIdUtilisateurExpediteur(), tx.getDeviseSource(), tx.getDebitExpediteur());
        } catch (RuntimeException e) {
            // Compensation inverse si le remboursement echoue
            walletPort.crediter(tx.getIdUtilisateurDestinataire(), tx.getDeviseCible(), tx.getCreditDestinataire());
            throw e;
        }

        tx.setStatut(StatutTransaction.ANNULEE);
        tx.setMotifEchecOuAnnulation(motif != null && !motif.isBlank() ? motif : "Annulee par administrateur");
        return tx;
    }

    public List<Transaction> listerTransactions() {
        return List.copyOf(transactionsParId.values());
    }

    private void validerParametresDeBase(
            Long idExpediteur,
            Long idDestinataire,
            BigDecimal montantSource,
            String deviseSource,
            String deviseCible
    ) {
        if (idExpediteur == null || idDestinataire == null || idExpediteur.equals(idDestinataire)) {
            throw new IllegalArgumentException("Expediteur ou destinataire invalide");
        }
        if (montantSource == null || montantSource.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant doit etre strictement positif");
        }
        if (deviseSource == null || deviseCible == null) {
            throw new IllegalArgumentException("Les devises source et cible sont obligatoires");
        }
        String src = deviseSource.toUpperCase();
        String dst = deviseCible.toUpperCase();
        if (!DEVISES_SUPPORTEES.contains(src) || !DEVISES_SUPPORTEES.contains(dst)) {
            throw new IllegalArgumentException("Devise non prise en charge");
        }
    }

    private BigDecimal validerTaux(BigDecimal tauxChange) {
        if (tauxChange == null || tauxChange.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le taux de change doit etre strictement positif");
        }
        return tauxChange;
    }

    private BigDecimal calculerFraisFixesDansDeviseSource(String src, String dst, BigDecimal taux) {
        if ("XAF".equals(src)) {
            return FRAIS_FIXES_XAF.setScale(2, RoundingMode.HALF_UP);
        }
        if ("XAF".equals(dst) && taux.compareTo(BigDecimal.ZERO) > 0) {
            return FRAIS_FIXES_XAF.divide(taux, 2, RoundingMode.HALF_UP);
        }
        // Si aucune des deux devises n'est XAF, je laisse 0.00 par defaut (a preciser dans le rapport)
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal convertirMontant(BigDecimal montant, String src, String dst, BigDecimal taux) {
        if (src.equals(dst)) {
            return montant.setScale(2, RoundingMode.HALF_UP);
        }
        // J'applique la convention XAF -> devise (division), comme 10 000 XAF / 600 = 16,67 USD[span_8](start_span)[span_8](end_span)[span_9](start_span)[span_9](end_span)
        if ("XAF".equals(src) && ("USD".equals(dst) || "EUR".equals(dst) || "NGN".equals(dst))) {
            return montant.divide(taux, 2, RoundingMode.HALF_UP);
        }
        return montant.multiply(taux).setScale(2, RoundingMode.HALF_UP);
    }

    // Interface utilisee pour parler au module Wallet de Yannick sans dependance directe
    public interface WalletPort {
        boolean existePortefeuille(Long userId, String devise);
        BigDecimal lireSolde(Long userId, String devise);
        void debiter(Long userId, String devise, BigDecimal montant);
        void crediter(Long userId, String devise, BigDecimal montant);
    }

    public record DevisTransfert(
            BigDecimal montantSource,
            String deviseSource,
            BigDecimal montantCible,
            String deviseCible,
            BigDecimal tauxUtilise,
            BigDecimal fraisProportionnels,
            BigDecimal fraisFixes,
            BigDecimal fraisTotaux,
            BigDecimal tauxTaxe,
            BigDecimal montantTaxe,
            BigDecimal debitTotal
    ) {}
}