package ma.emsi.reparation.tickets.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;

import ma.emsi.reparation.tickets.service.TicketService;

/**
 * Fenêtre de la partie « Tickets de réparation ».
 * INTÉGRATION : après la connexion (module d'Anas), ouvrir
 * {@code new FenetrePrincipale(service, reparateur.getId(), "MySQL")}.
 */
public class FenetrePrincipale extends JFrame {

    public FenetrePrincipale(TicketService service, Long reparateurConnecte, String stockage) {
        super("Réparations — tickets & appareils");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 760));

        EcranGestionStatuts ecranStatuts = new EcranGestionStatuts(service, reparateurConnecte);
        FormulaireNouvelleReparation formulaire = new FormulaireNouvelleReparation(service, reparateurConnecte, ecranStatuts::actualiser);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Nouvelle réparation", formulaire);
        onglets.addTab("Gestion des statuts", ecranStatuts);
        onglets.addChangeListener(e -> { if (onglets.getSelectedComponent() == ecranStatuts) ecranStatuts.actualiser(); });

        JLabel pied = new JLabel("Réparateur connecté : " + reparateurConnecte + "    ·    Stockage : " + stockage);
        pied.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        getContentPane().add(onglets, BorderLayout.CENTER);
        getContentPane().add(pied, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }
}
