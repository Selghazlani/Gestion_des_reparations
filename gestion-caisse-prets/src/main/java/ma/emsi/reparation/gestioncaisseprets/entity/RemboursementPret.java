
package ma.emsi.reparation.gestioncaisseprets.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "remboursement_pret")
@Getter
@Setter
@NoArgsConstructor
public class RemboursementPret {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idRemboursement;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantRembourse;

    @Column(nullable = false)
    private LocalDateTime dateRemboursement;

    @Column(name = "id_pret", nullable = false)
    private Long idPret;

    @PrePersist
    public void initialiserDateRemboursement() {
        if (dateRemboursement == null) {
            dateRemboursement = LocalDateTime.now();
        }
    }
}
