package ma.emsi.reparation.portailclient.service;

/** Le code est bien formé, mais aucun ticket ne le porte. */
public class TicketIntrouvableException extends Exception {

    public TicketIntrouvableException(String code) {
        super("Aucun ticket ne correspond au code " + code + ". Vérifiez le code et réessayez.");
    }
}
