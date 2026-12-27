package ma.emsi.reparation.gestionboutiquestatistiques.entity;

import java.math.BigDecimal;

/** Répartition indicative : aucun mouvement réel de caisse n'est effectué. */
public record PartFinanciere(long idReparateur, BigDecimal baseRepartition,
        BigDecimal partProprietaire, BigDecimal partReparateur) { }

