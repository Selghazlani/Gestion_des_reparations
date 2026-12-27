package ma.emsi.reparation.gestionboutiquestatistiques.service;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.PartFinanciere;
import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CalculateurParts {
    /** Base positive par réparateur ; les pertes restent visibles, sans commission négative. */
    public PartFinanciere calculer(long id, BigDecimal resultatNet, BigDecimal pourcentage) {
        if (id <= 0 || resultatNet == null || pourcentage == null || pourcentage.signum() < 0
                || pourcentage.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Paramètres de répartition invalides");
        BigDecimal base = resultatNet.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal proprietaire = base.multiply(pourcentage).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        return new PartFinanciere(id, base, proprietaire, base.subtract(proprietaire));
    }
}

