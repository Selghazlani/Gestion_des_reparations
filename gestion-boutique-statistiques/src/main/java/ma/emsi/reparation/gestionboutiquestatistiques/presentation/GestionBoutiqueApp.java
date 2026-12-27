package ma.emsi.reparation.gestionboutiquestatistiques.presentation;

import ma.emsi.reparation.gestionboutiquestatistiques.dao.StatistiquesDaoMemoire;
import ma.emsi.reparation.gestionboutiquestatistiques.dao.StatistiquesDaoMySQL;
import ma.emsi.reparation.gestionboutiquestatistiques.service.StatistiquesService;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Point d'entrée autonome en mode démonstration. Le mode réel passe par l'authentification. */
public final class GestionBoutiqueApp {
    private GestionBoutiqueApp() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new GestionBoutiqueFrame(new StatistiquesService(new StatistiquesDaoMemoire()), 1L,
                    "PROPRIETAIRE", "DÉMONSTRATION • données fictives").setVisible(true);
        });
    }

    /** À appeler par le module authentification après validation de la session du propriétaire. */
    public static void ouvrirPourProprietaire(long idSession, String roleSession) {
        if (idSession <= 0 || !"PROPRIETAIRE".equals(roleSession))
            throw new SecurityException("Accès réservé au propriétaire");
        SwingUtilities.invokeLater(() ->
                new GestionBoutiqueFrame(new StatistiquesService(new StatistiquesDaoMySQL()),
                        idSession, roleSession, "MySQL • données réelles").setVisible(true));
    }
}

