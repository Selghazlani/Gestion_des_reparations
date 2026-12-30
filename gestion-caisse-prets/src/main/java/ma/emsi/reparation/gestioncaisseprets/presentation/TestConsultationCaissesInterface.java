package ma.emsi.reparation.gestioncaisseprets.presentation;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TestConsultationCaissesInterface {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Consultation des caisses");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(1000, 650);
            frame.setLocationRelativeTo(null);

            frame.setContentPane(new ConsultationCaissesPanel());

            frame.setVisible(true);
        });
    }
}