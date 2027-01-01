package service;

import java.math.BigDecimal;

/**
 * Lien entre les paiements des tickets et la caisse du réparateur (module gestion-caisse-prets).
 *
 * Même signature que CaisseService.ajouterRecette(Long, BigDecimal, String), donc à l'intégration :
 *     new TicketService(new CaisseService()::ajouterRecette)
 */
@FunctionalInterface
public interface EnregistreurRecette {

    void ajouterRecette(Long idReparateur, BigDecimal montant, String description);

    /** Aucune caisse branchée (tests, ou lancement du module seul). */
    EnregistreurRecette AUCUNE = (idReparateur, montant, description) -> { };
}
