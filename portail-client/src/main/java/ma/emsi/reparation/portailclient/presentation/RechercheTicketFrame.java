package ma.emsi.reparation.portailclient.presentation;

import ma.emsi.reparation.portailclient.service.CodeInvalideException;
import ma.emsi.reparation.portailclient.service.TicketDto;
import ma.emsi.reparation.portailclient.service.TicketIntrouvableException;
import ma.emsi.reparation.portailclient.service.TicketService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Écran public : le client saisit son code de suivi. Lancer cette classe pour démarrer le portail. */
public class RechercheTicketFrame extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(RechercheTicketFrame.class.getName());

    private final TicketService ticketService = new TicketService();

    private final JTextField champCode = new JTextField(14);
    private final JButton boutonRechercher = new JButton("Rechercher");
    private final JLabel messageErreur = new JLabel(" ", SwingConstants.CENTER);

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new RechercheTicketFrame().setVisible(true));
    }

    public RechercheTicketFrame() {
        setTitle("Suivi de réparation");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 340);
        setLocationRelativeTo(null);

        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(contenu);

        // Titre et consigne
        JLabel titre = new JLabel("Suivez votre réparation", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 22));
        JPanel haut = new JPanel(new GridLayout(2, 1, 0, 8));
        haut.add(titre);
        haut.add(new JLabel("Saisissez votre code de suivi (exemple : REP-A1B2C3)", SwingConstants.CENTER));
        contenu.add(haut, BorderLayout.NORTH);

        // Champ du code + bouton
        JPanel saisie = new JPanel();
        saisie.add(new JLabel("Code de suivi :"));
        saisie.add(champCode);
        saisie.add(boutonRechercher);
        contenu.add(saisie, BorderLayout.CENTER);

        // Message d'erreur en rouge
        messageErreur.setForeground(Color.RED);
        messageErreur.setPreferredSize(new Dimension(500, 70));
        contenu.add(messageErreur, BorderLayout.SOUTH);

        boutonRechercher.addActionListener(e -> rechercher());
        champCode.addActionListener(e -> rechercher()); // touche Entrée
    }

    private void rechercher() {
        String saisie = champCode.getText();
        afficherMessage(" ");
        boutonRechercher.setEnabled(false);

        // La base de données est interrogée hors du thread Swing.
        new SwingWorker<TicketDto, Void>() {
            @Override
            protected TicketDto doInBackground() throws Exception {
                return ticketService.rechercherParCode(saisie);
            }

            @Override
            protected void done() {
                boutonRechercher.setEnabled(true);
                try {
                    ouvrirSuivi(get());
                } catch (ExecutionException e) {
                    afficherErreur(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherMessage("La recherche a été interrompue. Réessayez.");
                }
            }
        }.execute();
    }

    private void ouvrirSuivi(TicketDto ticket) {
        new SuiviTicketFrame(ticket, this::reafficher).setVisible(true);
        setVisible(false);
    }

    /** Appelé par le bouton « Nouvelle recherche » de l'écran de suivi. */
    private void reafficher() {
        champCode.setText("");
        afficherMessage(" ");
        setVisible(true);
        champCode.requestFocusInWindow();
    }

    private void afficherErreur(Throwable cause) {
        if (cause instanceof CodeInvalideException || cause instanceof TicketIntrouvableException) {
            afficherMessage(cause.getMessage());
        } else {
            LOGGER.log(Level.SEVERE, "Erreur technique pendant la recherche", cause);
            afficherMessage("Erreur technique : base de données inaccessible. Vérifiez que MySQL est démarré.");
        }
    }

    private void afficherMessage(String texte) {
        messageErreur.setText("<html><div style='text-align:center'>" + texte + "</div></html>");
    }
}
