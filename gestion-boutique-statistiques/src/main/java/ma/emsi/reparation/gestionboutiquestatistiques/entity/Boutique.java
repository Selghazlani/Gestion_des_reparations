package ma.emsi.reparation.gestionboutiquestatistiques.entity;

import java.math.BigDecimal;

public record Boutique(long idBoutique, String nom, long idProprietaire, BigDecimal pourcentageProprietaire) {
    public Boutique {
        if (idBoutique <= 0 || idProprietaire <= 0 || nom == null || nom.isBlank())
            throw new IllegalArgumentException("Boutique ou propriétaire invalide");
        if (pourcentageProprietaire == null || pourcentageProprietaire.signum() < 0
                || pourcentageProprietaire.compareTo(new BigDecimal("100")) > 0
                || pourcentageProprietaire.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Le pourcentage doit être compris entre 0 et 100 (2 décimales maximum)");
    }
}

