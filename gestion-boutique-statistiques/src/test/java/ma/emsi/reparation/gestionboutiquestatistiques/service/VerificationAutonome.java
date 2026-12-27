package ma.emsi.reparation.gestionboutiquestatistiques.service;

import ma.emsi.reparation.gestionboutiquestatistiques.dao.*;
import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Vérification sans dépendances Maven : exécuter avec java ...VerificationAutonome. */
public final class VerificationAutonome {
    private static int controles;
    public static void main(String[] args) throws Exception {
        LocalDate aujourdhui = LocalDate.now();
        Periode periode = new Periode(aujourdhui.minusDays(1), aujourdhui);
        StatistiquesService service = new StatistiquesService(new StatistiquesDaoMemoire());
        RapportBoutique r = service.genererRapport(1,"PROPRIETAIRE",periode);
        verifier(r.tickets()==7,"tickets");
        verifier(r.nombreAppareils()==10,"appareils");
        verifier(r.appareilsParStatut().get(StatutAppareil.LIVRE)==5,"livrés");
        montant("3200",r.recettes()); montant("900",r.depenses()); montant("2300",r.resultatNet());
        montant("2300",r.soldeActuel()); montant("1100",r.resteAPayer());
        montant("690",r.partProprietaire()); montant("1610",r.partReparateurs());
        CalculateurParts c = new CalculateurParts();
        PartFinanciere p = c.calculer(1,new BigDecimal("10.01"),new BigDecimal("33.33"));
        montant("3.34",p.partProprietaire()); montant("6.67",p.partReparateur());
        montant("0",c.calculer(1,new BigDecimal("-45"),new BigDecimal("30")).partProprietaire());
        montant("0",c.calculer(1,BigDecimal.TEN,BigDecimal.ZERO).partProprietaire());
        montant("10",c.calculer(1,BigDecimal.TEN,new BigDecimal("100")).partProprietaire());
        invalide(() -> c.calculer(1,BigDecimal.ONE,new BigDecimal("101")));
        invalide(() -> new Periode(aujourdhui,aujourdhui.minusDays(1)));
        try { service.genererRapport(1,"REPARATEUR",periode); throw new AssertionError("Accès réparateur accepté"); }
        catch(SecurityException attendu) { controles++; }
        try { service.genererRapport(2,"PROPRIETAIRE",periode); throw new AssertionError("Autre propriétaire accepté"); }
        catch(SecurityException attendu) { controles++; }
        RapportBoutique vide = service.genererRapport(1,"PROPRIETAIRE",new Periode(aujourdhui.minusDays(3),aujourdhui.minusDays(2)));
        verifier(vide.tickets()==0,"période vide");
        montant("0",vide.recettes()); montant("2300",vide.soldeActuel());
        Boutique b = new Boutique(1,"Test",1,new BigDecimal("30"));
        StatistiquesDao dao = (id,dates) -> new StatistiquesDao.Donnees(b,List.of(
            new StatistiquesReparateur(1,new BigDecimal("100"),BigDecimal.ZERO,BigDecimal.ZERO,0,BigDecimal.ZERO,BigDecimal.ZERO,Map.of()),
            new StatistiquesReparateur(2,BigDecimal.ZERO,new BigDecimal("50"),BigDecimal.ZERO,0,BigDecimal.ZERO,BigDecimal.ZERO,Map.of())));
        RapportBoutique pertes = new StatistiquesService(dao).genererRapport(1,"PROPRIETAIRE",periode);
        montant("50",pertes.resultatNet()); montant("30",pertes.partProprietaire()); montant("70",pertes.partReparateurs());
        javax.swing.SwingUtilities.invokeAndWait(() -> {
            new ma.emsi.reparation.gestionboutiquestatistiques.presentation.TableauDeBordPanel().afficher(r);
            new ma.emsi.reparation.gestionboutiquestatistiques.presentation.RapportFinancierPanel().afficher(r);
        });
        controles++;
        System.out.println("OK - " + controles + " contrôles réussis (calculs, agrégations, validation, droits et panneaux Swing).");
    }
    private static void verifier(boolean ok,String message) {
        if(!ok) throw new AssertionError(message);
        controles++;
    }
    private static void montant(String attendu,BigDecimal n) { verifier(new BigDecimal(attendu).compareTo(n)==0,attendu+" != "+n); }
    private static void invalide(Runnable action) {
        try { action.run(); throw new AssertionError("Validation absente"); }
        catch(IllegalArgumentException attendu) { controles++; }
    }
}
