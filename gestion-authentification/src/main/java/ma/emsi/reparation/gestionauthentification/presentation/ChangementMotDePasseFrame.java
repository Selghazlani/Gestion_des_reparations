package ma.emsi.reparation.gestionauthentification.presentation;

import java.awt.GridLayout;
import java.util.Arrays;
import javax.swing.*;
import ma.emsi.reparation.gestionauthentification.service.SessionUtilisateur;
import ma.emsi.reparation.gestionauthentification.service.UtilisateurService;

public class ChangementMotDePasseFrame extends JFrame {

    private final JPasswordField champNouveau = new JPasswordField();
    private final JPasswordField champConfirmation = new JPasswordField();
    private final UtilisateurService service = new UtilisateurService();

    public ChangementMotDePasseFrame() {
        setTitle("Nouveau mot de passe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 180);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(panel);

        panel.add(new JLabel("Nouveau mot de passe :"));
        panel.add(champNouveau);
        panel.add(new JLabel("Confirmation :"));
        panel.add(champConfirmation);
        panel.add(new JLabel());

        JButton bouton = new JButton("Valider");
        bouton.addActionListener(e -> valider());
        panel.add(bouton);
        getRootPane().setDefaultButton(bouton);
    }

    private void valider() {
        if (!Arrays.equals(champNouveau.getPassword(), champConfirmation.getPassword())) {
            JOptionPane.showMessageDialog(this, "Les deux mots de passe sont différents");
            return;
        }
        try {
            service.changerMotDePasse(new String(champNouveau.getPassword()));
            dispose();
            LoginFrame.ouvrirAccueil(SessionUtilisateur.getUtilisateur());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}