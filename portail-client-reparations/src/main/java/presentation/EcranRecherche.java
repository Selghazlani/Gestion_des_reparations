package presentation;

import service.CodeInvalideException;
import service.IGestionSuivi;
import service.TicketDTO;
import service.TicketIntrouvableException;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Écran de recherche publique : le client saisit son code de suivi. N'appelle que le service. */
public class EcranRecherche extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(EcranRecherche.class.getName());

    private final IGestionSuivi service;
    private final Consumer<TicketDTO> auTicketTrouve;

    private final JTextField champCode = new JTextField(14);
    private final JButton boutonRechercher = new JButton("Rechercher");
    private final JTextArea zoneMessage = new JTextArea(3, 44);

    public EcranRecherche(IGestionSuivi service, Consumer<TicketDTO> auTicketTrouve) {
        this.service = Objects.requireNonNull(service);
        this.auTicketTrouve = Objects.requireNonNull(auTicketTrouve);
        construireInterface();
    }

    private void construireInterface() {
        setLayout(new GridBagLayout());

        JLabel titre = new JLabel("Suivi de votre réparation");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 24f));

        JLabel consigne = new JLabel("Saisissez le code de suivi remis par la boutique (exemple : REP-A1B2C3).");

        champCode.setFont(champCode.getFont().deriveFont(16f));
        boutonRechercher.setFont(boutonRechercher.getFont().deriveFont(Font.BOLD, 14f));

        zoneMessage.setEditable(false);
        zoneMessage.setFocusable(false);
        zoneMessage.setLineWrap(true);
        zoneMessage.setWrapStyleWord(true);
        zoneMessage.setOpaque(false);
        zoneMessage.setForeground(Color.RED);
        zoneMessage.setFont(zoneMessage.getFont().deriveFont(Font.BOLD, 13f));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 3;
        add(titre, c);

        c.gridy = 1;
        add(consigne, c);

        c.gridy = 2;
        c.gridwidth = 1;
        add(new JLabel("Code de suivi :"), c);

        c.gridx = 1;
        add(champCode, c);

        c.gridx = 2;
        add(boutonRechercher, c);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(zoneMessage, c);

        boutonRechercher.addActionListener(e -> lancerRecherche());
        champCode.addActionListener(e -> lancerRecherche()); // touche Entrée
    }

    /** Remet l'écran à zéro (retour depuis l'écran de suivi). */
    public void reinitialiser() {
        champCode.setText("");
        zoneMessage.setText("");
        boutonRechercher.setEnabled(true);
    }

    public void donnerLeFocus() {
        champCode.requestFocusInWindow();
    }

    private void lancerRecherche() {
        if (!boutonRechercher.isEnabled()) {
            return; // recherche déjà en cours
        }
        final String saisie = champCode.getText();
        zoneMessage.setText("");
        boutonRechercher.setEnabled(false);

        // L'accès à la base se fait hors du thread d'interface.
        new SwingWorker<TicketDTO, Void>() {
            @Override
            protected TicketDTO doInBackground() throws Exception {
                return service.rechercherParCode(saisie);
            }

            @Override
            protected void done() {
                boutonRechercher.setEnabled(true);
                try {
                    auTicketTrouve.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreur("La recherche a été interrompue. Veuillez réessayer.");
                } catch (ExecutionException e) {
                    traiterErreur(e.getCause());
                }
            }
        }.execute();
    }

    private void traiterErreur(Throwable cause) {
        if (cause instanceof CodeInvalideException || cause instanceof TicketIntrouvableException) {
            afficherErreur(cause.getMessage()); // messages métier, déjà en français
        } else {
            LOGGER.log(Level.SEVERE, "Erreur technique pendant la recherche", cause);
            afficherErreur("Une erreur technique est survenue : impossible de consulter la base de données. "
                    + "Vérifiez que MySQL est démarré, puis réessayez.");
        }
    }

    private void afficherErreur(String message) {
        zoneMessage.setText(message);
        champCode.requestFocusInWindow();
        champCode.selectAll();
    }
}
