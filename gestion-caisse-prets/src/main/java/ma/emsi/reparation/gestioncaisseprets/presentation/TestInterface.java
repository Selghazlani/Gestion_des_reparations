
package ma.emsi.reparation.gestioncaisseprets.presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import ma.emsi.reparation.util.HibernateUtil;

public class TestInterface {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Gestion de caisse");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(new AccueilCaissePanel(1L));

            frame.setVisible(true);
        });
    }
}
