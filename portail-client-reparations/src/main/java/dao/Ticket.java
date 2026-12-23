package dao;

// TEMPORAIRE : version minimale à remplacer par l'entité Ticket de Badr (domaine 2).

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// @Getter/@Setter et non @Data : Ticket et Appareil se référencent mutuellement (boucle dans toString/hashCode).
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Code communiqué au client, de la forme REP-XXXXXX (10 caractères). */
    @Column(nullable = false, unique = true, length = 10)
    private String codeSuivi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    /** Montant déjà payé par le client. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal avance = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToMany(mappedBy = "ticket", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appareil> appareils = new ArrayList<>();
}
