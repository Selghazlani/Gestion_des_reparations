package test;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.util.HibernateUtil;
import entity.Appareil;
import entity.Client;
import entity.StatutAppareil;
import entity.Ticket;
import service.TicketService;
import service.TicketService.SaisieAppareil;

/**
 * Vérification de bout en bout avec la vraie base MySQL (lancer « docker compose up -d » avant).
 * Clic droit → Run As → Java Application. Chaque étape affiche OK ou s'arrête sur l'erreur.
 */
public class TestTicketsMySQL {

    public static void main(String[] args) {
        try {
            TicketService service = new TicketService();

            // 1. Création : 1 client + 2 appareils
            Ticket t = service.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 1L,
                    List.of(new SaisieAppareil("PC portable", "HP", "ProBook 450", "5CD123", "Carte mère", "Ne démarre pas", new BigDecimal("600")),
                            new SaisieAppareil("Écran", "Dell", "P2422H", "CN0X1", "Écran / affichage", "Pas d'image", new BigDecimal("250"))),
                    new BigDecimal("300"));
            String code = t.getCodeSuivi();
            verifier(t.getIdTicket() != null, "1. Ticket créé, id MySQL = " + t.getIdTicket() + ", code = " + code);
            verifier(t.getCoutTotal().compareTo(new BigDecimal("850")) == 0, "1b. Coût total = 600 + 250 = 850 DH");

            // 2. Relecture depuis la base
            Ticket lu = service.rechercherParCode(code);
            verifier(lu.getAppareils().size() == 2, "2. Relu depuis MySQL avec 2 appareils");

            // 3. Workflow + historique
            String pc = lu.getAppareils().get(0).getIdAppareil();
            service.changerStatut(code, pc, StatutAppareil.BLOQUE, "Attente carte mère");
            Appareil a = service.rechercherParCode(code).trouverAppareil(pc).orElseThrow();
            verifier(a.getStatut() == StatutAppareil.BLOQUE && a.getHistorique().size() == 2,
                    "3. Statut BLOQUE + historique enregistrés");

            // 4. Ajout puis retrait d'un appareil (relation 1-N)
            Ticket avecImprimante = service.ajouterAppareil(code,
                    new SaisieAppareil("Imprimante", "Canon", "G3411", "KJ88", "Autre", "Bourrage", new BigDecimal("100")));
            String imprimante = avecImprimante.getAppareils().get(2).getIdAppareil();
            verifier(service.rechercherParCode(code).getAppareils().size() == 3
                    && service.rechercherParCode(code).getCoutTotal().compareTo(new BigDecimal("950")) == 0,
                    "4a. Appareil ajouté (3), total recalculé en base : 950 DH");
            service.retirerAppareil(code, imprimante);
            verifier(service.rechercherParCode(code).getAppareils().size() == 2
                    && service.rechercherParCode(code).getCoutTotal().compareTo(new BigDecimal("850")) == 0,
                    "4b. Appareil retiré (2), total revenu à 850 DH");

            // 5. Paiement : coutTotal et montantPaye relus depuis MySQL
            service.enregistrerPaiement(code, new BigDecimal("200"));
            Ticket apresPaiement = service.rechercherParCode(code);
            verifier(apresPaiement.getCoutTotal().compareTo(new BigDecimal("850")) == 0
                    && apresPaiement.getMontantPaye().compareTo(new BigDecimal("500")) == 0
                    && apresPaiement.calculerMontantRestant().compareTo(new BigDecimal("350")) == 0,
                    "5. Paiement enregistré en base : coût 850, payé 500, reste 350 DH");

            // 5b. Cohérence : si la caisse échoue, le paiement n'est pas compté en base
            TicketService caisseEnPanne = new TicketService(
                    (idReparateur, montant, description) -> { throw new IllegalStateException("caisse introuvable"); });
            boolean refuse = false;
            try {
                caisseEnPanne.enregistrerPaiement(code, new BigDecimal("100"));
            } catch (IllegalStateException attendu) {
                refuse = true;
            }
            verifier(refuse && service.rechercherParCode(code).getMontantPaye().compareTo(new BigDecimal("500")) == 0,
                    "5b. Caisse en échec → paiement refusé, toujours 500 DH payés en base");

            // 6. Tickets du réparateur
            verifier(!service.consulterMesTickets(1L, null).isEmpty(), "6. « Mes tickets » du réparateur 1 trouvés");

            System.out.println("\nTout fonctionne avec MySQL ✔  (ticket de test : " + code + ")");
        } catch (Throwable e) {
            System.out.println("\nÉCHEC : " + e);
            e.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Échec à l'étape : " + message);
        System.out.println("OK  " + message);
    }
}
