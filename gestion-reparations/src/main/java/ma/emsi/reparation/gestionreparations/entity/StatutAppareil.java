package ma.emsi.reparation.gestionreparations.entity;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Statut d'un appareil et transitions autorisées (machine à états).
 *
 *   EN_COURS ──► BLOQUE ──► EN_COURS
 *      │           └──────► ANNULE
 *      ├──► TERMINE ──► LIVRE
 *      │       └──────► EN_COURS   (retouche si le test final échoue)
 *      └──► ANNULE
 *
 * LIVRE et ANNULE sont des états finaux.
 */
public enum StatutAppareil {

    EN_COURS("En cours"),
    BLOQUE("Bloqué"),
    TERMINE("Terminé"),
    LIVRE("Livré"),
    ANNULE("Annulé");

    private final String libelle;
    private Set<StatutAppareil> suivants;

    StatutAppareil(String libelle) {
        this.libelle = libelle;
    }

    static {
        EN_COURS.suivants = EnumSet.of(BLOQUE, TERMINE, ANNULE);
        BLOQUE.suivants   = EnumSet.of(EN_COURS, ANNULE);
        TERMINE.suivants  = EnumSet.of(LIVRE, EN_COURS);
        LIVRE.suivants    = EnumSet.noneOf(StatutAppareil.class);
        ANNULE.suivants   = EnumSet.noneOf(StatutAppareil.class);
    }

    public String getLibelle() {
        return libelle;
    }

    public Set<StatutAppareil> statutsSuivants() {
        return Collections.unmodifiableSet(suivants);
    }

    public boolean peutPasserA(StatutAppareil cible) {
        return cible != null && suivants.contains(cible);
    }

    public boolean estFinal() {
        return suivants.isEmpty();
    }

    @Override
    public String toString() {
        return libelle;
    }
}
