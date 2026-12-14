package ma.emsi.reparation.tickets;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.tickets.domain.Appareil;
import ma.emsi.reparation.tickets.domain.Client;
import ma.emsi.reparation.tickets.domain.StatutAppareil;
import ma.emsi.reparation.tickets.domain.Ticket;
import ma.emsi.reparation.tickets.repository.HibernateTicketRepository;
import ma.emsi.reparation.tickets.service.GenerateurCodeSuivi;
import ma.emsi.reparation.tickets.service.TicketService;
import ma.emsi.reparation.tickets.service.TicketService.SaisieAppareil;

/**
 * Vérification de bout en bout avec la vraie base MySQL (lancer « docker compose up -d » avant).
 * Clic droit → Run As → Java Application. Chaque étape affiche OK ou s'arrête sur l'erreur.
 */
public class TestTicketsMySQL {

    public static void main(String[] args) {
        try {
            TicketService service = new TicketService(
                    new HibernateTicketRepository(TicketsHibernateUtil.getSessionFactory()), new GenerateurCodeSuivi());

            // 1. Création : 1 client + 2 appareils
            Ticket t = service.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 1L,
                    List.of(new SaisieAppareil("PC portable", "HP", "ProBook 450", "5CD123", "Carte mère", "Ne démarre pas"),
                            new SaisieAppareil("Écran", "Dell", "P2422H", "CN0X1", "Écran / affichage", "Pas d'image")),
                    new BigDecimal("850"), new BigDecimal("300"));
            String code = t.getCodeSuivi();
            verifier(t.getId() != null, "1. Ticket créé, id MySQL = " + t.getId() + ", code = " + code);

            // 2. Relecture depuis la base
            Ticket lu = service.rechercherParCode(code);
            verifier(lu.getAppareils().size() == 2, "2. Relu depuis MySQL avec 2 appareils");

            // 3. Workflow + historique
            String pc = lu.getAppareils().get(0).getId();
            service.changerStatut(code, pc, StatutAppareil.BLOQUE, "Attente carte mère");
            Appareil a = service.rechercherParCode(code).trouverAppareil(pc).orElseThrow();
            verifier(a.getStatut() == StatutAppareil.BLOQUE && a.getHistorique().size() == 2,
                    "3. Statut BLOQUE + historique enregistrés");

            // 4. Ajout puis retrait d'un appareil (relation 1-N)
            Ticket avecImprimante = service.ajouterAppareil(code,
                    new SaisieAppareil("Imprimante", "Canon", "G3411", "KJ88", "Autre", "Bourrage"));
            String imprimante = avecImprimante.getAppareils().get(2).getId();
            verifier(service.rechercherParCode(code).getAppareils().size() == 3, "4a. Appareil ajouté (3)");
            service.retirerAppareil(code, imprimante);
            verifier(service.rechercherParCode(code).getAppareils().size() == 2, "4b. Appareil retiré (2)");

            // 5. Paiement
            service.enregistrerPaiement(code, new BigDecimal("200"));
            verifier(service.rechercherParCode(code).calculerMontantRestant().compareTo(new BigDecimal("350")) == 0,
                    "5. Paiement enregistré, reste 350 DH");

            // 6. Tickets du réparateur
            verifier(!service.consulterMesTickets(1L, null).isEmpty(), "6. « Mes tickets » du réparateur 1 trouvés");

            System.out.println("\nTout fonctionne avec MySQL ✔  (ticket de test : " + code + ")");
        } catch (Throwable e) {
            System.out.println("\nÉCHEC : " + e);
            e.printStackTrace();
        } finally {
            TicketsHibernateUtil.shutdown();
        }
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Échec à l'étape : " + message);
        System.out.println("OK  " + message);
    }
}
