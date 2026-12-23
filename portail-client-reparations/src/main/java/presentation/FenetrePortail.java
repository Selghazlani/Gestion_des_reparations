package presentation;

import service.IGestionSuivi;
import service.TicketDTO;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;

/** Fenêtre unique du portail : alterne entre l'écran de recherche et l'écran de suivi. */
public class FenetrePortail extends JFrame {

    private static final String CARTE_RECHERCHE = "recherche";
    private static final String CARTE_SUIVI = "suivi";

    private final CardLayout cartes = new CardLayout();
    private final JPanel conteneur = new JPanel(cartes);
    private final EcranRecherche ecranRecherche;
    private final EcranSuivi ecranSuivi;

    public FenetrePortail(IGestionSuivi service) {
        super("Suivi de réparation - Portail client");

        ecranRecherche = new EcranRecherche(service, this::afficherSuivi);
        ecranSuivi = new EcranSuivi(this::nouvelleRecherche);

        conteneur.add(ecranRecherche, CARTE_RECHERCHE);
        conteneur.add(ecranSuivi, CARTE_SUIVI);

        setContentPane(conteneur);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(920, 620);
        setMinimumSize(new Dimension(780, 540));
        setLocationRelativeTo(null);
    }

    private void afficherSuivi(TicketDTO ticket) {
        ecranSuivi.afficher(ticket);
        cartes.show(conteneur, CARTE_SUIVI);
    }

    private void nouvelleRecherche() {
        ecranRecherche.reinitialiser();
        cartes.show(conteneur, CARTE_RECHERCHE);
        ecranRecherche.donnerLeFocus();
    }
}
