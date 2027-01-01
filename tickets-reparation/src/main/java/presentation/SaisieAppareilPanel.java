package presentation;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import entity.Appareil;
import service.TicketService.SaisieAppareil;

/** Sous-formulaire de saisie d'un appareil (formulaire de création + boîtes « ajouter » / « modifier »). */
class SaisieAppareilPanel extends JPanel {

    private static final String[] TYPES = {"PC portable", "PC fixe", "Écran", "Imprimante", "Serveur",
            "Tablette", "Smartphone", "Disque dur / SSD", "Routeur / Switch", "Autre"};

    private final JComboBox<String> type = new JComboBox<>(TYPES);
    private final JTextField marque = new JTextField(14);
    private final JTextField modele = new JTextField(14);
    private final JTextField numeroSerie = new JTextField(14);
    private final JComboBox<String> typeProbleme = new JComboBox<>(Appareil.TYPES_PROBLEME);
    private final JTextArea problemeSignale = new JTextArea(3, 30);
    private final JTextField prix = new JTextField(8);

    SaisieAppareilPanel() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Appareil"));
        type.setEditable(true);
        problemeSignale.setLineWrap(true);
        problemeSignale.setWrapStyleWord(true);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        ligne(c, 0, "Type * :", type, "Marque * :", marque);
        ligne(c, 1, "Modèle :", modele, "N° de série :", numeroSerie);
        ligne(c, 2, "Type de problème * :", typeProbleme, "Prix (DH) * :", prix);
        c.gridy = 3; c.gridx = 0; c.weightx = 0;
        add(new JLabel("Problème signalé * :"), c);
        c.gridx = 1; c.gridwidth = 3; c.weightx = 1;
        add(new JScrollPane(problemeSignale), c);
        c.gridwidth = 1;
    }

    private void ligne(GridBagConstraints c, int y, String l1, Component f1, String l2, Component f2) {
        c.gridy = y;
        c.gridx = 0; c.weightx = 0; add(new JLabel(l1), c);
        c.gridx = 1; c.weightx = 1; add(f1, c);
        c.gridx = 2; c.weightx = 0; add(new JLabel(l2), c);
        c.gridx = 3; c.weightx = 1; add(f2, c);
    }

    SaisieAppareil lire() {
        String t = String.valueOf(type.getEditor().getItem()).trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Le type d'appareil est obligatoire");
        if (marque.getText().isBlank()) throw new IllegalArgumentException("La marque est obligatoire");
        if (problemeSignale.getText().isBlank()) throw new IllegalArgumentException("Décrivez le problème signalé");
        if (prix.getText().isBlank()) throw new IllegalArgumentException("Indiquez le prix de l'appareil");
        return new SaisieAppareil(t, marque.getText().trim(), modele.getText().trim(),
                numeroSerie.getText().trim(), (String) typeProbleme.getSelectedItem(), problemeSignale.getText().trim(),
                UiUtils.lireMontant(prix.getText(), "Prix"));
    }

    void remplir(Appareil a) {
        type.setSelectedItem(a.getType());
        marque.setText(a.getMarque());
        modele.setText(a.getModele());
        numeroSerie.setText(a.getNumeroSerie());
        typeProbleme.setSelectedItem(a.getTypeProbleme());
        problemeSignale.setText(a.getProblemeSignale());
        prix.setText(a.getPrix().toPlainString());
    }

    void vider() {
        type.setSelectedIndex(0);
        marque.setText("");
        modele.setText("");
        numeroSerie.setText("");
        typeProbleme.setSelectedIndex(0);
        problemeSignale.setText("");
        prix.setText("");
        marque.requestFocusInWindow();
    }
}
