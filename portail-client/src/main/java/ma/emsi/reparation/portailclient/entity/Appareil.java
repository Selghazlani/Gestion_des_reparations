package ma.emsi.reparation.portailclient.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import java.math.BigDecimal;

// TEMPORAIRE : version minimale, à remplacer par l'Appareil de Badr
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Appareil {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;
    private String marque;
    private String modele;
    private String probleme;

    @Enumerated(EnumType.STRING)
    private StatutAppareil statut = StatutAppareil.EN_COURS;

    private BigDecimal cout = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    private Ticket ticket;
}
