package ma.emsi.reparation.gestionauthentification.entity;

import javax.persistence.Column;
import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity
@DiscriminatorValue("REPARATEUR")
public class Reparateur extends Utilisateur {

    // Nullable en base car la table est partagée avec Proprietaire ;
    // l'obligation est vérifiée dans le service.
    @Column(name = "numero_patente", unique = true, length = 20)
    private String numeroPatente;

    protected Reparateur() {
    }

    public Reparateur(String nom, String prenom, String login, String motDePasse, String numeroPatente) {
        super(nom, prenom, login, motDePasse);
        this.numeroPatente = numeroPatente;
    }

    @Override
    public Role getRole() {
        return Role.REPARATEUR;
    }

    public String getNumeroPatente() { return numeroPatente; }
    public void setNumeroPatente(String numeroPatente) { this.numeroPatente = numeroPatente; }
}
