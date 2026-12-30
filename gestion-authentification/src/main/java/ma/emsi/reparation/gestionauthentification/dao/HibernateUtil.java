package ma.emsi.reparation.gestionauthentification.dao;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {

    private static SessionFactory sessionFactory;

    private HibernateUtil() {
    }

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            Configuration configuration = new Configuration().configure();
            String motDePasse = System.getenv("DB_PASSWORD");
            if (motDePasse != null) {
                configuration.setProperty("hibernate.connection.password", motDePasse);
            }
            sessionFactory = configuration.buildSessionFactory();
        }
        return sessionFactory;
    }
}
