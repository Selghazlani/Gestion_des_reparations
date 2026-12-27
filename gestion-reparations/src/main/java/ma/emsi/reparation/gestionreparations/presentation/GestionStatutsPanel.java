package ma.emsi.reparation.gestionreparations.presentation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;

import ma.emsi.reparation.gestionreparations.entity.Appareil;
import ma.emsi.reparation.gestionreparations.entity.HistoriqueStatut;
import ma.emsi.reparation.gestionreparations.entity.StatutAppareil;
import ma.emsi.reparation.gestionreparations.entity.Ticket;
import ma.emsi.reparation.gestionreparations.service.TicketService;

/** Écran 2 : gestion des statuts des réparations (tickets, appareils, workflow, historique, paiements). */
class GestionStatutsPanel extends JPanel {

    private static final String TOUS = "Tous les statuts";

    private final TicketService service;
    private final Long reparateurConnecte;

    private final JTextField recherche = new JTextField(18);
    private final JComboBox<Object> filtre = new JComboBox<>();
    private final JCheckBox mesTickets = new JCheckBox("Mes tickets uniquement", true);
    private final ModeleTickets modeleTickets = new ModeleTickets();
    private final JTable tableTickets = new JTable(modeleTickets);
    private final ModeleAppareils modeleAppareils = new ModeleAppareils();
    private final JTable tableAppareils = new JTable(modeleAppareils);

    private final JLabel appareilSelectionne = new JLabel("Aucun appareil sélectionné");
    private final JComboBox<StatutAppareil> nouveauStatut = new JComboBox<>();
    private final JTextField commentaire = new JTextField(22);
    private final JButton appliquer = new JButton("Appliquer le statut");
    private final JTextArea historique = new JTextArea(8, 30);
    private final JButton[] actionsTicket = new JButton[5];

    GestionStatutsPanel(TicketService service, Long reparateurConnecte) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.reparateurConnecte = reparateurConnecte;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(barreRecherche(), BorderLayout.NORTH);

        configurer(tableTickets);
        configurer(tableAppareils);
        tableTickets.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) afficherTicket(); });
        tableAppareils.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) afficherAppareil(); });

        JScrollPane hautScroll = new JScrollPane(tableTickets);
        hautScroll.setBorder(BorderFactory.createTitledBorder("Tickets de réparation"));
        JScrollPane basScroll = new JScrollPane(tableAppareils);
        basScroll.setBorder(BorderFactory.createTitledBorder("Appareils du ticket sélectionné"));

        JPanel bas = new JPanel(new BorderLayout(8, 8));
        bas.add(basScroll, BorderLayout.CENTER);
        bas.add(panneauWorkflow(), BorderLayout.EAST);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, hautScroll, bas);
        split.setResizeWeight(0.42);
        add(split, BorderLayout.CENTER);
        actualiser();
    }

    private JPanel barreRecherche() {
        DefaultComboBoxModel<Object> m = new DefaultComboBoxModel<>();
        m.addElement(TOUS);
        for (StatutAppareil s : StatutAppareil.values()) m.addElement(s);
        filtre.setModel(m);
        filtre.addActionListener(e -> actualiser());
        mesTickets.addActionListener(e -> actualiser());

        JButton chercher = new JButton("Rechercher");
        chercher.addActionListener(e -> rechercher());
        recherche.addActionListener(e -> rechercher());
        JButton rafraichir = new JButton("Actualiser");
        rafraichir.addActionListener(e -> { recherche.setText(""); actualiser(); });

        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Code de suivi :"));
        p.add(recherche);
        p.add(chercher);
        p.add(new JLabel("   Statut d'appareil :"));
        p.add(filtre);
        p.add(mesTickets);
        p.add(rafraichir);
        return p;
    }

    private JPanel panneauWorkflow() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Workflow de l'appareil"));
        p.setPreferredSize(new Dimension(400, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.weightx = 1;

        appareilSelectionne.setFont(appareilSelectionne.getFont().deriveFont(Font.BOLD));
        c.gridy = 0; p.add(appareilSelectionne, c);
        c.gridy = 1; p.add(new JLabel("Nouveau statut (transitions autorisées) :"), c);
        c.gridy = 2; p.add(nouveauStatut, c);
        c.gridy = 3; p.add(new JLabel("Commentaire (obligatoire si Bloqué) :"), c);
        c.gridy = 4; p.add(commentaire, c);
        appliquer.addActionListener(e -> appliquerStatut());
        c.gridy = 5; p.add(appliquer, c);

        historique.setEditable(false);
        historique.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane hs = new JScrollPane(historique);
        hs.setBorder(BorderFactory.createTitledBorder("Historique des statuts"));
        c.gridy = 6; c.weighty = 1; c.fill = GridBagConstraints.BOTH; p.add(hs, c);

        String[] libelles = {"Ajouter un appareil", "Modifier l'appareil", "Retirer l'appareil", "Encaisser un paiement", "Annuler le ticket"};
        Runnable[] actions = {this::ajouterAppareil, this::modifierAppareil, this::retirerAppareil, this::encaisser, this::annulerTicket};
        JPanel boutons = new JPanel(new GridLayout(0, 2, 4, 4));
        for (int i = 0; i < libelles.length; i++) {
            Runnable r = actions[i];
            actionsTicket[i] = new JButton(libelles[i]);
            actionsTicket[i].addActionListener(e -> r.run());
            boutons.add(actionsTicket[i]);
        }
        c.gridy = 7; c.weighty = 0; c.fill = GridBagConstraints.HORIZONTAL; p.add(boutons, c);
        activerWorkflow(false);
        return p;
    }

    private static void configurer(JTable t) {
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(22);
        t.setDefaultRenderer(StatutAppareil.class, new UiUtils.RenduStatut());
    }

    // ---------------- Actions ----------------

    void actualiser() {
        String garder = ticketSelectionne() == null ? null : ticketSelectionne().getCodeSuivi();
        try {
            StatutAppareil f = filtre.getSelectedItem() instanceof StatutAppareil s ? s : null;
            List<Ticket> liste = mesTickets.isSelected()
                    ? service.consulterMesTickets(reparateurConnecte, f)
                    : service.listerTous().stream()
                        .filter(t -> f == null || t.getAppareils().stream().anyMatch(a -> a.getStatut() == f)).toList();
            modeleTickets.charger(liste);
            reselectionner(garder);
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void rechercher() {
        if (recherche.getText().isBlank()) { actualiser(); return; }
        try {
            modeleTickets.charger(List.of(service.rechercherParCode(recherche.getText())));
            tableTickets.setRowSelectionInterval(0, 0);
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void appliquerStatut() {
        Ticket t = ticketSelectionne();
        Appareil a = appareilSelectionne();
        StatutAppareil cible = (StatutAppareil) nouveauStatut.getSelectedItem();
        if (t == null || a == null || cible == null) return;
        if (cible == StatutAppareil.ANNULE && !confirmer("Annuler définitivement « " + a.libelle() + " » ?")) return;
        try {
            Ticket maj = service.changerStatut(t.getCodeSuivi(), a.getIdAppareil(), cible, commentaire.getText());
            commentaire.setText("");
            remplacer(maj, a.getIdAppareil());
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void ajouterAppareil() {
        Ticket t = ticketSelectionne();
        if (t == null) return;
        SaisieAppareilPanel f = new SaisieAppareilPanel();
        if (JOptionPane.showConfirmDialog(this, f, "Ajouter un appareil au ticket " + t.getCodeSuivi(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            remplacer(service.ajouterAppareil(t.getCodeSuivi(), f.lire()), null);
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void modifierAppareil() {
        Ticket t = ticketSelectionne();
        Appareil a = appareilSelectionne();
        if (t == null || a == null) return;
        SaisieAppareilPanel f = new SaisieAppareilPanel();
        f.remplir(a);
        if (JOptionPane.showConfirmDialog(this, f, "Modifier « " + a.libelle() + " »",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            remplacer(service.modifierAppareil(t.getCodeSuivi(), a.getIdAppareil(), f.lire()), a.getIdAppareil());
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void retirerAppareil() {
        Ticket t = ticketSelectionne();
        Appareil a = appareilSelectionne();
        if (t == null || a == null || !confirmer("Retirer « " + a.libelle() + " » du ticket ?")) return;
        try {
            remplacer(service.retirerAppareil(t.getCodeSuivi(), a.getIdAppareil()), null);
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void encaisser() {
        Ticket t = ticketSelectionne();
        if (t == null) return;
        String saisie = JOptionPane.showInputDialog(this, "Reste à payer : " + UiUtils.dh(t.calculerMontantRestant())
                + "\nMontant encaissé (DH) :", t.calculerMontantRestant().toPlainString());
        if (saisie == null) return;
        try {
            remplacer(service.enregistrerPaiement(t.getCodeSuivi(), UiUtils.lireMontant(saisie, "Montant")), idAppareilSelectionne());
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private void annulerTicket() {
        Ticket t = ticketSelectionne();
        if (t == null) return;
        String raison = JOptionPane.showInputDialog(this, "Raison de l'annulation du ticket " + t.getCodeSuivi() + " :");
        if (raison == null) return;
        try {
            remplacer(service.annulerTicket(t.getCodeSuivi(), raison), null);
        } catch (RuntimeException ex) {
            UiUtils.erreur(this, ex);
        }
    }

    private boolean confirmer(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ---------------- Affichage ----------------

    private void remplacer(Ticket maj, String appareilAReselectionner) {
        int l = tableTickets.getSelectedRow();
        modeleTickets.remplacer(l, maj);
        tableTickets.setRowSelectionInterval(l, l);
        afficherTicket();
        if (appareilAReselectionner != null) {
            for (int i = 0; i < modeleAppareils.appareils.size(); i++) {
                if (modeleAppareils.appareils.get(i).getIdAppareil().equals(appareilAReselectionner)) {
                    tableAppareils.setRowSelectionInterval(i, i);
                }
            }
        }
    }

    private void reselectionner(String code) {
        for (int i = 0; code != null && i < modeleTickets.tickets.size(); i++) {
            if (modeleTickets.tickets.get(i).getCodeSuivi().equals(code)) {
                tableTickets.setRowSelectionInterval(i, i);
                return;
            }
        }
        afficherTicket();
    }

    private void afficherTicket() {
        Ticket t = ticketSelectionne();
        modeleAppareils.charger(t == null ? List.of() : t.getAppareils());
        if (t != null && !t.getAppareils().isEmpty()) {
            tableAppareils.setRowSelectionInterval(0, 0);
        } else {
            afficherAppareil();
        }
    }

    private void afficherAppareil() {
        Ticket t = ticketSelectionne();
        Appareil a = appareilSelectionne();
        nouveauStatut.removeAllItems();
        historique.setText("");
        for (JButton b : actionsTicket) b.setEnabled(t != null);
        if (a == null) {
            appareilSelectionne.setText("Aucun appareil sélectionné");
            activerWorkflow(false);
            return;
        }
        String fin = a.getStatut().estFinal() ? " (état final)" : "";
        appareilSelectionne.setText("<html>" + a.libelle() + " — <span style='color:" + UiUtils.hex(UiUtils.couleur(a.getStatut()))
                + "'>" + a.getStatut().getLibelle() + "</span>" + fin + "</html>");
        for (StatutAppareil s : a.getStatut().statutsSuivants()) nouveauStatut.addItem(s);

        StringBuilder sb = new StringBuilder();
        for (HistoriqueStatut h : a.getHistorique()) {
            sb.append(h.getDate().format(UiUtils.DATE_HEURE)).append("  ")
              .append(h.getAncienStatut() == null ? "—" : h.getAncienStatut().getLibelle()).append(" → ")
              .append(h.getNouveauStatut().getLibelle());
            if (!h.getCommentaire().isBlank()) sb.append("\n      « ").append(h.getCommentaire()).append(" »");
            sb.append('\n');
        }
        historique.setText(sb.toString());
        historique.setCaretPosition(0);
        activerWorkflow(!a.getStatut().estFinal());
    }

    private void activerWorkflow(boolean actif) {
        nouveauStatut.setEnabled(actif);
        commentaire.setEnabled(actif);
        appliquer.setEnabled(actif);
    }

    private Ticket ticketSelectionne() {
        int l = tableTickets.getSelectedRow();
        return l < 0 || l >= modeleTickets.tickets.size() ? null : modeleTickets.tickets.get(l);
    }

    private Appareil appareilSelectionne() {
        int l = tableAppareils.getSelectedRow();
        return l < 0 || l >= modeleAppareils.appareils.size() ? null : modeleAppareils.appareils.get(l);
    }

    private String idAppareilSelectionne() {
        Appareil a = appareilSelectionne();
        return a == null ? null : a.getIdAppareil();
    }

    // ---------------- Modèles de tableau ----------------

    private static class ModeleTickets extends AbstractTableModel {
        private static final String[] COLONNES = {"Code de suivi", "Client", "Téléphone", "Créé le", "Appareils",
                "Coût total", "Reste à payer", "Statut global"};
        final List<Ticket> tickets = new ArrayList<>();

        void charger(List<Ticket> l) { tickets.clear(); tickets.addAll(l); fireTableDataChanged(); }
        void remplacer(int i, Ticket t) { tickets.set(i, t); fireTableRowsUpdated(i, i); }

        @Override public int getRowCount() { return tickets.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 7 ? StatutAppareil.class : Object.class; }

        @Override
        public Object getValueAt(int l, int c) {
            Ticket t = tickets.get(l);
            return switch (c) {
                case 0 -> t.getCodeSuivi();
                case 1 -> t.getClient().nomComplet();
                case 2 -> t.getClient().getTelephone();
                case 3 -> t.getDateCreation().format(UiUtils.DATE_HEURE);
                case 4 -> t.getAppareils().size();
                case 5 -> UiUtils.dh(t.getCoutTotal());
                case 6 -> UiUtils.dh(t.calculerMontantRestant());
                default -> t.calculerStatutGlobal();
            };
        }
    }

    private static class ModeleAppareils extends AbstractTableModel {
        private static final String[] COLONNES = {"Type", "Marque", "Modèle", "N° série", "Type de problème", "Problème signalé", "Statut"};
        final List<Appareil> appareils = new ArrayList<>();

        void charger(List<Appareil> l) { appareils.clear(); appareils.addAll(l); fireTableDataChanged(); }

        @Override public int getRowCount() { return appareils.size(); }
        @Override public int getColumnCount() { return COLONNES.length; }
        @Override public String getColumnName(int c) { return COLONNES[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 6 ? StatutAppareil.class : Object.class; }

        @Override
        public Object getValueAt(int l, int c) {
            Appareil a = appareils.get(l);
            return switch (c) {
                case 0 -> a.getType();
                case 1 -> a.getMarque();
                case 2 -> a.getModele();
                case 3 -> a.getNumeroSerie();
                case 4 -> a.getTypeProbleme();
                case 5 -> a.getProblemeSignale();
                default -> a.getStatut();
            };
        }
    }
}
