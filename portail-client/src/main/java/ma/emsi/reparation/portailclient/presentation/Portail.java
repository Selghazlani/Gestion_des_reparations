package ma.emsi.reparation.portailclient.presentation;

import java.util.stream.Collectors;

import javax.swing.JOptionPane;

import entity.Appareil;
import entity.Ticket;
import ma.emsi.reparation.portailclient.service.GestionPortail;
import ma.emsi.reparation.portailclient.service.IGestionPortail;
import ma.emsi.reparation.util.HibernateUtil;

public class Portail {
    public static void main(String[] args) {
        IGestionPortail gp = new GestionPortail();
        javax.swing.JFrame f = new javax.swing.JFrame();
        f.setAlwaysOnTop(true);
        String code;

        // La fenêtre revient jusqu'à ce que le client clique sur Annuler
        while ((code = JOptionPane.showInputDialog(f, "Code de suivi :")) != null) {
            try {
                Ticket t = gp.rechercher(code);

                String appareils = t.getAppareils().stream()
                        .map(Appareil::toString)
                        .collect(Collectors.joining("\n"));

                var parStatut = t.getAppareils().stream()
                        .collect(Collectors.groupingBy(Appareil::getStatut, Collectors.counting()));

                JOptionPane.showMessageDialog(null,
                        "Client : " + t.getClient().nomComplet()
                        + "\n\n" + appareils
                        + "\n\nPar statut : " + parStatut
                        + "\nCoût total : " + t.getCoutTotal() + " DH"
                        + "\nDéjà payé : " + t.getMontantPaye() + " DH"
                        + "\nReste à payer : " + t.getCoutTotal().subtract(t.getMontantPaye()) + " DH");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e.getMessage());
            }
        }
        HibernateUtil.shutdown();
        f.dispose();
    }
}
