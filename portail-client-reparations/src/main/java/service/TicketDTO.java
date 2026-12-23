package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Modèle de consultation (lecture seule) d'un ticket, détaché de la base : c'est tout ce que voit le portail.
 * Le téléphone du client n'y figure volontairement pas (portail public).
 */
public record TicketDTO(String codeSuivi, String nomClient, LocalDateTime dateCreation,
                        List<AppareilDTO> appareils,
                        BigDecimal coutTotal, BigDecimal avance, BigDecimal resteAPayer) {

    public TicketDTO {
        appareils = appareils == null ? List.of() : List.copyOf(appareils); // liste non modifiable
    }

    public int nombreAppareils() {
        return appareils.size();
    }

    /** Nombre d'appareils par statut (libellé), trié par ordre alphabétique des libellés. */
    public Map<String, Long> nombreAppareilsParStatut() {
        return appareils.stream()
                .collect(Collectors.groupingBy(AppareilDTO::statut, TreeMap::new, Collectors.counting()));
    }
}
