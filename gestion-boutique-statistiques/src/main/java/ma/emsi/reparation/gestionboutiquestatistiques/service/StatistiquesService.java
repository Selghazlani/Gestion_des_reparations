package ma.emsi.reparation.gestionboutiquestatistiques.service;

import ma.emsi.reparation.gestionboutiquestatistiques.dao.StatistiquesDao;
import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;
import java.util.function.Function;

public final class StatistiquesService {
    private final StatistiquesDao dao;
    private final CalculateurParts calculateur = new CalculateurParts();

    public StatistiquesService(StatistiquesDao dao) { this.dao = Objects.requireNonNull(dao); }

    /** Le module d'authentification doit transmettre l'identité issue de sa session, jamais d'un formulaire. */
    public RapportBoutique genererRapport(long utilisateurId, String role, Periode periode) throws SQLException {
        if (utilisateurId <= 0 || !"PROPRIETAIRE".equals(role))
            throw new SecurityException("Rapport réservé au propriétaire");
        Objects.requireNonNull(periode);
        StatistiquesDao.Donnees donnees = dao.charger(utilisateurId, periode);
        if (donnees.boutique().idProprietaire() != utilisateurId)
            throw new SecurityException("Boutique non autorisée");
        List<StatistiquesReparateur> lignes = donnees.reparateurs();
        Map<StatutAppareil, Long> statuts = new EnumMap<>(StatutAppareil.class);
        for (StatutAppareil s : StatutAppareil.values()) statuts.put(s, 0L);
        List<PartFinanciere> parts = new ArrayList<>();
        for (StatistiquesReparateur r : lignes) {
            r.appareilsParStatut().forEach((s, n) -> statuts.merge(s, n, Long::sum));
            parts.add(calculateur.calculer(r.idReparateur(), r.resultatNet(), donnees.boutique().pourcentageProprietaire()));
        }
        return new RapportBoutique(donnees.boutique(), periode,
                somme(lignes, StatistiquesReparateur::recettes), somme(lignes, StatistiquesReparateur::depenses),
                somme(lignes, StatistiquesReparateur::soldeActuel), somme(lignes, StatistiquesReparateur::coutTotal),
                somme(lignes, StatistiquesReparateur::montantPaye),
                lignes.stream().mapToLong(StatistiquesReparateur::tickets).sum(), statuts, lignes, parts);
    }

    private static BigDecimal somme(List<StatistiquesReparateur> lignes, Function<StatistiquesReparateur, BigDecimal> f) {
        return lignes.stream().map(f).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

