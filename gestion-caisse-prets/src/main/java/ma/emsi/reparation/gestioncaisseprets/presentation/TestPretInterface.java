package ma.emsi.reparation.gestioncaisseprets.presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TestPretInterface {
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Gestion des prêts");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(600, 350);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(new PretPanel(1L));

            frame.setVisible(true);
        });
    }
}