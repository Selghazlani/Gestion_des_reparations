package ma.emsi.reparation.gestionboutiquestatistiques.service;

import ma.emsi.reparation.gestionboutiquestatistiques.dao.*;
import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class StatistiquesServiceTest {
    private final Periode periode = new Periode(LocalDate.now().minusDays(1), LocalDate.now());
    @Test void agregationBoutique() throws Exception {
        RapportBoutique r = new StatistiquesService(new StatistiquesDaoMemoire()).genererRapport(1,"PROPRIETAIRE",periode);
        assertEquals(7, r.tickets());
        assertEquals(10, r.nombreAppareils());
        assertEquals(5L, r.appareilsParStatut().get(StatutAppareil.LIVRE).longValue());
        egal("3200",r.recettes()); egal("900",r.depenses()); egal("2300",r.resultatNet());
        egal("1100",r.resteAPayer()); egal("690",r.partProprietaire()); egal("1610",r.partReparateurs());
    }
    @Test void calculArrondiRepartition() {
        PartFinanciere p = new CalculateurParts().calculer(1,new BigDecimal("10.01"),new BigDecimal("33.33"));
        egal("3.34",p.partProprietaire()); egal("6.67",p.partReparateur());
        assertEquals(0,p.baseRepartition().compareTo(p.partProprietaire().add(p.partReparateur())));
    }
    @Test void perteSansCommission() {
        PartFinanciere p = new CalculateurParts().calculer(1,new BigDecimal("-45"),new BigDecimal("30"));
        egal("0",p.partProprietaire()); egal("0",p.partReparateur());
    }
    @Test void pourcentagesLimites() {
        CalculateurParts c = new CalculateurParts();
        egal("0",c.calculer(1,new BigDecimal("100"),BigDecimal.ZERO).partProprietaire());
        egal("100",c.calculer(1,new BigDecimal("100"),BigDecimal.valueOf(100)).partProprietaire());
        assertThrows(IllegalArgumentException.class,() -> c.calculer(1,BigDecimal.ONE,BigDecimal.valueOf(101)));
    }
    @Test void accesRefuse() {
        StatistiquesService s = new StatistiquesService(new StatistiquesDaoMemoire());
        assertThrows(SecurityException.class,() -> s.genererRapport(1,"REPARATEUR",periode));
        assertThrows(SecurityException.class,() -> s.genererRapport(2,"PROPRIETAIRE",periode));
    }
    @Test void periodeVide() throws Exception {
        Periode p = new Periode(LocalDate.now().minusDays(4),LocalDate.now().minusDays(3));
        RapportBoutique r = new StatistiquesService(new StatistiquesDaoMemoire()).genererRapport(1,"PROPRIETAIRE",p);
        assertEquals(0,r.tickets()); assertEquals(0,r.nombreAppareils());
        egal("0",r.recettes()); egal("2300",r.soldeActuel());
    }
    @Test void periodeInversee() {
        assertThrows(IllegalArgumentException.class,() -> new Periode(LocalDate.now(),LocalDate.now().minusDays(1)));
    }
    @Test void pertesEtGainsDistincts() throws Exception {
        Boutique b = new Boutique(1,"Test",1,new BigDecimal("30"));
        StatistiquesDao dao = (id,p) -> new StatistiquesDao.Donnees(b,List.of(
            new StatistiquesReparateur(1,new BigDecimal("100"),BigDecimal.ZERO,BigDecimal.ZERO,0,BigDecimal.ZERO,BigDecimal.ZERO,Map.of()),
            new StatistiquesReparateur(2,BigDecimal.ZERO,new BigDecimal("50"),BigDecimal.ZERO,0,BigDecimal.ZERO,BigDecimal.ZERO,Map.of())));
        RapportBoutique r = new StatistiquesService(dao).genererRapport(1,"PROPRIETAIRE",periode);
        egal("50",r.resultatNet()); egal("30",r.partProprietaire()); egal("70",r.partReparateurs());
    }
    private static void egal(String attendu,BigDecimal n) { assertEquals(0,new BigDecimal(attendu).compareTo(n)); }
}

