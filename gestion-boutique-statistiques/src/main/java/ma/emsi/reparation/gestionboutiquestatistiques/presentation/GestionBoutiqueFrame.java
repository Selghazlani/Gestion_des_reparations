package ma.emsi.reparation.gestionboutiquestatistiques.presentation;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import ma.emsi.reparation.gestionboutiquestatistiques.service.StatistiquesService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.ExecutionException;

public class GestionBoutiqueFrame extends JFrame {
    private final StatistiquesService service;
    private final long idProprietaire;
    private final String role;
    private final JTextField debut = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField fin = new JTextField(LocalDate.now().toString(), 10);
    private final JButton actualiser = new JButton("Actualiser");
    private final JLabel message = new JLabel(" ");
    private final JLabel nomBoutique = new JLabel("Gestion boutique");
    private final TableauDeBordPanel dashboard = new TableauDeBordPanel();
    private final RapportFinancierPanel rapport = new RapportFinancierPanel();

    public GestionBoutiqueFrame(StatistiquesService service, long idProprietaire, String role, String stockage) {
        super("Gestion boutique • Statistiques");
        if (idProprietaire <= 0 || !"PROPRIETAIRE".equals(role))
            throw new SecurityException("Accès réservé au propriétaire");
        this.service = service; this.idProprietaire = idProprietaire; this.role = role;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        JPanel racine = new JPanel(new BorderLayout(0, 12));
        racine.setBorder(new EmptyBorder(16, 18, 12, 18));
        setContentPane(racine);

        JPanel enTete = new JPanel(new BorderLayout(0, 8));
        nomBoutique.setFont(nomBoutique.getFont().deriveFont(Font.BOLD, 23f));
        enTete.add(nomBoutique, BorderLayout.NORTH);
        JPanel filtre = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filtre.add(new JLabel("Du (AAAA-MM-JJ)")); filtre.add(debut);
        filtre.add(new JLabel("Au")); filtre.add(fin); filtre.add(actualiser);
        enTete.add(filtre, BorderLayout.CENTER);
        racine.add(enTete, BorderLayout.NORTH);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Tableau de bord", dashboard);
        onglets.addTab("Rapport financier", rapport);
        racine.add(onglets, BorderLayout.CENTER);
        JPanel pied = new JPanel(new BorderLayout());
        pied.add(new JLabel(stockage), BorderLayout.WEST);
        pied.add(message, BorderLayout.EAST);
        racine.add(pied, BorderLayout.SOUTH);
        actualiser.addActionListener(e -> charger());
        pack(); setLocationRelativeTo(null);
        charger();
    }

    private void charger() {
        final Periode periode;
        try {
            periode = new Periode(LocalDate.parse(debut.getText().trim()), LocalDate.parse(fin.getText().trim()));
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Vérifiez les dates et leur ordre (AAAA-MM-JJ).",
                    "Période invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        actualiser.setEnabled(false);
        debut.setEnabled(false); fin.setEnabled(false);
        message.setText("Chargement…");
        new SwingWorker<RapportBoutique, Void>() {
            @Override protected RapportBoutique doInBackground() throws Exception {
                return service.genererRapport(idProprietaire, role, periode);
            }
            @Override protected void done() {
                try {
                    RapportBoutique r = get();
                    nomBoutique.setText(r.boutique().nom());
                    dashboard.afficher(r); rapport.afficher(r);
                    message.setText("Période affichée : " + periode.debut() + " — " + periode.fin());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    message.setText("Chargement interrompu • ancien rapport");
                } catch (ExecutionException ex) {
                    message.setText("Échec du chargement • ancien rapport");
                    JOptionPane.showMessageDialog(GestionBoutiqueFrame.this, ex.getCause().getMessage(),
                            "Données indisponibles", JOptionPane.ERROR_MESSAGE);
                } finally {
                    actualiser.setEnabled(true); debut.setEnabled(true); fin.setEnabled(true);
                }
            }
        }.execute();
    }

    static String dh(BigDecimal valeur) {
        return String.format(java.util.Locale.FRANCE, "%,.2f DH", valeur);
    }
}

