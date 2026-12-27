package ma.emsi.reparation.gestionreparations.presentation;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import ma.emsi.reparation.gestionreparations.entity.StatutAppareil;

final class UiUtils {

    static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private UiUtils() {}

    static Color couleur(StatutAppareil s) {
        return switch (s) {
            case EN_COURS -> new Color(0x1E6FD9);
            case BLOQUE   -> new Color(0xD9822B);
            case TERMINE  -> new Color(0x2E9E5B);
            case LIVRE    -> new Color(0x5B5B5B);
            case ANNULE   -> new Color(0xC23B3B);
        };
    }

    static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    static String dh(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP).toPlainString() + " DH";
    }

    /** Lit un montant saisi (virgule ou point acceptés) ; champ vide = 0. */
    static BigDecimal lireMontant(String texte, String champ) {
        String t = texte == null ? "" : texte.trim().replace(',', '.').replace(" ", "");
        if (t.isEmpty()) return BigDecimal.ZERO;
        try {
            BigDecimal v = new BigDecimal(t);
            if (v.signum() < 0) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Montant invalide pour « " + champ + " » : " + texte);
        }
    }

    static void erreur(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /** Affiche les statuts en couleur et en gras dans les tableaux. */
    static class RenduStatut extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selection,
                                                       boolean focus, int ligne, int colonne) {
            Component c = super.getTableCellRendererComponent(table, valeur, selection, focus, ligne, colonne);
            if (valeur instanceof StatutAppareil s && !selection) {
                c.setForeground(couleur(s));
            }
            c.setFont(c.getFont().deriveFont(Font.BOLD));
            return c;
        }
    }
}
