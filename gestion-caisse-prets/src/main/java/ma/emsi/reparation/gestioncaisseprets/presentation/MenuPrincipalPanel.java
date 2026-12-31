
package ma.emsi.reparation.gestioncaisseprets.presentation;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class MenuPrincipalPanel extends JPanel {

    private JTabbedPane onglets;
    private Long idReparateur;

    public MenuPrincipalPanel(Long idReparateur) {

        if (idReparateur == null) {
            throw new IllegalArgumentException(
                "L'identifiant du réparateur est obligatoire."
            );
        }

        this.idReparateur = idReparateur;

        setLayout(new BorderLayout());

        // Titre principal
        JLabel titre = new JLabel(
            "Gestion de caisse et des prêts",
            SwingConstants.CENTER
        );

        titre.setFont(new Font("Arial", Font.BOLD, 24));
        titre.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        add(titre, BorderLayout.NORTH);

        // Création des onglets
        onglets = new JTabbedPane();

        // Onglet 1 : Ma caisse
        onglets.addTab(
            "Ma caisse",
            new AccueilCaissePanel(this.idReparateur)
        );

        // Onglet 2 : Prêts et remboursements
        onglets.addTab(
            "Prêts",
            new PretPanel(this.idReparateur)
        );

        // Onglet 3 : Consultation propriétaire
        onglets.addTab(
            "Consultation des caisses",
            new ConsultationCaissesPanel()
        );

        add(onglets, BorderLayout.CENTER);
    }
}
