package ma.emsi.reparation.gestionauthentification.service;

import ma.emsi.reparation.gestionauthentification.dao.UtilisateurDao;
import ma.emsi.reparation.gestionauthentification.entity.Proprietaire;
import ma.emsi.reparation.gestionauthentification.entity.Utilisateur;

public class UtilisateurService {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    /** Crée le premier compte si la base est vide. */
    public void initialiserProprietaire() {
        if (utilisateurDao.count() == 0) {
            utilisateurDao.save(new Proprietaire("Admin", "Boutique", "admin",
                    PasswordUtil.hacher("admin123")));
        }
    }

    public Utilisateur connecter(String login, String motDePasse) {
        Utilisateur u = utilisateurDao.findByLogin(login.trim()).orElse(null);
        if (u == null || !u.isActif() || !PasswordUtil.verifier(motDePasse, u.getMotDePasse())) {
            throw new IllegalArgumentException("Login ou mot de passe incorrect");
        }
        SessionUtilisateur.ouvrir(u);
        return u;
    }

    public void changerMotDePasse(String nouveau) {
        Utilisateur u = SessionUtilisateur.getUtilisateur();
        if (u == null) {
            throw new SecurityException("Aucun utilisateur connecté");
        }
        if (!ValidationUtil.motDePasseValide(nouveau)) {
            throw new IllegalArgumentException("8 caractères minimum, avec une lettre et un chiffre");
        }
        if (PasswordUtil.verifier(nouveau, u.getMotDePasse())) {
            throw new IllegalArgumentException("Choisissez un mot de passe différent de l'ancien");
        }
        u.setMotDePasse(PasswordUtil.hacher(nouveau));
        u.setPremiereConnexion(false);
        utilisateurDao.save(u);
    }
}