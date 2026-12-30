package ma.emsi.reparation.portailclient.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Ticket en lecture seule, tel que le voit le client (pas de téléphone : le portail est public). */
public record TicketDto(String codeSuivi, String nomClient, LocalDateTime dateCreation,
                        List<AppareilDto> appareils,
                        BigDecimal coutTotal, BigDecimal avance, BigDecimal resteAPayer) {
}
