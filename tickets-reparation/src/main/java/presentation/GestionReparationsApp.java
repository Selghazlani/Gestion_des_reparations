package presentation;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import dao.TicketDaoMemoire;
import ma.emsi.reparation.util.HibernateUtil;
import service.EnregistreurRecette;
import service.GenerateurCodeSuivi;
import service.TicketService;

/**
 * Point d'entrée de la partie « Tickets de réparation ».
 *
 * Dans le projet complet, l'écran de connexion (module gestion-authentification) ouvre
 * l'espace du réparateur connecté avec son identifiant et sa caisse :
 *
 *     GestionReparationsApp.ouvrir(reparateur.getId(), new CaisseService()::ajouterRecette);
 *
 * main() sert seulement à tester le module seul (clic droit → Run As → Java Application).
 */
public class GestionReparationsApp {

    /** Ouvre l'écran des réparations pour le réparateur connecté, paiements reliés à sa caisse. */
    public static GestionReparationsFrame ouvrir(Long idReparateur, EnregistreurRecette caisse) {
        if (idReparateur == null || idReparateur <= 0) {
            throw new IllegalArgumentException("Aucun réparateur connecté");
        }
        GestionReparationsFrame f = new GestionReparationsFrame(
                new TicketService(caisse), idReparateur, "MySQL (Hibernate)");
        f.setVisible(true);
        return f;
    }

    /** Test du module seul : demande l'id du réparateur, sans caisse branchée. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignore) {
                // look and feel par défaut
            }

            TicketService service;
            String stockage;
            try {
                HibernateUtil.getSessionFactory();          // vérifie la connexion MySQL
                Runtime.getRuntime().addShutdownHook(new Thread(HibernateUtil::shutdown));
                service = new TicketService();
                stockage = "MySQL (Hibernate)";
            } catch (Throwable e) {
                int choix = JOptionPane.showConfirmDialog(null,
                        "Connexion à MySQL impossible.\n" + e
                                + "\n\nVérifiez « docker compose up -d » et gestion-commun/src/main/resources/hibernate.cfg.xml."
                                + "\n\nLancer en mode mémoire (données perdues à la fermeture) ?",
                        "Base indisponible", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (choix != JOptionPane.YES_OPTION) System.exit(1);
                service = new TicketService(new TicketDaoMemoire(), new GenerateurCodeSuivi());
                stockage = "MÉMOIRE (MySQL indisponible)";
            }

            Long reparateur = demanderReparateur();
            if (reparateur == null) System.exit(0);

            GestionReparationsFrame f = new GestionReparationsFrame(service, reparateur, stockage);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setVisible(true);
        });
    }

    private static Long demanderReparateur() {
        while (true) {
            String saisie = JOptionPane.showInputDialog(null,
                    "Id du réparateur (test du module seul ;\ndans le projet complet il vient de la connexion) :", "1");
            if (saisie == null || saisie.isBlank()) return null;
            try {
                long id = Long.parseLong(saisie.trim());
                if (id > 0) return id;
            } catch (NumberFormatException ignore) {
                // redemander
            }
            JOptionPane.showMessageDialog(null, "Entrez un nombre positif (ex : 1).");
        }
    }
}
