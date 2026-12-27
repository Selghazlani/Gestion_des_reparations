package ma.emsi.reparation.gestionboutiquestatistiques.presentation;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public final class TableauDeBordPanel extends JPanel {
    private final Map<String, JLabel> chiffres = new java.util.LinkedHashMap<>();
    private final Map<StatutAppareil, JProgressBar> barres = new EnumMap<>(StatutAppareil.class);
    private final JLabel periode = new JLabel("Sélectionnez une période.");

    public TableauDeBordPanel() {
        super(new BorderLayout(10, 16));
        setBorder(new EmptyBorder(16, 16, 16, 16));
        JPanel kpis = new JPanel(new GridLayout(2, 3, 12, 12));
        for (String nom : new String[]{"Tickets reçus", "Appareils", "Recettes", "Dépenses", "Résultat net", "Solde actuel des caisses"}) {
            JPanel bloc = new JPanel(new BorderLayout(4, 8));
            bloc.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215, 222, 230)),
                    new EmptyBorder(16, 15, 16, 15)));
            JLabel chiffre = new JLabel("—");
            chiffre.setFont(chiffre.getFont().deriveFont(Font.BOLD, 23f));
            bloc.add(new JLabel(nom), BorderLayout.NORTH);
            bloc.add(chiffre, BorderLayout.CENTER); kpis.add(bloc); chiffres.put(nom, chiffre);
        }
        JPanel haut = new JPanel(new BorderLayout(0, 10)); haut.add(periode, BorderLayout.NORTH); haut.add(kpis, BorderLayout.CENTER);
        add(haut, BorderLayout.NORTH);
        JPanel statuts = new JPanel(new GridLayout(6, 1, 0, 9));
        statuts.setBorder(BorderFactory.createTitledBorder("Statuts actuels des appareils des tickets reçus pendant la période"));
        for (StatutAppareil statut : StatutAppareil.values()) {
            JPanel ligne = new JPanel(new BorderLayout(12, 0));
            JLabel label = new JLabel(statut.toString().replace('_', ' '));
            label.setPreferredSize(new Dimension(110, 24));
            JProgressBar barre = new JProgressBar(0, 100);
            barre.setStringPainted(true); barre.setString("—");
            barre.setForeground(new Color(38, 111, 159));
            ligne.add(label, BorderLayout.WEST); ligne.add(barre, BorderLayout.CENTER);
            statuts.add(ligne); barres.put(statut, barre);
        }
        statuts.add(new JLabel("Les soldes sont des valeurs actuelles, indépendantes de la période."));
        add(statuts, BorderLayout.CENTER);
    }

    public void afficher(RapportBoutique r) {
        periode.setText("Période : " + r.periode().debut() + " au " + r.periode().fin());
        chiffres.get("Tickets reçus").setText(Long.toString(r.tickets()));
        chiffres.get("Appareils").setText(Long.toString(r.nombreAppareils()));
        chiffres.get("Recettes").setText(GestionBoutiqueFrame.dh(r.recettes()));
        chiffres.get("Dépenses").setText(GestionBoutiqueFrame.dh(r.depenses()));
        chiffres.get("Résultat net").setText(GestionBoutiqueFrame.dh(r.resultatNet()));
        chiffres.get("Solde actuel des caisses").setText(GestionBoutiqueFrame.dh(r.soldeActuel()));
        for (StatutAppareil statut : StatutAppareil.values()) {
            long n = r.appareilsParStatut().getOrDefault(statut, 0L);
            int pourcent = r.nombreAppareils() == 0 ? 0 : (int)Math.round(n * 100.0 / r.nombreAppareils());
            barres.get(statut).setValue(pourcent);
            barres.get(statut).setString(n + " appareil(s) • " + pourcent + " %");
        }
    }
}

