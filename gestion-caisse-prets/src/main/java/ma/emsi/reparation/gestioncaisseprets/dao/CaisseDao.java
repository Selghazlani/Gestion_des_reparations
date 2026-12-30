
package ma.emsi.reparation.gestioncaisseprets.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import java.util.List;

import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.util.HibernateUtil;

public class CaisseDao {

    // 1. Enregistrer une nouvelle caisse
    public void enregistrer(Caisse caisse) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.save(caisse);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException("Erreur lors de l'enregistrement de la caisse", e);
        }
    }

    // 2. Chercher une caisse par son ID
    public Caisse trouverParId(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.get(Caisse.class, id);
        }
    }

    // 3. Chercher la caisse d'un réparateur
    public Caisse trouverParReparateurId(Long idReparateur) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Caisse c WHERE c.idReparateur = :id",
                    Caisse.class)
                    .setParameter("id", idReparateur)
                    .uniqueResult();
        }
    }

    // 4. Modifier une caisse
    public void mettreAJour(Caisse caisse) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.merge(caisse);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException("Erreur lors de la modification de la caisse", e);
        }
    }
    public List<Caisse> trouverToutesLesCaisses() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Caisse c ORDER BY c.idCaisse",
                    Caisse.class)
                    .getResultList();
        }
    }
}
