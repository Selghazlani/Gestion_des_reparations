package ma.emsi.reparation.gestionreparations.presentation;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ma.emsi.reparation.gestionreparations.dao.HibernateUtil;
import ma.emsi.reparation.gestionreparations.dao.TicketDaoMemoire;
import ma.emsi.reparation.gestionreparations.service.GenerateurCodeSuivi;
import ma.emsi.reparation.gestionreparations.service.TicketService;

/**
 * Lancement de la partie « Tickets de réparation » (clic droit → Run As → Java Application).
 * Lancer d'abord MySQL :  docker compose up -d
 * En attendant l'écran de connexion du groupe, on demande l'id du réparateur.
 */
public class GestionReparationsApp {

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
                                + "\n\nVérifiez « docker compose up -d » et src/main/resources/hibernate.cfg.xml."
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
                    "Id du réparateur connecté (nombre)\n(temporaire, en attendant l'écran de connexion) :", "1");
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
