package ma.emsi.reparation.gestionreparations.dao;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import ma.emsi.reparation.gestionreparations.entity.Ticket;

/**
 * Version en mémoire de TicketDao, sans base de données :
 * utilisée par les tests JUnit et comme secours si MySQL n'est pas lancé.
 */
public class TicketDaoMemoire extends TicketDao {

    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    @Override
    public synchronized Ticket enregistrer(Ticket ticket) {
        if (ticket.getIdTicket() == null) {
            ticket.setIdTicket(sequence.incrementAndGet());
        }
        tickets.put(ticket.getCodeSuivi(), ticket);
        return ticket;
    }

    @Override
    public synchronized Optional<Ticket> trouverParCodeSuivi(String codeSuivi) {
        return Optional.ofNullable(tickets.get(codeSuivi));
    }

    @Override
    public synchronized List<Ticket> trouverParReparateur(Long idReparateur) {
        return trouverTous().stream().filter(t -> t.getReparateurId().equals(idReparateur)).toList();
    }

    @Override
    public synchronized List<Ticket> trouverTous() {
        List<Ticket> liste = new ArrayList<>(tickets.values());
        liste.sort(Comparator.comparing(Ticket::getDateCreation).reversed());
        return liste;
    }

    @Override
    public synchronized boolean existeCodeSuivi(String codeSuivi) {
        return tickets.containsKey(codeSuivi);
    }
}
