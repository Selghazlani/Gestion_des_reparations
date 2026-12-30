package ma.emsi.reparation.gestionauthentification.entity;

import javax.persistence.DiscriminatorValue;
import javax.persistence.Entity;

@Entity
@DiscriminatorValue("PROPRIETAIRE")
public class Proprietaire extends Utilisateur {

    protected Proprietaire() {
    }

    public Proprietaire(String nom, String prenom, String login, String motDePasse) {
        super(nom, prenom, login, motDePasse);
    }

    @Override
    public Role getRole() {
        return Role.PROPRIETAIRE;
    }
}
