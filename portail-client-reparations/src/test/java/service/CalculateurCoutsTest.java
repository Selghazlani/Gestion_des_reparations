package service;

import dao.Appareil;
import dao.Ticket;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CalculateurCoutsTest {

    /** Construit un ticket en mémoire (sans base) avec une avance et des appareils aux coûts donnés. */
    private static Ticket ticket(String avance, String... couts) {
        Ticket ticket = new Ticket();
        ticket.setAvance(avance == null ? null : new BigDecimal(avance));
        for (String cout : couts) {
            Appareil appareil = new Appareil();
            appareil.setCout(cout == null ? null : new BigDecimal(cout));
            appareil.setTicket(ticket);
            ticket.getAppareils().add(appareil);
        }
        return ticket;
    }

    /** Compare les valeurs sans dépendre de l'échelle (600 = 600.00). */
    private static void assertMontant(String attendu, BigDecimal reel) {
        assertEquals(0, new BigDecimal(attendu).compareTo(reel),
                () -> "Montant attendu " + attendu + " mais obtenu " + reel);
    }

    @Test
    void unSeulAppareil() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket("400", "1000"));
        assertMontant("1000", m.coutTotal());
        assertMontant("400", m.avance());
        assertMontant("600", m.resteAPayer());
    }

    @Test
    void plusieursAppareils() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket("100", "250.50", "100", "49.50"));
        assertMontant("400", m.coutTotal());
        assertMontant("100", m.avance());
        assertMontant("300", m.resteAPayer());
    }

    @Test
    void aucunAppareil() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket("0"));
        assertMontant("0", m.coutTotal());
        assertMontant("0", m.resteAPayer());
    }

    @Test
    void avanceEgaleAuTotal() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket("500", "200", "300"));
        assertMontant("500", m.coutTotal());
        assertMontant("0", m.resteAPayer());
    }

    @Test
    void avanceSuperieureAuTotalDonneUnResteNul() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket("700", "200", "300"));
        assertMontant("500", m.coutTotal());
        assertMontant("700", m.avance());
        assertEquals(0, m.resteAPayer().signum(), "Le reste à payer ne doit jamais être négatif");
    }

    @Test
    void montantsNulsTraitesCommeZero() {
        CalculateurCouts.Montants m = CalculateurCouts.calculer(ticket(null, "100", null));
        assertMontant("100", m.coutTotal());
        assertMontant("0", m.avance());
        assertMontant("100", m.resteAPayer());
    }
}
