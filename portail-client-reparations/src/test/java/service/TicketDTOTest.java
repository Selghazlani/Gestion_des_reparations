package service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketDTOTest {

    private static AppareilDTO appareil(String statut) {
        return new AppareilDTO("Téléphone", "Marque", "Modèle", "Panne", statut, BigDecimal.TEN);
    }

    @Test
    void compteLesAppareilsParStatut() {
        TicketDTO ticket = new TicketDTO("REP-A1B2C3", "Youssef Benali", LocalDateTime.now(),
                List.of(appareil("En cours"), appareil("Terminé"), appareil("En cours")),
                BigDecimal.valueOf(30), BigDecimal.ZERO, BigDecimal.valueOf(30));

        Map<String, Long> parStatut = ticket.nombreAppareilsParStatut();
        assertEquals(3, ticket.nombreAppareils());
        assertEquals(2L, parStatut.get("En cours"));
        assertEquals(1L, parStatut.get("Terminé"));
    }

    @Test
    void laListeDesAppareilsEstEnLectureSeule() {
        List<AppareilDTO> source = new ArrayList<>(List.of(appareil("En cours")));
        TicketDTO ticket = new TicketDTO("REP-A1B2C3", "Youssef Benali", LocalDateTime.now(), source,
                BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN);

        source.clear(); // modifier la source ne change pas le DTO
        assertEquals(1, ticket.nombreAppareils());
        assertThrows(UnsupportedOperationException.class, () -> ticket.appareils().add(appareil("Livré")));
    }
}
