package test;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.util.HibernateUtil;
import entity.Client;
import entity.StatutAppareil;
import entity.Ticket;
import service.TicketService;
import service.TicketService.SaisieAppareil;

/**
 * Vérifie que chaque cas interdit est bien refusé (lancer « docker compose up -d » avant).
 * Clic droit → Run As → Java Application. Chaque ligne doit afficher « OK ».
 */
public class TestErreurs {

    private static final SaisieAppareil PC =
            new SaisieAppareil("PC portable", "HP", "ProBook", "SN-ERR-1", "Carte mère", "Ne démarre pas");
    private static final SaisieAppareil ECRAN =
            new SaisieAppareil("Écran", "Dell", "P2422H", "SN-ERR-2", "Écran / affichage", "Pas d'image");

    private static int ok = 0;
    private static int ko = 0;

    public static void main(String[] args) {

        try {
            TicketService service = new TicketService();
            Client client = new Client("Erreurs", "Test", "0611223344");

            // Ticket de travail pour les cas suivants
            Ticket t = service.creerTicket(client, 1L, List.of(PC), new BigDecimal("500"), new BigDecimal("100"));
            String code = t.getCodeSuivi();
            String pc = t.getAppareils().get(0).getIdAppareil();

            verifierRefus("1. Ticket sans appareil",
                    () -> service.creerTicket(new Client("A", "B", "0611223344"), 1L, List.of(), BigDecimal.ZERO, BigDecimal.ZERO));

            verifierRefus("2. Téléphone du client invalide",
                    () -> new Client("Benali", "Ahmed", "12ab"));

            verifierRefus("3. Avance supérieure au coût total",
                    () -> service.creerTicket(new Client("A", "B", "0611223344"), 1L, List.of(ECRAN),
                            new BigDecimal("100"), new BigDecimal("200")));

            verifierRefus("4. N° de série en double dans le même ticket",
                    () -> service.ajouterAppareil(code,
                            new SaisieAppareil("PC portable", "HP", "", "sn-err-1", "Autre", "Doublon")));

            // Ticket entièrement payé : seule la règle de transition peut bloquer
            Ticket paye = service.creerTicket(new Client("Paye", "Test", "0611223344"), 1L, List.of(ECRAN),
                    new BigDecimal("200"), new BigDecimal("200"));
            verifierRefus("5. Transition interdite (En cours → Livré)",
                    () -> service.changerStatut(paye.getCodeSuivi(), paye.getAppareils().get(0).getIdAppareil(),
                            StatutAppareil.LIVRE, ""));

            verifierRefus("6. Blocage sans raison",
                    () -> service.changerStatut(code, pc, StatutAppareil.BLOQUE, " "));

            verifierRefus("7. Retirer le dernier appareil du ticket",
                    () -> service.retirerAppareil(code, pc));

            verifierRefus("8. Paiement supérieur au reste à payer",
                    () -> service.enregistrerPaiement(code, new BigDecimal("10000")));

            service.changerStatut(code, pc, StatutAppareil.TERMINE, "");
            verifierRefus("9. Livraison alors qu'il reste à payer",
                    () -> service.changerStatut(code, pc, StatutAppareil.LIVRE, ""));

            verifierRefus("10. Code de suivi avec une faute de frappe",
                    () -> service.rechercherParCode(code.substring(0, code.length() - 1)
                            + (code.endsWith("0") ? "1" : "0")));

            verifierRefus("11. Code de suivi inexistant",
                    () -> service.rechercherParCode("REP-000101-00000J"));

            System.out.println("\n" + ok + " refus corrects, " + ko + " problème(s)."
                    + (ko == 0 ? "  ✔" : "  ✘"));

        } catch (Throwable e) {
            System.out.println("\nÉCHEC inattendu : " + e);
            e.printStackTrace();

        } finally {
            HibernateUtil.shutdown();
        }
    }

    /** Exécute une action qui DOIT être refusée par une exception métier. */
    private static void verifierRefus(String cas, Runnable action) {
        try {
            action.run();
            ko++;
            System.out.println("KO  " + cas + " : accepté alors qu'il devait être refusé !");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ok++;
            System.out.println("OK  " + cas + " → refusé : " + e.getMessage());
        }
    }
}
