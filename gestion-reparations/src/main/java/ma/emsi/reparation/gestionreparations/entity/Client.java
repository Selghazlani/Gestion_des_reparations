package ma.emsi.reparation.gestionreparations.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Client qui confie ses appareils (diagramme de classes : Client 1 — * Ticket).
 * INTÉGRATION : l'entité Client concerne aussi le portail client (Saad) — n'en garder qu'une à la fusion.
 */
@Entity
@Table(name = "client")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idClient;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 100)
    private String prenom;

    @Column(nullable = false, length = 20)
    private String telephone;

    public Client(String nom, String prenom, String telephone) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        String tel = telephone == null ? "" : telephone.replaceAll("[\\s.-]", "");
        if (!tel.matches("\\+?\\d{8,15}")) {
            throw new IllegalArgumentException("Numéro de téléphone invalide");
        }
        this.nom = nom.trim();
        this.prenom = prenom == null ? "" : prenom.trim();
        this.telephone = tel;
    }

    public String nomComplet() {
        return ((prenom == null ? "" : prenom) + " " + nom).trim();
    }

    @Override
    public String toString() {
        return nomComplet();
    }
}
