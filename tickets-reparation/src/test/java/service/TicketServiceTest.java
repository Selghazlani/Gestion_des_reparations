package service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.TicketDaoMemoire;
import entity.Appareil;
import entity.Client;
import entity.StatutAppareil;
import entity.Ticket;
import service.GenerateurCodeSuivi;
import service.TicketService;
import service.TicketService.SaisieAppareil;

class TicketServiceTest {

    private static final Long REP = 1L;
    private static final SaisieAppareil PC = new SaisieAppareil("PC portable", "HP", "ProBook", "SN-1", "Carte mère", "Ne démarre pas", new BigDecimal("500"));
    private static final SaisieAppareil ECRAN = new SaisieAppareil("Écran", "Dell", "P2422H", "SN-2", "Écran / affichage", "Pas d'image", new BigDecimal("350"));

    private TicketService service;

    @BeforeEach
    void setUp() {
        service = new TicketService(new TicketDaoMemoire(), new GenerateurCodeSuivi());
    }

    /** PC = 500 DH, ECRAN = 350 DH : le coût total est la somme des prix. */
    private Ticket creer(List<SaisieAppareil> appareils, String avance) {
        return service.creerTicket(new Client("Benali", "Ahmed", "0612345678"), REP, appareils,
                new BigDecimal(avance));
    }

    // ---------- Code de suivi ----------

    @Test
    void codeDeSuiviAuBonFormatEtValide() {
        Clock fixe = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneId.of("UTC"));
        String code = new GenerateurCodeSuivi(new Random(42), fixe).generer();
        assertTrue(code.matches("REP-261213-[0-9A-HJKMNP-TV-Z]{6}"), code);
        assertTrue(GenerateurCodeSuivi.estValide(code));
    }

    @Test
    void touteFauteDeFrappeSurUnCaractereEstDetectee() {
        GenerateurCodeSuivi g = new GenerateurCodeSuivi();
        for (int n = 0; n < 200; n++) {
            String code = g.generer();
            for (int i = 11; i < code.length(); i++) {
                for (char ch : GenerateurCodeSuivi.ALPHABET.toCharArray()) {
                    if (ch == code.charAt(i)) continue;
                    String faute = code.substring(0, i) + ch + code.substring(i + 1);
                    assertFalse(GenerateurCodeSuivi.estValide(faute), faute);
                }
            }
        }
    }

    @Test
    void nouveauTirageEnCasDeCollision() {
        Set<String> pris = new HashSet<>();
        pris.add(new GenerateurCodeSuivi(new Random(1), Clock.systemDefaultZone()).generer());
        String code = new GenerateurCodeSuivi(new Random(1), Clock.systemDefaultZone()).genererUnique(pris::contains);
        assertFalse(pris.contains(code));
    }

    @Test
    void saisieEnMinusculesEtConfusionsCorrigees() {
        Ticket t = creer(List.of(PC), "0");
        String tape = t.getCodeSuivi().toLowerCase().replace('0', 'o');
        assertEquals(t.getCodeSuivi(), service.rechercherParCode(tape).getCodeSuivi());
    }

    // ---------- Relation 1-N ----------

    @Test
    void unTicketPeutContenirPlusieursAppareils() {
        Ticket t = creer(List.of(PC, ECRAN), "300");
        assertEquals(2, t.getAppareils().size());
        assertEquals(0, t.getCoutTotal().compareTo(new BigDecimal("850")), "total = 500 + 350");
        service.ajouterAppareil(t.getCodeSuivi(), new SaisieAppareil("Imprimante", "Canon", "", "SN-3", "Autre", "Bourrage", new BigDecimal("100")));
        Ticket relu = service.rechercherParCode(t.getCodeSuivi());
        assertEquals(3, relu.getAppareils().size());
        assertEquals(0, relu.getCoutTotal().compareTo(new BigDecimal("950")), "total = 500 + 350 + 100");
    }

    @Test
    void ticketSansAppareilRefuse() {
        assertThrows(IllegalArgumentException.class, () -> creer(List.of(), "0"));
    }

    @Test
    void numeroDeSerieEnDoubleRefuse() {
        assertThrows(IllegalArgumentException.class, () -> creer(List.of(PC,
                new SaisieAppareil("PC portable", "HP", "", "sn-1", "Autre", "x", BigDecimal.ZERO)), "0"));
    }

    @Test
    void retraitInterditPourDernierAppareilOuAppareilTermine() {
        Ticket t = creer(List.of(PC, ECRAN), "0");
        String pc = t.getAppareils().get(0).getIdAppareil();
        service.changerStatut(t.getCodeSuivi(), pc, StatutAppareil.TERMINE, "");
        assertThrows(IllegalStateException.class, () -> service.retirerAppareil(t.getCodeSuivi(), pc));
        Ticket seul = creer(List.of(ECRAN), "0");
        assertThrows(IllegalStateException.class,
                () -> service.retirerAppareil(seul.getCodeSuivi(), seul.getAppareils().get(0).getIdAppareil()));
    }

    @Test
    void modifierLesInformationsDUnAppareil() {
        Ticket t = creer(List.of(PC), "0");
        String id = t.getAppareils().get(0).getIdAppareil();
        service.modifierAppareil(t.getCodeSuivi(), id,
                new SaisieAppareil("PC portable", "HP", "EliteBook", "SN-1", "Batterie / alimentation", "Ne charge pas", new BigDecimal("500")));
        Appareil a = service.rechercherParCode(t.getCodeSuivi()).getAppareils().get(0);
        assertEquals("EliteBook", a.getModele());
        assertEquals("Batterie / alimentation", a.getTypeProbleme());
    }

    // ---------- Workflow ----------

    @Test
    void parcoursCompletDuWorkflow() {
        Ticket t = creer(List.of(PC), "500");
        String code = t.getCodeSuivi();
        String id = t.getAppareils().get(0).getIdAppareil();
        service.changerStatut(code, id, StatutAppareil.BLOQUE, "Attente carte mère");
        service.changerStatut(code, id, StatutAppareil.EN_COURS, "Pièce reçue");
        service.changerStatut(code, id, StatutAppareil.TERMINE, "");
        Appareil a = service.changerStatut(code, id, StatutAppareil.LIVRE, "Remis au client").getAppareils().get(0);
        assertEquals(StatutAppareil.LIVRE, a.getStatut());
        assertEquals(5, a.getHistorique().size());
        assertThrows(IllegalStateException.class, () -> service.modifierAppareil(code, id, PC));
    }

    @Test
    void transitionsInterditesRefusees() {
        Ticket t = creer(List.of(PC), "0");
        String code = t.getCodeSuivi();
        String id = t.getAppareils().get(0).getIdAppareil();
        assertThrows(IllegalStateException.class, () -> service.changerStatut(code, id, StatutAppareil.LIVRE, ""));
        service.changerStatut(code, id, StatutAppareil.ANNULE, "Client renonce");
        assertThrows(IllegalStateException.class, () -> service.changerStatut(code, id, StatutAppareil.EN_COURS, ""));
    }

    @Test
    void blocageSansRaisonRefuse() {
        Ticket t = creer(List.of(PC), "0");
        assertThrows(IllegalArgumentException.class, () -> service.changerStatut(
                t.getCodeSuivi(), t.getAppareils().get(0).getIdAppareil(), StatutAppareil.BLOQUE, " "));
    }

    @Test
    void statutGlobalDeduitDesAppareils() {
        Ticket t = creer(List.of(PC, ECRAN), "350");   // l'écran (350 DH) est payé d'avance
        String code = t.getCodeSuivi();
        String pc = t.getAppareils().get(0).getIdAppareil();
        String ecran = t.getAppareils().get(1).getIdAppareil();
        assertEquals(StatutAppareil.EN_COURS, t.calculerStatutGlobal());
        service.changerStatut(code, pc, StatutAppareil.BLOQUE, "Pièce");
        assertEquals(StatutAppareil.BLOQUE, service.rechercherParCode(code).calculerStatutGlobal());
        service.changerStatut(code, pc, StatutAppareil.ANNULE, "Trop cher");
        service.changerStatut(code, ecran, StatutAppareil.TERMINE, "");
        assertEquals(StatutAppareil.TERMINE, service.rechercherParCode(code).calculerStatutGlobal());
        service.changerStatut(code, ecran, StatutAppareil.LIVRE, "");
        assertEquals(StatutAppareil.LIVRE, service.rechercherParCode(code).calculerStatutGlobal());
    }

    @Test
    void annulerTicketNAnnuleQueCeQuiEstAnnulable() {
        Ticket t = creer(List.of(PC, ECRAN), "0");
        service.changerStatut(t.getCodeSuivi(), t.getAppareils().get(0).getIdAppareil(), StatutAppareil.TERMINE, "");
        Ticket a = service.annulerTicket(t.getCodeSuivi(), "Client injoignable");
        assertEquals(StatutAppareil.TERMINE, a.getAppareils().get(0).getStatut());
        assertEquals(StatutAppareil.ANNULE, a.getAppareils().get(1).getStatut());
    }

    // ---------- Montants ----------

    @Test
    void montantRestantEtPaiements() {
        Ticket t = creer(List.of(PC, ECRAN), "300");
        assertEquals(new BigDecimal("550"), t.calculerMontantRestant());
        service.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("200"));
        assertEquals(new BigDecimal("350"), service.rechercherParCode(t.getCodeSuivi()).calculerMontantRestant());
        assertThrows(IllegalArgumentException.class,
                () -> service.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("1000")));
    }

    @Test
    void avanceSuperieureAuCoutRefusee() {
        assertThrows(IllegalArgumentException.class, () -> creer(List.of(PC), "600"));
    }

    @Test
    void livraisonImpossibleTantQueReste() {
        Ticket t = creer(List.of(PC), "100");
        String code = t.getCodeSuivi();
        String id = t.getAppareils().get(0).getIdAppareil();
        service.changerStatut(code, id, StatutAppareil.TERMINE, "");
        assertThrows(IllegalStateException.class, () -> service.changerStatut(code, id, StatutAppareil.LIVRE, ""));
        service.enregistrerPaiement(code, new BigDecimal("400"));
        assertEquals(StatutAppareil.LIVRE, service.changerStatut(code, id, StatutAppareil.LIVRE, "").getAppareils().get(0).getStatut());
    }

    // ---------- Mes tickets ----------

    @Test
    void consulterMesTicketsFiltreParReparateurEtStatut() {
        Ticket a = creer(List.of(PC), "0");
        service.creerTicket(new Client("Idrissi", "Sara", "0698765432"), 2L, List.of(ECRAN), BigDecimal.ZERO);
        service.changerStatut(a.getCodeSuivi(), a.getAppareils().get(0).getIdAppareil(), StatutAppareil.BLOQUE, "x");
        assertEquals(1, service.consulterMesTickets(REP, null).size());
        assertEquals(1, service.consulterMesTickets(REP, StatutAppareil.BLOQUE).size());
        assertEquals(0, service.consulterMesTickets(REP, StatutAppareil.TERMINE).size());
        assertEquals(2, service.listerTous().size());
    }

    // ---------- Lien avec la caisse du réparateur ----------

    /** Recettes reçues par la « caisse » : id réparateur | montant | description. */
    private final List<String> recettes = new java.util.ArrayList<>();

    private TicketService serviceAvecCaisse() {
        return new TicketService(new TicketDaoMemoire(), new GenerateurCodeSuivi(),
                (idReparateur, montant, description) -> recettes.add(idReparateur + "|" + montant + "|" + description));
    }

    @Test
    void avanceEtPaiementsVontDansLaCaisseDuReparateurDuTicket() {
        TicketService s = serviceAvecCaisse();
        Ticket t = s.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 7L, List.of(PC),
                new BigDecimal("100"));
        s.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("150"));
        assertEquals(2, recettes.size());
        assertEquals("7|100|Avance ticket " + t.getCodeSuivi(), recettes.get(0));
        assertEquals("7|150|Paiement ticket " + t.getCodeSuivi(), recettes.get(1));
    }

    @Test
    void sansAvancePasDeRecetteEtPaiementRefuseNeTouchePasLaCaisse() {
        TicketService s = serviceAvecCaisse();
        Ticket t = s.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 7L, List.of(PC),
                BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class,
                () -> s.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("1000")));
        assertTrue(recettes.isEmpty(), recettes.toString());
    }

    // ---------- Cohérence paiement / recette ----------

    private TicketService serviceCaisseEnPanne() {
        return new TicketService(new TicketDaoMemoire(), new GenerateurCodeSuivi(),
                (idReparateur, montant, description) -> { throw new IllegalStateException("caisse introuvable"); });
    }

    @Test
    void paiementAnnuleSiLaCaisseEchoue() {
        TicketService s = serviceCaisseEnPanne();
        Ticket t = s.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 7L, List.of(PC),
                BigDecimal.ZERO);
        assertThrows(IllegalStateException.class, () -> s.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("200")));
        Ticket relu = s.rechercherParCode(t.getCodeSuivi());
        assertEquals(0, relu.getMontantPaye().compareTo(BigDecimal.ZERO), "montantPaye doit rester à 0");
        assertEquals(0, relu.getCoutTotal().compareTo(new BigDecimal("500")), "coutTotal inchangé");
    }

    @Test
    void avanceNonCompteeSiLaCaisseEchoue() {
        TicketService s = serviceCaisseEnPanne();
        assertThrows(IllegalStateException.class, () -> s.creerTicket(new Client("Benali", "Ahmed", "0612345678"),
                7L, List.of(PC), new BigDecimal("100")));
        Ticket cree = s.listerTous().get(0);
        assertEquals(0, cree.getMontantPaye().compareTo(BigDecimal.ZERO), "avance non comptée");
        assertEquals(0, cree.calculerMontantRestant().compareTo(new BigDecimal("500")));
    }

    @Test
    void coutTotalEtMontantPayeMisAJourParLesPaiements() {
        TicketService s = serviceAvecCaisse();
        Ticket t = s.creerTicket(new Client("Benali", "Ahmed", "0612345678"), 7L, List.of(PC),
                new BigDecimal("100"));
        s.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("150"));
        s.enregistrerPaiement(t.getCodeSuivi(), new BigDecimal("250"));
        Ticket relu = s.rechercherParCode(t.getCodeSuivi());
        assertEquals(0, relu.getCoutTotal().compareTo(new BigDecimal("500")));
        assertEquals(0, relu.getMontantPaye().compareTo(new BigDecimal("500")));
        assertEquals(0, relu.calculerMontantRestant().signum());
        assertEquals(3, recettes.size(), "avance + 2 paiements = 3 recettes");
    }

    // ---------- Prix par appareil ----------

    @Test
    void leTotalEstLaSommeDesPrixDesAppareils() {
        Ticket t = creer(List.of(PC, ECRAN), "0");
        assertEquals(0, t.getCoutTotal().compareTo(new BigDecimal("850")));
        String ecran = t.getAppareils().get(1).getIdAppareil();
        service.retirerAppareil(t.getCodeSuivi(), ecran);
        assertEquals(0, service.rechercherParCode(t.getCodeSuivi()).getCoutTotal().compareTo(new BigDecimal("500")));
    }

    @Test
    void modifierLePrixDUnAppareilMetAJourLeTotal() {
        Ticket t = creer(List.of(PC, ECRAN), "0");
        String pc = t.getAppareils().get(0).getIdAppareil();
        service.modifierAppareil(t.getCodeSuivi(), pc,
                new SaisieAppareil("PC portable", "HP", "ProBook", "SN-1", "Carte mère", "Ne démarre pas", new BigDecimal("450")));
        assertEquals(0, service.rechercherParCode(t.getCodeSuivi()).getCoutTotal().compareTo(new BigDecimal("800")));
    }

    @Test
    void unAppareilAnnuleSortDuTotal() {
        Ticket t = creer(List.of(PC, ECRAN), "0");
        String ecran = t.getAppareils().get(1).getIdAppareil();
        service.changerStatut(t.getCodeSuivi(), ecran, StatutAppareil.ANNULE, "Client renonce");
        assertEquals(0, service.rechercherParCode(t.getCodeSuivi()).getCoutTotal().compareTo(new BigDecimal("500")));
    }

    @Test
    void annulationRefuseeSiLeClientADejaPayePlusQueLeNouveauTotal() {
        Ticket t = creer(List.of(PC, ECRAN), "700");
        String pc = t.getAppareils().get(0).getIdAppareil();
        assertThrows(IllegalStateException.class,
                () -> service.changerStatut(t.getCodeSuivi(), pc, StatutAppareil.ANNULE, "Client renonce"));
        Ticket relu = service.rechercherParCode(t.getCodeSuivi());
        assertEquals(StatutAppareil.EN_COURS, relu.getAppareils().get(0).getStatut());
        assertEquals(0, relu.getCoutTotal().compareTo(new BigDecimal("850")));
    }

    @Test
    void prixNegatifRefuse() {
        assertThrows(IllegalArgumentException.class, () -> creer(List.of(
                new SaisieAppareil("PC portable", "HP", "", "SN-9", "Autre", "x", new BigDecimal("-10"))), "0"));
    }
}
