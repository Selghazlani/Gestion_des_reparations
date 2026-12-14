package ma.emsi.reparation.tickets;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import ma.emsi.reparation.tickets.repository.HibernateTicketRepository;
import ma.emsi.reparation.tickets.repository.InMemoryTicketRepository;
import ma.emsi.reparation.tickets.repository.TicketRepository;
import ma.emsi.reparation.tickets.service.GenerateurCodeSuivi;
import ma.emsi.reparation.tickets.service.TicketService;
import ma.emsi.reparation.tickets.ui.FenetrePrincipale;

/**
 * Lancement autonome de la partie « Tickets » (clic droit → Run As → Java Application).
 *
 * Base : MySQL commune du groupe, configurée dans src/main/resources/hibernate.cfg.xml
 * (TicketsHibernateUtil). Lancer d'abord :  docker compose up -d
 *
 * En attendant l'écran de connexion du groupe, on demande l'id du réparateur.
 */
public class AppTickets {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignore) {
                // look and feel par défaut
            }

            TicketRepository repo;
            String stockage;
            try {
                repo = new HibernateTicketRepository(TicketsHibernateUtil.getSessionFactory());
                Runtime.getRuntime().addShutdownHook(new Thread(TicketsHibernateUtil::shutdown));
                stockage = "MySQL (Hibernate)";
            } catch (Throwable e) {   // erreur si MySQL est injoignable ou la config absente
                int choix = JOptionPane.showConfirmDialog(null,
                        "Connexion à MySQL impossible.\n" + e
                                + "\n\nVérifiez « docker compose up -d » et hibernate.cfg.xml."
                                + "\n\nLancer en mode mémoire (données perdues à la fermeture) ?",
                        "Base indisponible", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (choix != JOptionPane.YES_OPTION) System.exit(1);
                repo = new InMemoryTicketRepository();
                stockage = "MÉMOIRE (MySQL indisponible)";
            }

            Long reparateur = demanderReparateur();
            if (reparateur == null) System.exit(0);

            TicketService service = new TicketService(repo, new GenerateurCodeSuivi());
            FenetrePrincipale f = new FenetrePrincipale(service, reparateur, stockage);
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
