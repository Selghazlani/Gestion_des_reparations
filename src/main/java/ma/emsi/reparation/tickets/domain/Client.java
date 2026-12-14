package ma.emsi.reparation.tickets.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * Client qui confie ses appareils (diagramme de classes : Client 1 — * Ticket).
 *
 * INTÉGRATION : l'entité Client appartient au module « Portail client » (Saad).
 * Si Saad crée sa propre entité Client, il faut n'en garder qu'UNE seule
 * (deux entités sur la même table « client » provoqueraient une erreur Hibernate).
 */
@Entity
@Table(name = "client")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idClient")
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(length = 100)
    private String prenom;

    @Column(nullable = false, length = 20)
    private String telephone;

    /** Requis par Hibernate. */
    protected Client() {
    }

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

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }

    public String nomComplet() {
        return (prenom + " " + nom).trim();
    }

    @Override
    public String toString() {
        return nomComplet();
    }
}
