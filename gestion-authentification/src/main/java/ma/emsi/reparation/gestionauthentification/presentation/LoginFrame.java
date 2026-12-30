package ma.emsi.reparation.gestionauthentification.presentation;

import java.awt.GridLayout;
import javax.swing.*;
import ma.emsi.reparation.gestionauthentification.entity.Role;
import ma.emsi.reparation.gestionauthentification.entity.Utilisateur;
import ma.emsi.reparation.gestionauthentification.service.UtilisateurService;

public class LoginFrame extends JFrame {

    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMotDePasse = new JPasswordField();
    private final UtilisateurService service = new UtilisateurService();

    public LoginFrame() {
        setTitle("Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 180);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(panel);

        panel.add(new JLabel("Login :"));
        panel.add(champLogin);
        panel.add(new JLabel("Mot de passe :"));
        panel.add(champMotDePasse);
        panel.add(new JLabel());

        JButton bouton = new JButton("Se connecter");
        bouton.addActionListener(e -> connecter());
        panel.add(bouton);
        getRootPane().setDefaultButton(bouton);
    }

    private void connecter() {
        try {
            Utilisateur u = service.connecter(champLogin.getText(),
                    new String(champMotDePasse.getPassword()));
            dispose();
            if (u.isPremiereConnexion()) {
                new ChangementMotDePasseFrame().setVisible(true);
            } else {
                ouvrirAccueil(u);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    static void ouvrirAccueil(Utilisateur u) {
        if (u.getRole() == Role.PROPRIETAIRE) {
            new CreationReparateurFrame().setVisible(true);
        } else {
            JOptionPane.showMessageDialog(null, "Bienvenue " + u.getPrenom() + " (" + u.getRole() + ")");
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new UtilisateurService().initialiserProprietaire();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}