package service;

import org.junit.jupiter.api.Test;

import javax.persistence.EntityManagerFactory;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertThrows;

class GestionSuiviImplTest {

    /** Fabrique qui échoue au moindre appel : prouve qu'aucune requête n'est tentée. */
    private static EntityManagerFactory fabriqueInterdite() {
        return (EntityManagerFactory) Proxy.newProxyInstance(
                EntityManagerFactory.class.getClassLoader(),
                new Class<?>[]{EntityManagerFactory.class},
                (proxy, methode, args) -> {
                    throw new AssertionError("Aucun accès à la base attendu : " + methode.getName());
                });
    }

    @Test
    void formatVerifieAvantToutAccesALaBase() {
        IGestionSuivi service = new GestionSuiviImpl(fabriqueInterdite());
        assertThrows(CodeInvalideException.class, () -> service.rechercherParCode("abc"));
        assertThrows(CodeInvalideException.class, () -> service.rechercherParCode(""));
        assertThrows(CodeInvalideException.class, () -> service.rechercherParCode(null));
        assertThrows(CodeInvalideException.class, () -> service.rechercherParCode("REP-12"));
    }
}
