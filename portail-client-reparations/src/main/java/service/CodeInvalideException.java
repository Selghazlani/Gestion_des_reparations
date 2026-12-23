package service;

/** Le code saisi n'a pas le format attendu (REP- suivi de 6 caractères). Détectée avant toute requête. */
public class CodeInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public CodeInvalideException(String message) {
        super(message);
    }
}
