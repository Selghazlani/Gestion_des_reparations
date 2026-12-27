package ma.emsi.reparation.gestionreparations.entity;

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

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Une entrée de l'historique des statuts d'un appareil (composition Appareil ◆— * HistoriqueStatut). */
@Entity
@Table(name = "historique_statut")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idHistorique;

    @Getter(AccessLevel.NONE)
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

    HistoriqueStatut(Appareil appareil, StatutAppareil ancienStatut, StatutAppareil nouveauStatut,
                     LocalDateTime date, String commentaire) {
        this.appareil = appareil;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.date = date;
        this.commentaire = commentaire == null ? "" : commentaire;
    }

    public String getCommentaire() {
        return commentaire == null ? "" : commentaire;
    }
}
