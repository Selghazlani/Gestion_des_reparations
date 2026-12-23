package service;

import java.math.BigDecimal;

/** Modèle de consultation (lecture seule) d'un appareil. Le statut est déjà un libellé français. */
public record AppareilDTO(String type, String marque, String modele, String probleme,
                          String statut, BigDecimal cout) {
}
