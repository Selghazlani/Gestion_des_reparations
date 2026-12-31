
package ma.emsi.reparation.gestioncaisseprets.presentation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import ma.emsi.reparation.gestioncaisseprets.service.PretService;
import ma.emsi.reparation.gestioncaisseprets.service.RemboursementService;
public class PretPanel extends JPanel {

    private JTextField txtIdEmprunteur;
    private JTextField txtMontant;

    private DefaultTableModel modele;

    
    private JTextField txtIdPretRemboursement;
    private JTextField txtMontantRemboursement;
    private Long idReparateur;
    public PretPanel(Long idReparateur) {

        if (idReparateur == null) {
            throw new IllegalArgumentException(
                "L'identifiant du réparateur est obligatoire."
            );
        }

        this.idReparateur = idReparateur;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Titre
        JLabel titre = new JLabel(
            "Gestion des prêts",
            SwingConstants.CENTER
        );

        titre.setFont(new Font("Arial", Font.BOLD, 24));

        add(titre, BorderLayout.NORTH);

        // 2. Formulaire
        JPanel formulaire = new JPanel(
            new GridLayout(3, 2, 8, 8)
        );

        txtIdEmprunteur = new JTextField();
        txtIdEmprunteur.setPreferredSize(new Dimension(150, 28));

        txtMontant = new JTextField();
        txtMontant.setPreferredSize(new Dimension(150, 28));

        formulaire.add(new JLabel("ID du réparateur emprunteur :"));
        formulaire.add(txtIdEmprunteur);

        formulaire.add(new JLabel("Montant du prêt (DH) :"));
        formulaire.add(txtMontant);

        JButton btnAccorder = new JButton("Accorder le prêt");

        formulaire.add(new JLabel());
        formulaire.add(btnAccorder);

        // Conteneur du formulaire pour éviter son étirement
        JPanel conteneurFormulaire = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        conteneurFormulaire.add(formulaire);

     // Formulaire de remboursement
        JPanel formulaireRemboursement = new JPanel(new GridLayout(4, 2, 8, 8));

        txtIdPretRemboursement = new JTextField();
        txtMontantRemboursement = new JTextField();

        formulaireRemboursement.add(new JLabel("ID du prêt :"));
        formulaireRemboursement.add(txtIdPretRemboursement);

        formulaireRemboursement.add(new JLabel("Montant à rembourser (DH) :"));
        formulaireRemboursement.add(txtMontantRemboursement);

        JButton btnRembourser = new JButton("Effectuer le remboursement");
        JButton btnHistorique = new JButton("Voir historique");
        
        
        formulaireRemboursement.add(new JLabel());
        formulaireRemboursement.add(btnRembourser);

        formulaireRemboursement.add(new JLabel());
        formulaireRemboursement.add(btnHistorique);
        
        
        // 3. Tableau des prêts
        String[] colonnes = {
            "ID prêt",
            "Prêteur",
            "Emprunteur",
            "Montant initial",
            "Restant",
            "Statut"
        };

        modele = new DefaultTableModel(colonnes, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tableau = new JTable(modele);

        tableau.setRowHeight(25);
        tableau.setFillsViewportHeight(true);
        tableau.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tableau);

        // 4. Partie centrale : formulaire + tableau
     // Conteneur des deux formulaires
        JPanel formulaires = new JPanel(new GridLayout(1, 2, 20, 10));

        formulaires.add(conteneurFormulaire);

        JPanel conteneurRemboursement = new JPanel(new FlowLayout(FlowLayout.CENTER));
        conteneurRemboursement.add(formulaireRemboursement);

        formulaires.add(conteneurRemboursement);

        // Panneau central
        JPanel centre = new JPanel(new BorderLayout(10, 15));

        centre.add(formulaires, BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);

        // 5. Action du bouton
        btnAccorder.addActionListener(e -> {

            String idSaisi = txtIdEmprunteur.getText().trim();
            String montantSaisi = txtMontant.getText().trim();

            if (idSaisi.isEmpty() || montantSaisi.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Veuillez remplir tous les champs."
                );

                return;
            }

            try {

                Long idEmprunteur = Long.parseLong(idSaisi);
                BigDecimal montant = new BigDecimal(montantSaisi);

                PretService service = new PretService();

                service.accorderPret(idReparateur, idEmprunteur, montant);

                JOptionPane.showMessageDialog(
                    this,
                    "Prêt accordé avec succès !"
                );

                txtIdEmprunteur.setText("");
                txtMontant.setText("");

                actualiserPrets();

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Veuillez saisir un ID et un montant valides."
                );

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Erreur : " + ex.getMessage()
                );
            }
        });
        btnRembourser.addActionListener(e -> {

            String idSaisi = txtIdPretRemboursement.getText().trim();
            String montantSaisi = txtMontantRemboursement.getText().trim();

            if (idSaisi.isEmpty() || montantSaisi.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs.");
                return;
            }

            try {
                Long idPret = Long.parseLong(idSaisi);
                BigDecimal montant = new BigDecimal(montantSaisi);

                RemboursementService service = new RemboursementService();
                service.rembourser(idPret,idReparateur, montant);

                JOptionPane.showMessageDialog(this,
                    "Remboursement effectué avec succès !");

                txtIdPretRemboursement.setText("");
                txtMontantRemboursement.setText("");

                actualiserPrets();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez saisir un ID et un montant valides.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Erreur : " + ex.getMessage());
            }
        });

        // 6. Charger les prêts au démarrage
        actualiserPrets();
        btnHistorique.addActionListener(e -> {

            String idSaisi = txtIdPretRemboursement.getText().trim();

            if (idSaisi.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez saisir l'ID du prêt.");
                return;
            }

            try {
                Long idPret = Long.parseLong(idSaisi);

                afficherHistorique(idPret);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez saisir un ID valide.");
            }
        });
    }

    private void afficherHistorique(Long idPret) {

        RemboursementService service = new RemboursementService();

        DefaultTableModel modeleHistorique = new DefaultTableModel(
            new String[]{"Date du remboursement", "Montant (DH)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        service.consulterHistorique(idPret).forEach(r -> {
            modeleHistorique.addRow(new Object[]{
                r.getDateRemboursement(),
                r.getMontantRembourse() + " DH"
            });
        });

        JTable tableauHistorique = new JTable(modeleHistorique);
        tableauHistorique.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(tableauHistorique);

        JFrame fenetre = new JFrame("Historique du prêt " + idPret);
        fenetre.setSize(500, 300);
        fenetre.setLocationRelativeTo(this);
        fenetre.add(scrollPane);
        fenetre.setVisible(true);
    }
    // Actualiser le tableau des prêts
    private void actualiserPrets() {
        PretService service = new PretService();
        modele.setRowCount(0);

        service.consulterTousLesPrets(idReparateur).forEach(p -> {
            modele.addRow(new Object[] {
                p.getIdPret(),
                p.getIdPreteur(),
                p.getIdEmprunteur(),
                p.getMontantInitial() + " DH",
                p.getMontantRestant() + " DH",
                p.getStatutPret()
            });
        });
    }
}
