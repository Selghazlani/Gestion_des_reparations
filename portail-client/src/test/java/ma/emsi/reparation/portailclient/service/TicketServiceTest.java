package ma.emsi.reparation.portailclient.service;

import ma.emsi.reparation.portailclient.entity.Appareil;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketServiceTest {

    private final TicketService service = new TicketService();

    private static Appareil appareil(String cout) {
        Appareil appareil = new Appareil();
        appareil.setCout(new BigDecimal(cout));
        return appareil;
    }

    /** Compare deux montants sans tenir compte des décimales (600 = 600.00). */
    private static void assertMontant(String attendu, BigDecimal reel) {
        assertEquals(0, new BigDecimal(attendu).compareTo(reel), () -> "Attendu " + attendu + " mais obtenu " + reel);
    }

    // ---------- Calcul des coûts ----------

    @Test
    void unAppareil() {
        BigDecimal total = service.calculerCoutTotal(List.of(appareil("1000")));
        assertMontant("1000", total);
        assertMontant("600", service.calculerResteAPayer(total, new BigDecimal("400")));
    }

    @Test
    void plusieursAppareils() {
        BigDecimal total = service.calculerCoutTotal(List.of(appareil("250.50"), appareil("100"), appareil("49.50")));
        assertMontant("400", total);
        assertMontant("300", service.calculerResteAPayer(total, new BigDecimal("100")));
    }

    @Test
    void aucunAppareil() {
        BigDecimal total = service.calculerCoutTotal(List.of());
        assertMontant("0", total);
        assertMontant("0", service.calculerResteAPayer(total, BigDecimal.ZERO));
    }

    @Test
    void avanceEgaleAuTotal() {
        BigDecimal total = service.calculerCoutTotal(List.of(appareil("200"), appareil("300")));
        assertMontant("0", service.calculerResteAPayer(total, new BigDecimal("500")));
    }

    @Test
    void avanceSuperieureAuTotal() {
        BigDecimal total = service.calculerCoutTotal(List.of(appareil("200"), appareil("300")));
        assertMontant("0", service.calculerResteAPayer(total, new BigDecimal("700"))); // jamais négatif
    }

    // ---------- Validation du code ----------

    @Test
    void codeValide() throws CodeInvalideException {
        assertEquals("REP-A1B2C3", service.validerCode("REP-A1B2C3"));
    }

    @Test
    void codeEnMinusculesEtAvecEspaces() throws CodeInvalideException {
        assertEquals("REP-A1B2C3", service.validerCode("rep-a1b2c3"));
        assertEquals("REP-A1B2C3", service.validerCode("  rep-a1b2c3  "));
    }

    @Test
    void codeTropCourt() {
        assertThrows(CodeInvalideException.class, () -> service.validerCode("REP-A1B2"));
    }

    @Test
    void codeVide() {
        assertThrows(CodeInvalideException.class, () -> service.validerCode(""));
        assertThrows(CodeInvalideException.class, () -> service.validerCode("   "));
    }

    @Test
    void codeNull() {
        assertThrows(CodeInvalideException.class, () -> service.validerCode(null));
    }

    @Test
    void rechercheAvecCodeInvalideNeTouchePasLaBase() {
        // Réussit même sans MySQL : le format est vérifié avant toute requête.
        assertThrows(CodeInvalideException.class, () -> service.rechercherParCode("abc"));
    }
}
