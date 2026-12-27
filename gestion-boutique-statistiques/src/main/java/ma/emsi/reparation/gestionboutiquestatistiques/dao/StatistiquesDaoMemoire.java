package ma.emsi.reparation.gestionboutiquestatistiques.dao;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Données fictives explicites pour la démonstration sans MySQL. */
public final class StatistiquesDaoMemoire implements StatistiquesDao {
    @Override public Donnees charger(long proprietaireId, Periode periode) {
        if (proprietaireId != 1) throw new SecurityException("Propriétaire de démonstration inconnu");
        Boutique boutique = new Boutique(1, "Boutique de démonstration", 1, new BigDecimal("30"));
        LocalDate aujourd = LocalDate.now();
        boolean inclus = !aujourd.isBefore(periode.debut()) && !aujourd.isAfter(periode.fin());
        if (!inclus) return new Donnees(boutique, List.of(
                ligne(1, "0", "0", "900", 0, "0", "0", Map.of()),
                ligne(2, "0", "0", "1400", 0, "0", "0", Map.of())));
        return new Donnees(boutique, List.of(
                ligne(1, "1200", "300", "900", 3, "1600", "1200",
                        Map.of(StatutAppareil.EN_COURS, 2L, StatutAppareil.LIVRE, 3L)),
                ligne(2, "2000", "600", "1400", 4, "2700", "2000",
                        Map.of(StatutAppareil.BLOQUE, 1L, StatutAppareil.TERMINE, 2L, StatutAppareil.LIVRE, 2L))));
    }
    private static StatistiquesReparateur ligne(long id, String r, String d, String s, long t, String c, String p,
            Map<StatutAppareil, Long> a) {
        return new StatistiquesReparateur(id, new BigDecimal(r), new BigDecimal(d), new BigDecimal(s), t,
                new BigDecimal(c), new BigDecimal(p), a);
    }
}

