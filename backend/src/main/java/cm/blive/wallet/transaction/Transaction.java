package cm.blive.wallet.transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Modele d'une transaction (transfert ou paiement commercant).
 * J'ai garde l'historique des taux, frais, taxes et commissions au moment de l'operation
 * pour que les recus et rapports restent fideles (FR-09, BNF 7).
 */
public class Transaction {

    // Les deux types d'operations que je gere dans mon module
    public enum TypeTransaction {
        TRANSFERT,
        PAIEMENT
    }

    // Etats possibles pour suivre le cycle de vie d'une operation
    public enum StatutTransaction {
        EN_COURS,
        REUSSI,
        ECHOUE,
        ANNULEE
    }

    private String id;
    private Long idUtilisateurExpediteur;
    private Long idUtilisateurDestinataire;
    private TypeTransaction typeTransaction;

    private BigDecimal montantSource;
    private String deviseSource;
    private BigDecimal montantCible;
    private String deviseCible;

    private BigDecimal tauxDeChangeUtilise;
    private BigDecimal fraisProportionnels;
    private BigDecimal fraisFixes;
    private BigDecimal fraisTotaux;

    private BigDecimal tauxDeTaxe;
    private BigDecimal montantTaxe;

    private BigDecimal tauxCommission;
    private BigDecimal montantCommission;

    private BigDecimal debitExpediteur;
    private BigDecimal creditDestinataire;

    // Cle d'idempotence pour eviter un double debit en cas de double clic
    private String cleIdempotence;
    private StatutTransaction statut;
    private String motifEchecOuAnnulation;
    private LocalDateTime dateCreation;

    public Transaction() {
        // Je genere un identifiant unique et j'initialise l'etat par defaut
        this.id = UUID.randomUUID().toString();
        this.dateCreation = LocalDateTime.now();
        this.statut = StatutTransaction.EN_COURS;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Long getIdUtilisateurExpediteur() { return idUtilisateurExpediteur; }
    public void setIdUtilisateurExpediteur(Long idUtilisateurExpediteur) { this.idUtilisateurExpediteur = idUtilisateurExpediteur; }

    public Long getIdUtilisateurDestinataire() { return idUtilisateurDestinataire; }
    public void setIdUtilisateurDestinataire(Long idUtilisateurDestinataire) { this.idUtilisateurDestinataire = idUtilisateurDestinataire; }

    public TypeTransaction getTypeTransaction() { return typeTransaction; }
    public void setTypeTransaction(TypeTransaction typeTransaction) { this.typeTransaction = typeTransaction; }

    public BigDecimal getMontantSource() { return montantSource; }
    public void setMontantSource(BigDecimal montantSource) { this.montantSource = montantSource; }

    public String getDeviseSource() { return deviseSource; }
    public void setDeviseSource(String deviseSource) { this.deviseSource = deviseSource; }

    public BigDecimal getMontantCible() { return montantCible; }
    public void setMontantCible(BigDecimal montantCible) { this.montantCible = montantCible; }

    public String getDeviseCible() { return deviseCible; }
    public void setDeviseCible(String deviseCible) { this.deviseCible = deviseCible; }

    public BigDecimal getTauxDeChangeUtilise() { return tauxDeChangeUtilise; }
    public void setTauxDeChangeUtilise(BigDecimal tauxDeChangeUtilise) { this.tauxDeChangeUtilise = tauxDeChangeUtilise; }

    public BigDecimal getFraisProportionnels() { return fraisProportionnels; }
    public void setFraisProportionnels(BigDecimal fraisProportionnels) { this.fraisProportionnels = fraisProportionnels; }

    public BigDecimal getFraisFixes() { return fraisFixes; }
    public void setFraisFixes(BigDecimal fraisFixes) { this.fraisFixes = fraisFixes; }

    public BigDecimal getFraisTotaux() { return fraisTotaux; }
    public void setFraisTotaux(BigDecimal fraisTotaux) { this.fraisTotaux = fraisTotaux; }

    public BigDecimal getTauxDeTaxe() { return tauxDeTaxe; }
    public void setTauxDeTaxe(BigDecimal tauxDeTaxe) { this.tauxDeTaxe = tauxDeTaxe; }

    public BigDecimal getMontantTaxe() { return montantTaxe; }
    public void setMontantTaxe(BigDecimal montantTaxe) { this.montantTaxe = montantTaxe; }

    public BigDecimal getTauxCommission() { return tauxCommission; }
    public void setTauxCommission(BigDecimal tauxCommission) { this.tauxCommission = tauxCommission; }

    public BigDecimal getMontantCommission() { return montantCommission; }
    public void setMontantCommission(BigDecimal montantCommission) { this.montantCommission = montantCommission; }

    public BigDecimal getDebitExpediteur() { return debitExpediteur; }
    public void setDebitExpediteur(BigDecimal debitExpediteur) { this.debitExpediteur = debitExpediteur; }

    public BigDecimal getCreditDestinataire() { return creditDestinataire; }
    public void setCreditDestinataire(BigDecimal creditDestinataire) { this.creditDestinataire = creditDestinataire; }

    public String getCleIdempotence() { return cleIdempotence; }
    public void setCleIdempotence(String cleIdempotence) { this.cleIdempotence = cleIdempotence; }

    public StatutTransaction getStatut() { return statut; }
    public void setStatut(StatutTransaction statut) { this.statut = statut; }

    public String getMotifEchecOuAnnulation() { return motifEchecOuAnnulation; }
    public void setMotifEchecOuAnnulation(String motifEchecOuAnnulation) { this.motifEchecOuAnnulation = motifEchecOuAnnulation; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}