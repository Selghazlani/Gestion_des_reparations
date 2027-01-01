package entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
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

/**
 * Appareil confié pour réparation (côté « 1..* » de la composition Ticket ◆— Appareil).
 * Le statut ne change que via {@link #changerStatut}, qui respecte le workflow.
 */
@Entity
@Table(name = "appareil")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Appareil {

    /** Valeurs proposées dans l'interface pour typeProbleme (champ String dans le diagramme). */
    public static final String[] TYPES_PROBLEME = {
            "Écran / affichage", "Batterie / alimentation", "Carte mère", "Disque dur / SSD",
            "Clavier / touchpad", "Surchauffe / ventilation", "Logiciel / système",
            "Virus / malware", "Réseau / Wi-Fi", "Autre" };

    /** Identifiant généré côté Java (UUID) : l'appareil a un id dès sa création, avant l'enregistrement. */
    @Id
    @Column(length = 36)
    private String idAppareil;

    @Getter(AccessLevel.NONE)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_ticket", nullable = false)
    private Ticket ticket;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 50)
    private String marque;

    @Column(length = 50)
    private String modele;

    @Column(length = 50)
    private String numeroSerie;

    @Column(nullable = false, length = 50)
    private String typeProbleme;

    @Column(nullable = false, length = 500)
    private String problemeSignale;

    /** Prix de la réparation de cet appareil (DH). Le total du ticket est la somme des prix. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal prix = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutAppareil statut;

    @Column(nullable = false)
    private LocalDateTime dateReception;

    @OneToMany(mappedBy = "appareil", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @OrderBy("date ASC")
    private List<HistoriqueStatut> historique = new ArrayList<>();

    public Appareil(String type, String marque, String modele, String numeroSerie,
                    String typeProbleme, String problemeSignale, BigDecimal prix) {
        this.idAppareil = UUID.randomUUID().toString();
        modifierInformations(type, marque, modele, numeroSerie, typeProbleme, problemeSignale, prix);
        this.statut = StatutAppareil.EN_COURS;
        this.dateReception = LocalDateTime.now();
        historique.add(new HistoriqueStatut(this, null, StatutAppareil.EN_COURS, dateReception,
                "Réception de l'appareil"));
    }

    /** Relie l'appareil à son ticket (appelé par Ticket.ajouterAppareil). */
    void rattacherA(Ticket ticket) {
        this.ticket = ticket;
    }

    /** Vérifie si la transition vers le nouveau statut est autorisée par le workflow. */
    public boolean verifierTransition(StatutAppareil nouveau) {
        return statut.peutPasserA(nouveau);
    }

    /**
     * Change le statut et l'enregistre dans l'historique.
     * @return true si le changement a été appliqué
     * @throws IllegalStateException si la transition est interdite
     */
    public boolean changerStatut(StatutAppareil nouveau, String commentaire) {
        if (nouveau == null) {
            throw new IllegalArgumentException("Le nouveau statut est obligatoire");
        }
        if (!verifierTransition(nouveau)) {
            throw new IllegalStateException("Transition interdite : " + statut.getLibelle()
                    + " → " + nouveau.getLibelle() + " (autorisé : " + statut.statutsSuivants() + ")");
        }
        // Un appareil annulé sort du total du ticket : on vérifie avant de changer quoi que ce soit
        if (nouveau == StatutAppareil.ANNULE && ticket != null) {
            ticket.verifierNouveauTotal(ticket.calculerCoutTotal().subtract(prix), "Annulation impossible");
        }
        historique.add(new HistoriqueStatut(this, statut, nouveau, LocalDateTime.now(), commentaire));
        statut = nouveau;
        if (ticket != null) ticket.recalculerCoutTotal();
        return true;
    }

    /** Modifie les informations descriptives (interdit une fois l'appareil livré ou annulé). */
    public void modifierInformations(String type, String marque, String modele, String numeroSerie,
                                     String typeProbleme, String problemeSignale, BigDecimal prix) {
        if (statut != null && statut.estFinal()) {
            throw new IllegalStateException("Appareil " + statut.getLibelle().toLowerCase()
                    + " : modification impossible");
        }
        if (prix == null || prix.signum() < 0) {
            throw new IllegalArgumentException("Le prix de l'appareil doit être positif ou nul");
        }
        if (ticket != null) {
            ticket.verifierNouveauTotal(ticket.calculerCoutTotal().subtract(this.prix).add(prix),
                    "Modification du prix impossible");
        }
        this.type = obligatoire(type, "type");
        this.marque = obligatoire(marque, "marque");
        this.modele = modele == null ? "" : modele.trim();
        this.numeroSerie = numeroSerie == null ? "" : numeroSerie.trim();
        this.typeProbleme = obligatoire(typeProbleme, "type de problème");
        this.problemeSignale = obligatoire(problemeSignale, "problème signalé");
        this.prix = prix;
        if (ticket != null) ticket.recalculerCoutTotal();
    }

    private static String obligatoire(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException("Le champ « " + champ + " » est obligatoire");
        }
        return valeur.trim();
    }

    public String getModele() { return modele == null ? "" : modele; }
    public String getNumeroSerie() { return numeroSerie == null ? "" : numeroSerie; }
    public List<HistoriqueStatut> getHistorique() { return Collections.unmodifiableList(historique); }

    public String libelle() {
        return (type + " " + marque + " " + getModele()).trim();
    }

    @Override
    public String toString() {
        return libelle() + " [" + statut.getLibelle() + "]";
    }
}
