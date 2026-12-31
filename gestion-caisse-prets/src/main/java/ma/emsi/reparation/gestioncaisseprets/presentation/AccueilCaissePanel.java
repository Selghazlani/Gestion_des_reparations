
package ma.emsi.reparation.gestioncaisseprets.presentation;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import ma.emsi.reparation.gestioncaisseprets.service.ConsultationService;
import ma.emsi.reparation.gestioncaisseprets.service.CaisseService;

public class AccueilCaissePanel extends JPanel {

    private JLabel lblSolde;
    private DefaultTableModel modele;
    private Long idReparateur;

    public AccueilCaissePanel(Long idReparateur) {

        if (idReparateur == null) {
            throw new IllegalArgumentException("L'identifiant du réparateur est obligatoire.");
        }

        this.idReparateur = idReparateur;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel(
                "Tableau de bord - Ma caisse",
                SwingConstants.CENTER
        );
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        add(titre, BorderLayout.NORTH);

        JPanel centre = new JPanel(new GridLayout(3, 1, 10, 15));

        // Solde réel depuis la base de données
        JPanel panelSolde = new JPanel();

        lblSolde = new JLabel();
        lblSolde.setFont(new Font("Arial", Font.BOLD, 20));

        try {
            ConsultationService consultation = new ConsultationService();

            lblSolde.setText(
                    "Solde actuel : " + consultation.consulterSolde(idReparateur) + " DH"
            );

        } catch (Exception e) {
            lblSolde.setText("Impossible de charger le solde.");
            e.printStackTrace();
        }

        panelSolde.add(lblSolde);
        centre.add(panelSolde);

        // Bouton pour enregistrer une dépense
        JPanel panelBoutons = new JPanel();

        JButton btnDepense = new JButton("Enregistrer une dépense");

        btnDepense.addActionListener(e -> {

            String montantSaisi = JOptionPane.showInputDialog(
                    this,
                    "Entrez le montant de la dépense :"
            );

            if (montantSaisi == null || montantSaisi.trim().isEmpty()) {
                return;
            }

            String description = JOptionPane.showInputDialog(
                    this,
                    "Entrez une description :"
            );

            if (description == null || description.trim().isEmpty()) {
                return;
            }

            try {
                BigDecimal montant = new BigDecimal(montantSaisi);

                CaisseService service = new CaisseService();

                service.enregistrerDepense(idReparateur, montant, description);

                JOptionPane.showMessageDialog(
                        this,
                        "Dépense enregistrée avec succès !"
                );

                actualiserDonnees();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Veuillez saisir un montant valide."
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Erreur : " + ex.getMessage()
                );
            }
        });

        panelBoutons.add(btnDepense);
        centre.add(panelBoutons);

        // Tableau des transactions
        String[] colonnes = {
                "Date", "Type", "Montant", "Description"
        };

        modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ConsultationService consultation = new ConsultationService();

        consultation.consulterHistorique(idReparateur).forEach(t -> {
            modele.addRow(new Object[] {
                    t.getDateTransaction(),
                    t.getTypeTransaction(),
                    t.getMontant() + " DH",
                    t.getDescription()
            });
        });

        JTable tableau = new JTable(modele);

        centre.add(new JScrollPane(tableau));

        tableau.setFillsViewportHeight(true);
        tableau.setRowHeight(25);
        tableau.getTableHeader().setReorderingAllowed(false);

        add(centre, BorderLayout.CENTER);
    }

    private void actualiserDonnees() {

        try {
            ConsultationService consultation = new ConsultationService();

            // Actualiser le solde
            lblSolde.setText(
                "Solde actuel : " + consultation.consulterSolde(idReparateur) + " DH"
            );

            // Vider le tableau
            modele.setRowCount(0);

            // Recharger les transactions
            consultation.consulterHistorique(idReparateur).forEach(t -> {
                modele.addRow(new Object[] {
                    t.getDateTransaction(),
                    t.getTypeTransaction(),
                    t.getMontant() + " DH",
                    t.getDescription()
                });
            });

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Impossible d'actualiser les données : " + e.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }
}
