package ma.emsi.reparation.gestionauthentification.service;

import java.util.regex.Pattern;

public final class ValidationUtil {

    // 8 chiffres (hypothèse à confirmer avec le chef de projet)
    private static final Pattern PATENTE = Pattern.compile("^\\d{8}$");

    // Au moins 8 caractères, avec au moins une lettre et un chiffre
    private static final Pattern MOT_DE_PASSE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

    private ValidationUtil() {
    }

    public static boolean patenteValide(String patente) {
        return patente != null && PATENTE.matcher(patente).matches();
    }

    public static boolean motDePasseValide(String motDePasse) {
        return motDePasse != null && MOT_DE_PASSE.matcher(motDePasse).matches();
    }
}