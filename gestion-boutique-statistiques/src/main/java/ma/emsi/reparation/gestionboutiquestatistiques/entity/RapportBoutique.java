package ma.emsi.reparation.gestionboutiquestatistiques.entity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record RapportBoutique(Boutique boutique, Periode periode, BigDecimal recettes, BigDecimal depenses,
        BigDecimal soldeActuel, BigDecimal coutTotal, BigDecimal montantPaye, long tickets,
        Map<StatutAppareil, Long> appareilsParStatut, List<StatistiquesReparateur> reparateurs,
        List<PartFinanciere> parts) {
    public RapportBoutique {
        appareilsParStatut = Map.copyOf(appareilsParStatut);
        reparateurs = List.copyOf(reparateurs);
        parts = List.copyOf(parts);
    }
    public BigDecimal resultatNet() { return recettes.subtract(depenses); }
    public BigDecimal resteAPayer() { return coutTotal.subtract(montantPaye); }
    public long nombreAppareils() { return appareilsParStatut.values().stream().mapToLong(Long::longValue).sum(); }
    public BigDecimal partProprietaire() {
        return parts.stream().map(PartFinanciere::partProprietaire).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    public BigDecimal partReparateurs() {
        return parts.stream().map(PartFinanciere::partReparateur).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

