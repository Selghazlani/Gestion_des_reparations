
package ma.emsi.reparation.gestioncaisseprets.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pret")
@Getter
@Setter
@NoArgsConstructor
public class Pret {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPret;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantInitial;

    @Column(nullable = false)
    private LocalDateTime datePret;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantRembourse = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantRestant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPret statutPret = StatutPret.EN_COURS;

    @Column(nullable = false)
    private Long idPreteur;

    @Column(nullable = false)
    private Long idEmprunteur;

    @PrePersist
    public void initialiserPret() {
        if (datePret == null) {
            datePret = LocalDateTime.now();
        }

        if (montantRembourse == null) {
            montantRembourse = BigDecimal.ZERO;
        }

        if (montantRestant == null) {
            montantRestant = montantInitial;
        }
    }
}
