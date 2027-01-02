
package ma.emsi.reparation.gestioncaisseprets.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.PrePersist;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "caisse")
@Getter
@Setter
@NoArgsConstructor
public class Caisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCaisse;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal soldeActuel = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "id_reparateur", nullable = false, unique = true)
    private Long idReparateur;

    @PrePersist
    public void initialiserDateCreation() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
    }
}
