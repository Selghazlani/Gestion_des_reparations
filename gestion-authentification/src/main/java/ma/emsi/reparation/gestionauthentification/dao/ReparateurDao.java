package ma.emsi.reparation.gestionauthentification.dao;

import java.util.List;
import org.hibernate.Session;
import ma.emsi.reparation.gestionauthentification.entity.Reparateur;

public class ReparateurDao {

    public boolean existsByNumeroPatente(String numeroPatente) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Long total = session
                    .createQuery("select count(r) from Reparateur r where r.numeroPatente = :numero", Long.class)
                    .setParameter("numero", numeroPatente)
                    .uniqueResult();
            return total > 0;
        }
    }

    public List<Reparateur> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Reparateur", Reparateur.class).list();
        }
    }
}