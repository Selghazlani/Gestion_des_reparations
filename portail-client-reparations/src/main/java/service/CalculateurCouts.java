package service;

import dao.Appareil;
import dao.Ticket;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Objects;

/**
 * Moteur de calcul des coûts d'un ticket (RG06), sans accès à la base : facile à tester.
 * Tous les montants sont des BigDecimal ramenés à 2 décimales ; un montant null vaut 0.
 */
public final class CalculateurCouts {

    private static final int ECHELLE = 2;
    private static final RoundingMode ARRONDI = RoundingMode.HALF_UP;

    private CalculateurCouts() {
    }

    /** Résultat du calcul pour un ticket. */
    public record Montants(BigDecimal coutTotal, BigDecimal avance, BigDecimal resteAPayer) {
    }

    public static Montants calculer(Ticket ticket) {
        Objects.requireNonNull(ticket, "Le ticket est obligatoire.");
        BigDecimal total = coutTotal(ticket.getAppareils());
        BigDecimal avance = normaliser(ticket.getAvance());
        return new Montants(total, avance, resteAPayer(total, avance));
    }

    /** Coût total = somme des coûts des appareils (0 s'il n'y en a aucun). */
    public static BigDecimal coutTotal(Collection<Appareil> appareils) {
        if (appareils == null) {
            return normaliser(null);
        }
        BigDecimal somme = appareils.stream()
                .filter(Objects::nonNull)
                .map(Appareil::getCout)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return normaliser(somme);
    }

    /** Reste à payer = coût total - avance, jamais négatif (0 si l'avance dépasse le total). */
    public static BigDecimal resteAPayer(BigDecimal coutTotal, BigDecimal avance) {
        BigDecimal reste = normaliser(coutTotal).subtract(normaliser(avance));
        return reste.signum() < 0 ? normaliser(BigDecimal.ZERO) : reste;
    }

    public static BigDecimal normaliser(BigDecimal montant) {
        return (montant == null ? BigDecimal.ZERO : montant).setScale(ECHELLE, ARRONDI);
    }
}
