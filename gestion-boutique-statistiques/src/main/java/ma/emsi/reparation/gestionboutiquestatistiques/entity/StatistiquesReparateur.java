package ma.emsi.reparation.gestionboutiquestatistiques.entity;

import java.math.BigDecimal;
import java.util.Map;

public record StatistiquesReparateur(long idReparateur, BigDecimal recettes, BigDecimal depenses,
        BigDecimal soldeActuel, long tickets, BigDecimal coutTotal, BigDecimal montantPaye,
        Map<StatutAppareil, Long> appareilsParStatut) {
    public StatistiquesReparateur {
        if (idReparateur <= 0 || tickets < 0) throw new IllegalArgumentException("Statistiques invalides");
        if (recettes == null || depenses == null || soldeActuel == null || coutTotal == null || montantPaye == null)
            throw new IllegalArgumentException("Montants manquants");
        if (recettes.signum() < 0 || depenses.signum() < 0 || coutTotal.signum() < 0
                || montantPaye.signum() < 0 || montantPaye.compareTo(coutTotal) > 0)
            throw new IllegalArgumentException("Montants invalides");
        appareilsParStatut = Map.copyOf(appareilsParStatut);
        if (appareilsParStatut.values().stream().anyMatch(n -> n < 0))
            throw new IllegalArgumentException("Nombre d'appareils invalide");
    }
    public long nombreAppareils() { return appareilsParStatut.values().stream().mapToLong(Long::longValue).sum(); }
    public BigDecimal resultatNet() { return recettes.subtract(depenses); }
    public BigDecimal resteAPayer() { return coutTotal.subtract(montantPaye); }
}

