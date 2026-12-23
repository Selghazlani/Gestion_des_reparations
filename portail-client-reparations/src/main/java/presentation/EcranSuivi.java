package presentation;

import service.AppareilDTO;
import service.TicketDTO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/** Vue de suivi détaillée d'un ticket : infos, tableau des appareils, répartition par statut et montants. */
public class EcranSuivi extends JPanel {

    private static final String DEVISE = "DH";
    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final DecimalFormat formatMontant = creerFormatMontant();

    private final JLabel valeurCode = new JLabel();
    private final JLabel valeurClient = new JLabel();
    private final JLabel valeurDate = new JLabel();

    private final ModeleAppareils modele = new ModeleAppareils();
    private final JTable tableau = new JTable(modele) {
        @Override
        public String getToolTipText(MouseEvent e) { // le problème signalé peut être long : on l'affiche en infobulle
            int ligne = rowAtPoint(e.getPoint());
            int colonne = columnAtPoint(e.getPoint());
            return (ligne < 0 || colonne < 0) ? null : String.valueOf(getValueAt(ligne, colonne));
        }
    };

    private final JLabel valeurNombre = new JLabel();
    private final JLabel valeurStatuts = new JLabel();
    private final JLabel valeurTotal = new JLabel();
    private final JLabel valeurAvance = new JLabel();
    private final JLabel valeurReste = new JLabel();

    public EcranSuivi(Runnable auClicNouvelleRecherche) {
        Objects.requireNonNull(auClicNouvelleRecherche);
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        add(construireEntete(), BorderLayout.NORTH);
        add(construireTableau(), BorderLayout.CENTER);
        add(construireBas(auClicNouvelleRecherche), BorderLayout.SOUTH);
    }

    /** Remplit l'écran avec le ticket reçu du service. À appeler dans le thread d'interface. */
    public void afficher(TicketDTO ticket) {
        valeurCode.setText(ticket.codeSuivi());
        valeurClient.setText(ticket.nomClient());
        valeurDate.setText(ticket.dateCreation() == null ? "-" : FORMAT_DATE.format(ticket.dateCreation()));

        modele.remplacer(ticket.appareils());

        valeurNombre.setText(String.valueOf(ticket.nombreAppareils()));
        valeurStatuts.setText(ticket.appareils().isEmpty()
                ? "Aucun appareil"
                : ticket.nombreAppareilsParStatut().entrySet().stream() // Stream groupingBy (voir TicketDTO)
                .map(e -> e.getKey() + " : " + e.getValue())
                .collect(Collectors.joining("   |   ")));

        valeurTotal.setText(formater(ticket.coutTotal()));
        valeurAvance.setText(formater(ticket.avance()));
        valeurReste.setText(formater(ticket.resteAPayer()));
        valeurReste.setForeground(ticket.resteAPayer().signum() > 0 ? new Color(190, 90, 0) : new Color(0, 120, 0));
    }

    private JPanel construireEntete() {
        JPanel panneau = new JPanel(new GridBagLayout());
        panneau.setBorder(BorderFactory.createTitledBorder("Ticket de réparation"));
        valeurCode.setFont(valeurCode.getFont().deriveFont(Font.BOLD, 16f));
        ajouterLigne(panneau, 0, "Code de suivi :", valeurCode);
        ajouterLigne(panneau, 1, "Client :", valeurClient);
        ajouterLigne(panneau, 2, "Date de création :", valeurDate);
        return panneau;
    }

    private JScrollPane construireTableau() {
        tableau.setRowHeight(26);
        tableau.setFillsViewportHeight(true);
        tableau.getTableHeader().setReorderingAllowed(false);

        int[] largeurs = {130, 100, 130, 280, 90, 100};
        for (int i = 0; i < largeurs.length; i++) {
            tableau.getColumnModel().getColumn(i).setPreferredWidth(largeurs[i]);
        }
        DefaultTableCellRenderer droite = new DefaultTableCellRenderer();
        droite.setHorizontalAlignment(SwingConstants.RIGHT);
        tableau.getColumnModel().getColumn(5).setCellRenderer(droite);

        JScrollPane defilement = new JScrollPane(tableau);
        defilement.setBorder(BorderFactory.createTitledBorder("Appareils"));
        return defilement;
    }

    private JPanel construireBas(Runnable auClicNouvelleRecherche) {
        JPanel resume = new JPanel(new GridBagLayout());
        resume.setBorder(BorderFactory.createTitledBorder("Résumé"));
        ajouterLigne(resume, 0, "Nombre d'appareils :", valeurNombre);
        ajouterLigne(resume, 1, "Appareils par statut :", valeurStatuts);
        ajouterLigne(resume, 2, "Coût total :", valeurTotal);
        ajouterLigne(resume, 3, "Déjà payé :", valeurAvance);
        valeurReste.setFont(valeurReste.getFont().deriveFont(Font.BOLD, 16f));
        ajouterLigne(resume, 4, "Reste à payer :", valeurReste);

        JButton boutonNouvelle = new JButton("Nouvelle recherche");
        boutonNouvelle.addActionListener(e -> auClicNouvelleRecherche.run());
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(boutonNouvelle);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(resume, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        return bas;
    }

    private static void ajouterLigne(JPanel panneau, int ligne, String libelle, JLabel valeur) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 8, 3, 8);
        c.gridy = ligne;
        c.anchor = GridBagConstraints.WEST;

        JLabel etiquette = new JLabel(libelle);
        etiquette.setFont(etiquette.getFont().deriveFont(Font.BOLD));
        c.gridx = 0;
        panneau.add(etiquette, c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panneau.add(valeur, c);
    }

    private String formater(BigDecimal montant) {
        return formatMontant.format(montant) + " " + DEVISE;
    }

    private static DecimalFormat creerFormatMontant() {
        DecimalFormatSymbols symboles = new DecimalFormatSymbols(Locale.FRANCE);
        symboles.setGroupingSeparator(' '); // espace simple, affiché correctement par toutes les polices
        return new DecimalFormat("#,##0.00", symboles);
    }

    /** Modèle de tableau en lecture seule (aucune cellule éditable). */
    private final class ModeleAppareils extends AbstractTableModel {

        private final String[] colonnes = {"Type", "Marque", "Modèle", "Problème", "Statut", "Coût"};
        private List<AppareilDTO> lignes = List.of();

        void remplacer(List<AppareilDTO> nouvellesLignes) {
            this.lignes = nouvellesLignes;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return lignes.size();
        }

        @Override
        public int getColumnCount() {
            return colonnes.length;
        }

        @Override
        public String getColumnName(int colonne) {
            return colonnes[colonne];
        }

        @Override
        public Object getValueAt(int ligne, int colonne) {
            AppareilDTO a = lignes.get(ligne);
            return switch (colonne) {
                case 0 -> a.type();
                case 1 -> a.marque();
                case 2 -> a.modele();
                case 3 -> a.probleme();
                case 4 -> a.statut();
                case 5 -> formater(a.cout());
                default -> "";
            };
        }
    }
}
