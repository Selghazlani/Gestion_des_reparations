package ma.emsi.reparation.tickets.domain;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/** Une entrée de l'historique des statuts d'un appareil (composition Appareil ◆— * HistoriqueStatut). */
@Entity
@Table(name = "historique_statut")
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idHistorique")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_appareil", nullable = false)
    private Appareil appareil;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatutAppareil ancienStatut;      // null à la réception de l'appareil

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutAppareil nouveauStatut;

    @Column(name = "dateChangement", nullable = false)
    private LocalDateTime date;

    @Column(length = 255)
    private String commentaire;

    /** Requis par Hibernate. */
    protected HistoriqueStatut() {
    }

    HistoriqueStatut(Appareil appareil, StatutAppareil ancienStatut, StatutAppareil nouveauStatut,
                     LocalDateTime date, String commentaire) {
        this.appareil = appareil;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.date = date;
        this.commentaire = commentaire == null ? "" : commentaire;
    }

    public Long getId() { return id; }
    public StatutAppareil getAncienStatut() { return ancienStatut; }
    public StatutAppareil getNouveauStatut() { return nouveauStatut; }
    public LocalDateTime getDate() { return date; }
    public String getCommentaire() { return commentaire == null ? "" : commentaire; }
}
