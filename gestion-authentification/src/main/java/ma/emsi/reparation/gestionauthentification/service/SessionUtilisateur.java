package ma.emsi.reparation.gestionauthentification.service;

import ma.emsi.reparation.gestionauthentification.entity.Role;
import ma.emsi.reparation.gestionauthentification.entity.Utilisateur;

public final class SessionUtilisateur {

    private static Utilisateur utilisateur;

    private SessionUtilisateur() {
    }

    static void ouvrir(Utilisateur u) {
        utilisateur = u;
    }

    public static void fermer() {
        utilisateur = null;
    }

    public static Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public static void exigerRole(Role role) {
        if (utilisateur == null || utilisateur.getRole() != role || utilisateur.isPremiereConnexion()) {
            throw new SecurityException("Accès refusé");
        }
    }
}