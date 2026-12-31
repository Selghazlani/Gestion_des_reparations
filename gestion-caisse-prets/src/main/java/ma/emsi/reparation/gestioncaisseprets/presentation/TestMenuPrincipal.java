package ma.emsi.reparation.gestioncaisseprets.presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TestMenuPrincipal {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Gestion des réparations");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1100, 700);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(new MenuPrincipalPanel(1L));

            frame.setVisible(true);
        });
    }
}
