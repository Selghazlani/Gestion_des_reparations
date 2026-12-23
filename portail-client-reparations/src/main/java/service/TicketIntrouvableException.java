package service;

/** Le code a un format valide, mais aucun ticket ne lui correspond. */
public class TicketIntrouvableException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String codeSuivi;

    public TicketIntrouvableException(String codeSuivi) {
        super("Aucun ticket ne correspond au code de suivi " + codeSuivi
                + ". Vérifiez le code remis par la boutique et réessayez.");
        this.codeSuivi = codeSuivi;
    }

    public String getCodeSuivi() {
        return codeSuivi;
    }
}
