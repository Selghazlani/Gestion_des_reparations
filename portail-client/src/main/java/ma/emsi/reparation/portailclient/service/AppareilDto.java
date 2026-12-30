package ma.emsi.reparation.portailclient.service;

import java.math.BigDecimal;

/** Appareil en lecture seule, tel que le voit le client (statut déjà en français). */
public record AppareilDto(String type, String marque, String modele, String probleme,
                          String statut, BigDecimal cout) {
}
