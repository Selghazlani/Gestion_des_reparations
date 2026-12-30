package ma.emsi.reparation.portailclient.presentation;

import ma.emsi.reparation.portailclient.service.AppareilDto;
import ma.emsi.reparation.portailclient.service.TicketDto;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Suivi détaillé d'un ticket : infos, appareils, nombre par statut, coût total, déjà payé, reste à payer. */
public class SuiviTicketFrame extends JFrame {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String[] COLONNES = {"Type", "Marque", "Modèle", "Problème", "Statut", "Coût"};

    public SuiviTicketFrame(TicketDto ticket, Runnable auClicNouvelleRecherche) {
        setTitle("Suivi du ticket " + ticket.codeSuivi());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);

        JPanel contenu = new JPanel(new BorderLayout(10, 10));
        contenu.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(contenu);

        // 1. Infos du ticket
        JPanel infos = new JPanel(new GridLayout(3, 1));
        infos.add(new JLabel("Code de suivi : " + ticket.codeSuivi()));
        infos.add(new JLabel("Client : " + ticket.nomClient()));
        infos.add(new JLabel("Date de création : " + ticket.dateCreation().format(FORMAT_DATE)));
        contenu.add(infos, BorderLayout.NORTH);

        // 2. Tableau des appareils (non modifiable)
        Object[][] lignes = ticket.appareils().stream()
                .map(a -> new Object[]{a.type(), a.marque(), a.modele(), a.probleme(), a.statut(), formater(a.cout())})
                .toArray(Object[][]::new);
        JTable tableau = new JTable(new DefaultTableModel(lignes, COLONNES) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        });
        contenu.add(new JScrollPane(tableau), BorderLayout.CENTER);

        // 3. Nombre d'appareils par statut (Stream groupingBy)
        Map<String, Long> parStatut = ticket.appareils().stream()
                .collect(Collectors.groupingBy(AppareilDto::statut, TreeMap::new, Collectors.counting()));
        String statuts = parStatut.isEmpty() ? "aucun appareil"
                : parStatut.entrySet().stream()
                        .map(e -> e.getKey() + " : " + e.getValue())
                        .collect(Collectors.joining("   |   "));

        // 4. Montants et bouton
        JLabel reste = new JLabel("Reste à payer : " + formater(ticket.resteAPayer()));
        reste.setFont(reste.getFont().deriveFont(Font.BOLD, 16f));

        JButton boutonNouvelleRecherche = new JButton("Nouvelle recherche");
        boutonNouvelleRecherche.addActionListener(e -> {
            dispose();
            auClicNouvelleRecherche.run();
        });
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(boutonNouvelleRecherche);

        JPanel bas = new JPanel(new GridLayout(0, 1));
        bas.add(new JLabel("Appareils par statut : " + statuts));
        bas.add(new JLabel("Coût total : " + formater(ticket.coutTotal())));
        bas.add(new JLabel("Déjà payé : " + formater(ticket.avance())));
        bas.add(reste);
        bas.add(boutons);
        contenu.add(bas, BorderLayout.SOUTH);
    }

    private static String formater(BigDecimal montant) {
        return String.format("%.2f DH", montant);
    }
}
