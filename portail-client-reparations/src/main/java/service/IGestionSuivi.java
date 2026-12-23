package service;

/**
 * Service du portail client : consultation uniquement, sans authentification.
 * Volontairement aucune méthode d'écriture (RG09).
 */
public interface IGestionSuivi {

    /**
     * Recherche un ticket par son code de suivi.
     *
     * @param codeSaisi saisie brute du client (espaces et minuscules tolérés)
     * @return le ticket correspondant, avec ses appareils et ses montants
     * @throws CodeInvalideException       si le code est vide ou mal formé (aucune requête n'est alors faite)
     * @throws TicketIntrouvableException  si aucun ticket ne porte ce code
     */
    TicketDTO rechercherParCode(String codeSaisi) throws CodeInvalideException, TicketIntrouvableException;
}
