
package ma.emsi.reparation.gestionauthentification.dao;

import java.util.Optional;
import org.hibernate.Session;
import org.hibernate.Transaction;
import ma.emsi.reparation.gestionauthentification.entity.Utilisateur;

public class UtilisateurDao {

    public void save(Utilisateur utilisateur) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.saveOrUpdate(utilisateur);
            tx.commit();
        }
    }

    public Optional<Utilisateur> findByLogin(String login) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session
                    .createQuery("from Utilisateur u where u.login = :login", Utilisateur.class)
                    .setParameter("login", login)
                    .uniqueResultOptional();
        }
    }

    public long count() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session
                    .createQuery("select count(u) from Utilisateur u", Long.class)
                    .uniqueResult();
        }
    }
}