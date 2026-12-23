package dao;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

/**
 * Point d'accès unique à l'EntityManagerFactory (coûteux à créer, donc partagé).
 * Les EntityManager, eux, sont créés et fermés par chaque opération.
 */
public final class JpaUtil {

    public static final String UNITE_PERSISTANCE = "UP_Reparation";

    private static EntityManagerFactory emf;
    private static boolean crochetInstalle;

    private JpaUtil() {
    }

    public static synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            emf = Persistence.createEntityManagerFactory(UNITE_PERSISTANCE);
            if (!crochetInstalle) {
                // Libère les connexions à la fermeture de l'application.
                Runtime.getRuntime().addShutdownHook(new Thread(JpaUtil::fermer, "fermeture-emf"));
                crochetInstalle = true;
            }
        }
        return emf;
    }

    public static synchronized void fermer() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
        emf = null;
    }
}
