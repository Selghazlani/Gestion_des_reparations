package ma.emsi.reparation.gestioncaisseprets.presentation;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;
import ma.emsi.reparation.gestioncaisseprets.service.ConsultationService;
public class ConsultationCaissesPanel extends JPanel {

	private JTable tableauCaisses;
	private DefaultTableModel modeleCaisses;

	private JTable tableauTransactions;
	private DefaultTableModel modeleTransactions;

	private ConsultationService consultationService;

	public ConsultationCaissesPanel() {

	    consultationService = new ConsultationService();

	    setLayout(new BorderLayout(10, 10));
	    setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

	    JLabel titre = new JLabel(
	        "Consultation des caisses - Propriétaire",
	        SwingConstants.CENTER
	    );

	    titre.setFont(new Font("Arial", Font.BOLD, 24));

	    add(titre, BorderLayout.NORTH);
	 // Tableau des caisses
	    String[] colonnesCaisses = {
	        "ID Caisse",
	        "ID Réparateur",
	        "Date de création",
	        "Solde actuel (DH)"
	    };

	    modeleCaisses = new DefaultTableModel(colonnesCaisses, 0) {
	        @Override
	        public boolean isCellEditable(int row, int column) {
	            return false;
	        }
	    };

	    tableauCaisses = new JTable(modeleCaisses);
	    tableauCaisses.setRowHeight(25);
	    tableauCaisses.getTableHeader().setReorderingAllowed(false);

	    JScrollPane scrollCaisses = new JScrollPane(tableauCaisses);
	 // Tableau de l'historique des transactions
	    String[] colonnesTransactions = {
	        "Date",
	        "Type de transaction",
	        "Montant (DH)",
	        "Description"
	    };

	    modeleTransactions = new DefaultTableModel(colonnesTransactions, 0) {
	        @Override
	        public boolean isCellEditable(int row, int column) {
	            return false;
	        }
	    };

	    tableauTransactions = new JTable(modeleTransactions);
	    tableauTransactions.setRowHeight(25);
	    tableauTransactions.getTableHeader().setReorderingAllowed(false);

	    JScrollPane scrollTransactions = new JScrollPane(tableauTransactions);
	 // Organisation des deux tableaux
	    JPanel centre = new JPanel(new GridLayout(2, 1, 10, 10));

	    JPanel panneauCaisses = new JPanel(new BorderLayout());
	    panneauCaisses.add(
	        new JLabel("Toutes les caisses des réparateurs"),
	        BorderLayout.NORTH
	    );
	    panneauCaisses.add(scrollCaisses, BorderLayout.CENTER);

	    JPanel panneauTransactions = new JPanel(new BorderLayout());
	    panneauTransactions.add(
	        new JLabel("Historique des transactions"),
	        BorderLayout.NORTH
	    );
	    panneauTransactions.add(scrollTransactions, BorderLayout.CENTER);

	    centre.add(panneauCaisses);
	    centre.add(panneauTransactions);

	    add(centre, BorderLayout.CENTER);
	    tableauCaisses.getSelectionModel().addListSelectionListener(event -> {

	        if (!event.getValueIsAdjusting()) {

	            int ligne = tableauCaisses.getSelectedRow();

	            if (ligne != -1) {

	                Long idReparateur = ((Number)
	                    modeleCaisses.getValueAt(ligne, 1)).longValue();

	                chargerTransactions(idReparateur);
	            }
	        }
	    });
	    chargerCaisses();
	}
	private void chargerCaisses() {

	    modeleCaisses.setRowCount(0);

	    List<Caisse> caisses =
	        consultationService.consulterToutesLesCaisses();

	    for (Caisse caisse : caisses) {

	        modeleCaisses.addRow(new Object[] {
	            caisse.getIdCaisse(),
	            caisse.getIdReparateur(),
	            caisse.getDateCreation(),
	            caisse.getSoldeActuel() + " DH"
	        });
	    }
	}
	private void chargerTransactions(Long idReparateur) {

	    modeleTransactions.setRowCount(0);

	    List<TransactionCaisse> transactions =
	        consultationService.consulterHistorique(idReparateur);

	    for (TransactionCaisse t : transactions) {

	        modeleTransactions.addRow(new Object[] {
	            t.getDateTransaction(),
	            t.getTypeTransaction(),
	            t.getMontant() + " DH",
	            t.getDescription()
	        });
	    }
	}
}

