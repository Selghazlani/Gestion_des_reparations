package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ticket de réparation (diagramme de classes : Ticket ◆— 1..* Appareil,
 * Client 1 — * Ticket, Reparateur 1 — * Ticket « est responsable de »).
 * Le ticket est la racine : on ajoute / retire les appareils uniquement à travers lui.
 */
@Entity
@Table(name = "ticket")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {

    /** Généré par MySQL (setter utilisé seulement par le DAO en mémoire des tests). */
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTicket;

    @Column(nullable = false, unique = true, length = 20)
    private String codeSuivi;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal coutTotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantPaye;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    /** Identifiant du Reparateur responsable (même type que id_reparateur dans la table caisse). */
    @Column(name = "id_reparateur", nullable = false)
    private Long reparateurId;

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("dateReception ASC")
    private List<Appareil> appareils = new ArrayList<>();

    public Ticket(String codeSuivi, Client client, Long reparateurId, LocalDateTime dateCreation,
                  BigDecimal coutTotal, BigDecimal montantPaye) {
        this.codeSuivi = Objects.requireNonNull(codeSuivi, "codeSuivi");
        this.client = Objects.requireNonNull(client, "Le client est obligatoire");
        if (reparateurId == null || reparateurId <= 0) {
            throw new IllegalArgumentException("Le réparateur responsable est obligatoire");
        }
        this.reparateurId = reparateurId;
        this.dateCreation = dateCreation == null ? LocalDateTime.now() : dateCreation;
        definirCoutTotal(coutTotal == null ? BigDecimal.ZERO : coutTotal);
        if (montantPaye == null || montantPaye.signum() < 0) {
            throw new IllegalArgumentException("Le montant payé ne peut pas être négatif");
        }
        if (montantPaye.compareTo(this.coutTotal) > 0) {
            throw new IllegalArgumentException("L'avance dépasse le coût total");
        }
        this.montantPaye = montantPaye;
    }

    // ---------------- Relation 1-N avec Appareil ----------------

    public void ajouterAppareil(Appareil appareil) {
        Objects.requireNonNull(appareil, "appareil");
        if (estCloture()) {
            throw new IllegalStateException("Ticket clôturé (" + calculerStatutGlobal().getLibelle()
                    + ") : créez un nouveau ticket");
        }
        boolean doublon = !appareil.getNumeroSerie().isEmpty() && appareils.stream()
                .anyMatch(a -> a.getNumeroSerie().equalsIgnoreCase(appareil.getNumeroSerie()));
        if (doublon) {
            throw new IllegalArgumentException("Le n° de série " + appareil.getNumeroSerie()
                    + " est déjà dans ce ticket");
        }
        appareil.rattacherA(this);
        appareils.add(appareil);
    }

    /** Retire un appareil encore en cours / bloqué ; un ticket garde toujours au moins un appareil. */
    public void retirerAppareil(String appareilId) {
        Appareil a = trouverAppareil(appareilId)
                .orElseThrow(() -> new IllegalArgumentException("Appareil introuvable dans ce ticket"));
        if (a.getStatut() != StatutAppareil.EN_COURS && a.getStatut() != StatutAppareil.BLOQUE) {
            throw new IllegalStateException("Impossible de retirer un appareil " + a.getStatut().getLibelle().toLowerCase());
        }
        if (appareils.size() == 1) {
            throw new IllegalStateException("Un ticket doit garder au moins un appareil (annulez le ticket à la place)");
        }
        appareils.remove(a);
    }

    public Optional<Appareil> trouverAppareil(String appareilId) {
        return appareils.stream().filter(a -> a.getIdAppareil().equals(appareilId)).findFirst();
    }

    public List<Appareil> getAppareils() {
        return Collections.unmodifiableList(appareils);
    }

    // ---------------- Calculs ----------------

    public BigDecimal calculerMontantRestant() {
        return coutTotal.subtract(montantPaye);
    }

    /** Encaisse un paiement (avance complémentaire ou solde à la livraison). */
    public void enregistrerPaiement(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }
        if (montant.compareTo(calculerMontantRestant()) > 0) {
            throw new IllegalArgumentException("Le paiement dépasse le reste à payer ("
                    + calculerMontantRestant() + " DH)");
        }
        montantPaye = montantPaye.add(montant);
    }

    /**
     * Annule un paiement déjà compté (utilisé si la recette n'a pas pu être enregistrée
     * dans la caisse, pour garder ticket et caisse cohérents).
     */
    public void annulerPaiement(BigDecimal montant) {
        if (montant == null || montant.signum() <= 0 || montant.compareTo(montantPaye) > 0) {
            throw new IllegalArgumentException("Montant à annuler invalide");
        }
        montantPaye = montantPaye.subtract(montant);
    }

    public void definirCoutTotal(BigDecimal nouveauCout) {
        if (nouveauCout == null || nouveauCout.signum() < 0) {
            throw new IllegalArgumentException("Le coût total ne peut pas être négatif");
        }
        if (montantPaye != null && nouveauCout.compareTo(montantPaye) < 0) {
            throw new IllegalArgumentException("Le coût total ne peut pas être inférieur au montant déjà payé");
        }
        coutTotal = nouveauCout;
    }

    /**
     * Statut global déduit des appareils :
     * tous annulés → ANNULE ; un bloqué → BLOQUE ; un en cours → EN_COURS ;
     * tous livrés (hors annulés) → LIVRE ; sinon → TERMINE (prêt à être récupéré).
     */
    public StatutAppareil calculerStatutGlobal() {
        if (appareils.isEmpty()) return StatutAppareil.EN_COURS;
        List<Appareil> actifs = appareils.stream().filter(a -> a.getStatut() != StatutAppareil.ANNULE).toList();
        if (actifs.isEmpty()) return StatutAppareil.ANNULE;
        if (actifs.stream().anyMatch(a -> a.getStatut() == StatutAppareil.BLOQUE)) return StatutAppareil.BLOQUE;
        if (actifs.stream().anyMatch(a -> a.getStatut() == StatutAppareil.EN_COURS)) return StatutAppareil.EN_COURS;
        if (actifs.stream().allMatch(a -> a.getStatut() == StatutAppareil.LIVRE)) return StatutAppareil.LIVRE;
        return StatutAppareil.TERMINE;
    }

    public boolean estCloture() {
        StatutAppareil s = calculerStatutGlobal();
        return !appareils.isEmpty() && (s == StatutAppareil.LIVRE || s == StatutAppareil.ANNULE);
    }

}
