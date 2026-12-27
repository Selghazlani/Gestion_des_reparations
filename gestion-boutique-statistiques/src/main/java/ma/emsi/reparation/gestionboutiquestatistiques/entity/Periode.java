package ma.emsi.reparation.gestionboutiquestatistiques.entity;

import java.time.LocalDate;

public record Periode(LocalDate debut, LocalDate fin) {
    public Periode {
        if (debut == null || fin == null || fin.isBefore(debut) || fin.equals(LocalDate.MAX))
            throw new IllegalArgumentException("Période invalide : début <= fin");
    }
}

