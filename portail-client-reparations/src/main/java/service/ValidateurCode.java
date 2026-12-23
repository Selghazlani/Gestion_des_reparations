package service;

import java.util.Locale;
import java.util.regex.Pattern;

/** Normalisation et validation du code de suivi : ^REP-[A-Z0-9]{6}$ après nettoyage de la saisie. */
public final class ValidateurCode {

    public static final Pattern FORMAT = Pattern.compile("^REP-[A-Z0-9]{6}$");

    private ValidateurCode() {
    }

    /**
     * Retire les espaces autour, passe en majuscules, puis vérifie le format.
     *
     * @return le code normalisé, prêt à être utilisé dans une requête
     * @throws CodeInvalideException si la saisie est nulle, vide ou mal formée
     */
    public static String normaliserEtValider(String saisie) throws CodeInvalideException {
        if (saisie == null || saisie.isBlank()) {
            throw new CodeInvalideException("Le code de suivi est vide. Saisissez un code du type REP-A1B2C3.");
        }
        String code = saisie.strip().toUpperCase(Locale.ROOT);
        if (!FORMAT.matcher(code).matches()) {
            throw new CodeInvalideException("Code de suivi invalide. Il doit commencer par REP- "
                    + "suivi de 6 caractères (lettres majuscules ou chiffres), par exemple REP-A1B2C3.");
        }
        return code;
    }
}
