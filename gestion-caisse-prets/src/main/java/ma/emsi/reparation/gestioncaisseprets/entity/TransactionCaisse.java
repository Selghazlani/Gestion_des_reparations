
package ma.emsi.reparation.gestioncaisseprets.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.*;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "transaction_caisse")
@Getter
@Setter
@NoArgsConstructor
public class TransactionCaisse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTransaction;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeTransaction typeTransaction;

    private String description;

    @Column(nullable = false)
    private LocalDateTime dateTransaction;

    @Column(name = "id_caisse", nullable = false)
    private Long idCaisse;

    @Column(name = "id_pret")
    private Long idPret;

    // Référence au ticket à l'origine du paiement
    @Column(name = "id_ticket")
    private Long idTicket;

    @PrePersist
    public void initialiserDateTransaction() {
        if (dateTransaction == null) {
            dateTransaction = LocalDateTime.now();
        }
    }
}
