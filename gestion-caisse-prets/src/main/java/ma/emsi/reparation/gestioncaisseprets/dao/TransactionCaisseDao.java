
package ma.emsi.reparation.gestioncaisseprets.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;
import ma.emsi.reparation.util.HibernateUtil;

public class TransactionCaisseDao {

    // 1. Enregistrer une transaction
    public void enregistrer(TransactionCaisse transactionCaisse) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            session.save(transactionCaisse);

            transaction.commit();

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                "Erreur lors de l'enregistrement de la transaction", e);
        }
    }

    // 2. Rechercher une transaction par son ID
    public TransactionCaisse trouverParId(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.get(TransactionCaisse.class, id);
        }
    }

    // 3. Consulter toutes les transactions d'une caisse
    public List<TransactionCaisse> trouverParCaisseId(Long idCaisse) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM TransactionCaisse t WHERE t.idCaisse = :id ORDER BY t.dateTransaction DESC",
                    TransactionCaisse.class)
                    .setParameter("id", idCaisse)
                    .getResultList();
        }
    }
    public List<TransactionCaisse> trouverParTicketId(Long idTicket) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                "FROM TransactionCaisse t WHERE t.idTicket = :id " +
                "ORDER BY t.dateTransaction DESC",
                TransactionCaisse.class)
                .setParameter("id", idTicket)
                .getResultList();
        }
    }
}
