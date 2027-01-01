package dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * ANCIEN HibernateUtil du module, gardé temporairement à la demande du groupe.
 * Le code du module utilise désormais le HibernateUtil partagé :
 * ma.emsi.reparation.util.HibernateUtil (module gestion-commun).
 * À supprimer une fois l'intégration terminée.
 */
@Deprecated
public class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY =
            buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            return new Configuration()
                    .configure("hibernate.cfg.xml")
                    .buildSessionFactory();

        } catch (Throwable ex) {
            System.err.println("Erreur de création de SessionFactory : " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}
