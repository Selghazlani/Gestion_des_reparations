package ma.emsi.reparation.tickets;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

/**
 * Connexion Hibernate de la partie « Tickets ».
 * Lit src/main/resources/hibernate.cfg.xml (copie de hibernate.cfg.example.xml avec vos identifiants).
 *
 * Nom différent du HibernateUtil du module caisse pour éviter tout conflit lors de la fusion finale :
 * les deux lisent le même hibernate.cfg.xml, il suffira de garder une seule classe à la fin.
 */
public final class TicketsHibernateUtil {

    private static SessionFactory sessionFactory;

    private TicketsHibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                sessionFactory = new Configuration().configure().buildSessionFactory();
            } catch (RuntimeException e) {
                throw new IllegalStateException("Impossible d'initialiser Hibernate : vérifiez que MySQL est lancé "
                        + "(docker compose up -d) et que src/main/resources/hibernate.cfg.xml existe. Cause : "
                        + e.getMessage(), e);
            }
        }
        return sessionFactory;
    }

    public static synchronized void shutdown() {
        if (sessionFactory != null) {
            sessionFactory.close();
            sessionFactory = null;
        }
    }
}
