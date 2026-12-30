package ma.emsi.reparation.gestionauthentification.presentation;

import java.awt.GridLayout;
import javax.swing.*;
import ma.emsi.reparation.gestionauthentification.service.ReparateurService;

public class CreationReparateurFrame extends JFrame {

    private final JTextField champNom = new JTextField();
    private final JTextField champPrenom = new JTextField();
    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMotDePasse = new JPasswordField();
    private final JTextField champPatente = new JTextField();
    private final ReparateurService service = new ReparateurService();

    public CreationReparateurFrame() {
        setTitle("Nouveau réparateur");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setContentPane(panel);

        panel.add(new JLabel("Nom :"));
        panel.add(champNom);
        panel.add(new JLabel("Prénom :"));
        panel.add(champPrenom);
        panel.add(new JLabel("Login :"));
        panel.add(champLogin);
        panel.add(new JLabel("Mot de passe provisoire :"));
        panel.add(champMotDePasse);
        panel.add(new JLabel("Numéro de patente :"));
        panel.add(champPatente);
        panel.add(new JLabel());

        JButton bouton = new JButton("Créer");
        bouton.addActionListener(e -> creer());
        panel.add(bouton);
        getRootPane().setDefaultButton(bouton);
    }

    private void creer() {
        try {
            service.creerReparateur(champNom.getText(), champPrenom.getText(),
                    champLogin.getText(), new String(champMotDePasse.getPassword()),
                    champPatente.getText().trim());
            JOptionPane.showMessageDialog(this, "Réparateur créé");
            champNom.setText("");
            champPrenom.setText("");
            champLogin.setText("");
            champMotDePasse.setText("");
            champPatente.setText("");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }
}