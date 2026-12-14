package ma.emsi.reparation.tickets.repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import ma.emsi.reparation.tickets.domain.Ticket;

/** Stockage en mémoire : pour les tests et pour lancer l'interface sans MongoDB. */
public class InMemoryTicketRepository implements TicketRepository {

    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public synchronized Ticket enregistrer(Ticket ticket) {
        if (ticket.getId() == null) {
            ticket.setId(sequence.incrementAndGet());
        }
        tickets.put(ticket.getCodeSuivi(), ticket);
        return ticket;
    }

    @Override
    public synchronized Optional<Ticket> trouverParCodeSuivi(String codeSuivi) {
        return Optional.ofNullable(tickets.get(codeSuivi));
    }

    @Override
    public synchronized List<Ticket> trouverParReparateur(Long reparateurId) {
        return trouverTous().stream().filter(t -> t.getReparateurId().equals(reparateurId)).toList();
    }

    @Override
    public synchronized List<Ticket> trouverTous() {
        List<Ticket> l = new ArrayList<>(tickets.values());
        l.sort(Comparator.comparing(Ticket::getDateCreation).reversed());
        return l;
    }

    @Override
    public synchronized boolean existeCodeSuivi(String codeSuivi) {
        return tickets.containsKey(codeSuivi);
    }
}
