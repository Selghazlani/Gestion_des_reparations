package ma.emsi.reparation.tickets.repository;

import java.util.List;
import java.util.Optional;

import ma.emsi.reparation.tickets.domain.Ticket;

/** Contrat de persistance — implémenté par Hibernate/MySQL et par une version en mémoire. */
public interface TicketRepository {

    /** Insère ou remplace le ticket complet (appareils + historiques inclus). */
    Ticket enregistrer(Ticket ticket);

    Optional<Ticket> trouverParCodeSuivi(String codeSuivi);

    List<Ticket> trouverParReparateur(Long reparateurId);

    List<Ticket> trouverTous();

    boolean existeCodeSuivi(String codeSuivi);
}
