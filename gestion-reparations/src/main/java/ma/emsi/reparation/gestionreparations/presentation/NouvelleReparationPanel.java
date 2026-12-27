package ma.emsi.reparation.gestionreparations.presentation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import ma.emsi.reparation.gestionreparations.entity.Client;
import ma.emsi.reparation.gestionreparations.entity.Ticket;
import ma.emsi.reparation.gestionreparations.service.TicketService;
import ma.emsi.reparation.gestionreparations.service.TicketService.SaisieAppareil;

/** Écran 1 : formulaire « Nouvelle réparation » (un client + N appareils + coût et avance). */
class NouvelleReparationPanel extends JPanel {

    private final TicketService service;
    private final Long reparateurConnecte;
    private final Runnable apresCreation;

    private final JTextField nom = new JTextField(16);
    private final JTextField prenom = new JTextField(16);
    private final JTextField telephone = new JTextField(14);
    private final JTextField coutTotal = new JTextField(10);
    private final JTextField avance = new JTextField(10);
    private final SaisieAppareilPanel formulaireAppareil = new SaisieAppareilPanel();
    private final ModeleAppareilsSaisis modele = new ModeleAppareilsSaisis();
    private final JTable tableAppareils = new JTable(modele);

    NouvelleReparationPanel(TicketService service, Long reparateurConnecte, Runnable apresCreation) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.reparateurConnecte = reparateurConnecte;
        this.apresCreation = apresCreation;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel client = new JPanel(new GridBagLayout());
        client.setBorder(BorderFactory.createTitledBorder("Client"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = 0;
        c.gridx = 0; client.add(new JLabel("Nom * :"), c);
        c.gridx = 1; client.add(nom, c);
        c.gridx = 2; client.add(new JLabel("Prénom :"), c);
        c.gridx = 3; client.add(prenom, c);
        c.gridx = 4; client.add(new JLabel("Téléphone * :"), c);
        c.gridx = 5; client.add(telephone, c);

        JPanel paiement = new JPanel(new FlowLayout(FlowLayout.LEFT));
        paiement.setBorder(BorderFactory.createTitledBorder("Paiement"));
        paiement.add(new JLabel("Coût total estimé (DH) :"));
        paiement.add(coutTotal);
        paiement.add(new JLabel("   Avance versée (DH) :"));
        paiement.add(avance);
        paiement.add(new JLabel("   Réparateur responsable : " + reparateurConnecte));

        JButton ajouter = new JButton("➕ Ajouter l'appareil à la liste");
        ajouter.addActionListener(e -> ajouterAppareilALaListe());
        JPanel barreAjout = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        barreAjout.add(ajouter);

        JPanel haut = new JPanel();
        haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
        haut.add(client);
        haut.add(paiement);
        haut.add(Box.createVerticalStrut(4));
        haut.add(formulaireAppareil);
        haut.add(barreAjout);

        tableAppareils.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAppareils.setRowHeight(22);
        JScrollPane liste = new JScrollPane(tableAppareils);
        liste.setBorder(BorderFactory.createTitledBorder("Appareils de ce ticket"));

        JButton retirer = new JButton("Retirer l'appareil sélectionné");
        retirer.addActionListener(e -> {
            int l = tableAppareils.getSelectedRow();
            if (l >= 0) modele.retirer(l);
        });
        JButton reinitialiser = new JButton("Réinitialiser");
        reinitialiser.addActionListener(e -> reinitialiser());
        JButton creer = new JButton("✔ Créer le ticket de réparation");
        creer.setFont(creer.getFont().deriveFont(Font.BOLD));
        creer.addActionListener(e -> creerTicket());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(retirer);
        actions.add(reinitialiser);
        actions.add(creer);

        add(haut, BorderLayout.NORTH);
        add(liste, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    private void ajouterAppareilALaListe() {
        try {
            SaisieAppareil s = formulaireAppareil.lire();
            boolean doublon = !s.numeroSerie().isEmpty() && modele.appareils.stream()
                    .anyMatch(a -> a.numeroSerie().equalsIgnoreCase(s.numeroSerie()));
            if (doublon) throw new IllegalArgumentException("Ce n° de série est déjà dans la liste");
            modele.ajouter(s);
            formulaireAppareil.vider();
        } catch (IllegalArgumentException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void creerTicket() {
        try {
            if (modele.appareils.isEmpty()) {
                throw new IllegalArgumentException("Ajoutez au moins un appareil (bouton « Ajouter l'appareil à la liste »)");
            }
            Client client = new Client(nom.getText(), prenom.getText(), telephone.getText());
            BigDecimal cout = UiUtils.lireMontant(coutTotal.getText(), "Coût total");
            BigDecimal av = UiUtils.lireMontant(avance.getText(), "Avance");
            Ticket t = service.creerTicket(client, reparateurConnecte, new ArrayList<>(modele.appareils), cout, av);

            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(t.getCodeSuivi()), null);
            JLabel msg = new JLabel("<html>Ticket créé pour <b>" + t.getClient().nomComplet() + "</b> ("
                    + t.getAppareils().size() + " appareil(s)).<br>Reste à payer : "
                    + UiUtils.dh(t.calculerMontantRestant()) + "<br><br>Code de suivi à remettre au client :<br>"
                    + "<span style='font-size:18px'><b>" + t.getCodeSuivi() + "</b></span>"
                    + "<br><br><i>(copié dans le presse-papiers)</i></html>");
            JOptionPane.showMessageDialog(this, msg, "Ticket créé", JOptionPane.INFORMATION_MESSAGE);
            reinitialiser();
            apresCreation.run();
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void reinitialiser() {
        nom.setText("");
        prenom.setText("");
        telephone.setText("");
        coutTotal.setText("");
        avance.setText("");
        formulaireAppareil.vider();
        modele.vider();
        nom.requestFocusInWindow();
    }

    /** Appareils saisis mais pas encore enregistrés. */
    private static class ModeleAppareilsSaisis extends AbstractTableModel {
        private static final String[] COLONNES = {"#", "Type", "Marque", "Modèle", "N° série", "Type de problème", "Problème signalé"};
        final List<SaisieAppareil> appareils = new ArrayList<>();

        void ajouter(SaisieAppareil s) { appareils.add(s); fireTableDataChanged(); }
        void retirer(int i) { appareils.remove(i); fireTableDataChanged(); }
        void vider() { appareils.clear(); fireTableDataChanged(); }

        @Override public int getRowCount() { return appareils.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }

        @Override
        public Object getValueAt(int l, int c) {
            SaisieAppareil s = appareils.get(l);
            return switch (c) {
                case 0 -> l + 1;
                case 1 -> s.type();
                case 2 -> s.marque();
                case 3 -> s.modele();
                case 4 -> s.numeroSerie();
                case 5 -> s.typeProbleme();
                default -> s.problemeSignale();
            };
        }
    }
}
