package ma.emsi.reparation.gestionboutiquestatistiques.presentation;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class RapportFinancierPanel extends JPanel {
    private final JLabel synthese = new JLabel("Aucun rapport chargé");
    private final JLabel parts = new JLabel(" ");
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Réparateur", "Tickets", "Appareils", "Recettes", "Dépenses", "Net", "Solde actuel",
                    "Part propriétaire", "Commission"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
        @Override public Class<?> getColumnClass(int c) { return c <= 2 ? Long.class : BigDecimal.class; }
    };
    public RapportFinancierPanel() {
        super(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel haut = new JPanel(new GridLayout(3, 1, 0, 6));
        synthese.setFont(synthese.getFont().deriveFont(Font.BOLD, 15f));
        haut.add(synthese); haut.add(parts);
        haut.add(new JLabel("Prêts internes exclus ; répartition indicative sur le net positif de chaque réparateur."));
        add(haut, BorderLayout.NORTH);
        JTable table = new JTable(modele);
        table.setRowHeight(27);
        table.setAutoCreateRowSorter(true);
        table.setDefaultRenderer(BigDecimal.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override protected void setValue(Object value) {
                setHorizontalAlignment(RIGHT);
                setText(value instanceof BigDecimal n ? dh(n) : "");
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JLabel("Coûts des tickets : montants cumulés actuels des tickets créés dans la période, pas des encaissements."),
                BorderLayout.SOUTH);
    }
    public void afficher(RapportBoutique r) {
        synthese.setText("Coût tickets : " + dh(r.coutTotal()) + "    |    Payé : " + dh(r.montantPaye())
                + "    |    Reste : " + dh(r.resteAPayer()));
        parts.setText("Pourcentage propriétaire : " + r.boutique().pourcentageProprietaire() + " %    |    Part propriétaire : "
                + dh(r.partProprietaire()) + "    |    Commissions : " + dh(r.partReparateurs()));
        Map<Long, PartFinanciere> index = r.parts().stream()
                .collect(Collectors.toMap(PartFinanciere::idReparateur, Function.identity()));
        modele.setRowCount(0);
        for (StatistiquesReparateur l : r.reparateurs()) {
            PartFinanciere part = index.get(l.idReparateur());
            modele.addRow(new Object[]{l.idReparateur(), l.tickets(), l.nombreAppareils(), l.recettes(), l.depenses(),
                    l.resultatNet(), l.soldeActuel(), part.partProprietaire(), part.partReparateur()});
        }
    }
    private static String dh(BigDecimal n) { return GestionBoutiqueFrame.dh(n); }
}

