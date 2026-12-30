package ma.emsi.reparation.gestionauthentification.service;

import ma.emsi.reparation.gestionauthentification.dao.ReparateurDao;
import ma.emsi.reparation.gestionauthentification.dao.UtilisateurDao;
import ma.emsi.reparation.gestionauthentification.entity.Reparateur;
import ma.emsi.reparation.gestionauthentification.entity.Role;

public class ReparateurService {

    private final ReparateurDao reparateurDao = new ReparateurDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    public void creerReparateur(String nom, String prenom, String login,
                                String motDePasseProvisoire, String patente) {
        SessionUtilisateur.exigerRole(Role.PROPRIETAIRE);

        if (nom.isBlank() || prenom.isBlank() || login.isBlank()) {
            throw new IllegalArgumentException("Tous les champs sont obligatoires");
        }
        if (!ValidationUtil.motDePasseValide(motDePasseProvisoire)) {
            throw new IllegalArgumentException("Mot de passe : 8 caractères, une lettre et un chiffre");
        }
        if (!ValidationUtil.patenteValide(patente)) {
            throw new IllegalArgumentException("La patente doit contenir 8 chiffres");
        }
        if (utilisateurDao.findByLogin(login.trim()).isPresent()) {
            throw new IllegalArgumentException("Ce login existe déjà");
        }
        if (reparateurDao.existsByNumeroPatente(patente)) {
            throw new IllegalArgumentException("Cette patente existe déjà");
        }
        utilisateurDao.save(new Reparateur(nom.trim(), prenom.trim(), login.trim(),
                PasswordUtil.hacher(motDePasseProvisoire), patente));
    }
}