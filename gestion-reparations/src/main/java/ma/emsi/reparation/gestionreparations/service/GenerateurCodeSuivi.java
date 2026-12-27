package ma.emsi.reparation.gestionreparations.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.function.Predicate;

/**
 * Algorithme de génération du code de suivi.
 *
 * Format : REP-AAMMJJ-XXXXXC   (ex : REP-261109-7KQ2MD)
 *   - AAMMJJ : date de création (tri / lecture facile au comptoir)
 *   - XXXXX  : 5 caractères aléatoires (SecureRandom) dans l'alphabet Crockford Base32
 *              → 32^5 = 33 554 432 combinaisons par jour
 *   - C      : caractère de contrôle (somme pondérée mod 32) qui détecte toute faute de frappe
 *              sur un caractère et presque toutes les inversions de deux voisins.
 *
 * L'alphabet exclut I, L, O, U pour éviter les confusions (I/1, O/0...).
 * L'unicité est garantie en vérifiant le code auprès du repository et en re-tirant en cas de collision.
 */
public class GenerateurCodeSuivi {

    static final String ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"; // 32 caractères
    private static final String PREFIX = "REP";
    private static final int RANDOM_LENGTH = 5;
    private static final int MAX_ATTEMPTS = 20;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyMMdd");

    private final Random random;
    private final Clock clock;

    public GenerateurCodeSuivi() {
        this(new SecureRandom(), Clock.systemDefaultZone());
    }

    /** Constructeur injectable pour les tests (Random et horloge maîtrisés). */
    public GenerateurCodeSuivi(Random random, Clock clock) {
        this.random = random;
        this.clock = clock;
    }

    /**
     * Génère un code unique.
     * @param alreadyExists test d'existence (ex : repository::existsByTrackingCode)
     */
    public String genererUnique(Predicate<String> alreadyExists) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            String code = generer();
            if (!alreadyExists.test(code)) {
                return code;
            }
        }
        throw new IllegalStateException("Impossible de générer un code de suivi unique après " + MAX_ATTEMPTS + " essais");
    }

    public String generer() {
        String datePart = LocalDate.now(clock).format(DATE);
        StringBuilder rnd = new StringBuilder(RANDOM_LENGTH);
        for (int i = 0; i < RANDOM_LENGTH; i++) {
            rnd.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        String body = datePart + rnd;
        return PREFIX + "-" + datePart + "-" + rnd + checkChar(body);
    }

    /** Vérifie le format et le caractère de contrôle (utile pour valider la saisie au comptoir). */
    public static boolean estValide(String code) {
        if (code == null) return false;
        String c = normaliser(code);
        if (!c.matches("REP-\\d{6}-[" + ALPHABET + "]{" + (RANDOM_LENGTH + 1) + "}")) return false;
        String datePart = c.substring(4, 10);
        String rest = c.substring(11);
        String body = datePart + rest.substring(0, RANDOM_LENGTH);
        return rest.charAt(RANDOM_LENGTH) == checkChar(body);
    }

    /** Majuscules + correction des confusions classiques (O→0, I/L→1). */
    public static String normaliser(String code) {
        // "REP" ne contient ni O, ni I, ni L : on peut corriger toute la chaîne sans risque
        return code.trim().toUpperCase().replace(" ", "")
                .replace('O', '0').replace('I', '1').replace('L', '1');
    }

    /**
     * Somme pondérée par des poids impairs (1, 3, 5...) modulo 32.
     * Un poids impair est inversible modulo 32 : toute erreur sur UN caractère change donc la somme
     * et est détectée à 100 %. Une inversion de deux voisins est détectée sauf si leurs valeurs diffèrent de 16.
     */
    static char checkChar(String body) {
        int sum = 0;
        for (int i = 0; i < body.length(); i++) {
            int value = ALPHABET.indexOf(body.charAt(i));
            sum += value * (2 * i + 1);
        }
        return ALPHABET.charAt(sum % ALPHABET.length());
    }
}
