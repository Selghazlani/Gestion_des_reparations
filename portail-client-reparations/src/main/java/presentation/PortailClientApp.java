package presentation;

import service.GestionSuiviImpl;
import service.IGestionSuivi;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Point d'entrée du portail client (public, sans authentification). */
public final class PortailClientApp {

    private static final Logger LOGGER = Logger.getLogger(PortailClientApp.class.getName());

    private PortailClientApp() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Apparence système indisponible, apparence par défaut utilisée", e);
        }

        final IGestionSuivi service;
        try {
            // Ouvre la connexion MySQL ici (thread main, hors du thread d'interface).
            service = new GestionSuiviImpl();
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Connexion à la base de données impossible", e);
            SwingUtilities.invokeLater(() -> {
                JOptionPane.showMessageDialog(null,
                        "Impossible de se connecter à la base de données.\n"
                                + "Vérifiez que MySQL est démarré dans XAMPP, puis relancez le portail.",
                        "Erreur de connexion", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            });
            return;
        }

        SwingUtilities.invokeLater(() -> new FenetrePortail(service).setVisible(true));
    }
}
