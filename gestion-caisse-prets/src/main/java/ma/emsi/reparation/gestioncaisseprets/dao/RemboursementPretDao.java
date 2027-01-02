
package ma.emsi.reparation.gestioncaisseprets.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.RemboursementPret;
import ma.emsi.reparation.util.HibernateUtil;

public class RemboursementPretDao {

    public void enregistrer(RemboursementPret remboursement) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            session.save(remboursement);

            transaction.commit();

        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                "Erreur lors de l'enregistrement du remboursement", e);
        }
    }

    public RemboursementPret trouverParId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.get(RemboursementPret.class, id);
        }
    }

    public List<RemboursementPret> trouverParPretId(Long idPret) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM RemboursementPret r WHERE r.idPret = :id ORDER BY r.dateRemboursement DESC",
                    RemboursementPret.class)
                    .setParameter("id", idPret)
                    .getResultList();
        }
    }
}
