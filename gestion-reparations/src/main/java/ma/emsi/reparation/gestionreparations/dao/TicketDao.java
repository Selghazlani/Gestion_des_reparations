package ma.emsi.reparation.gestionreparations.dao;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestionreparations.dao.HibernateUtil;
import ma.emsi.reparation.gestionreparations.entity.Ticket;

/**
 * Accès aux données des tickets de réparation (tables ticket, appareil, client, historique_statut).
 * Le ticket est enregistré en entier : ses appareils et leurs historiques suivent par cascade.
 */
public class TicketDao {

    // 1. Enregistrer (création ou mise à jour) un ticket complet
    public Ticket enregistrer(Ticket ticket) {

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            // merge gère la création et la modification, y compris les appareils retirés (orphanRemoval)
            Ticket enregistre = (Ticket) session.merge(ticket);

            transaction.commit();

            return enregistre;

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException("Erreur lors de l'enregistrement du ticket", e);
        }
    }

    // 2. Chercher un ticket par son code de suivi
    public Optional<Ticket> trouverParCodeSuivi(String codeSuivi) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Ticket t WHERE t.codeSuivi = :code",
                    Ticket.class)
                    .setParameter("code", codeSuivi)
                    .uniqueResultOptional();
        }
    }

    // 3. Chercher les tickets dont un réparateur est responsable
    public List<Ticket> trouverParReparateur(Long idReparateur) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Ticket t WHERE t.reparateurId = :id ORDER BY t.dateCreation DESC",
                    Ticket.class)
                    .setParameter("id", idReparateur)
                    .getResultList();
        }
    }

    // 4. Tous les tickets
    public List<Ticket> trouverTous() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Ticket t ORDER BY t.dateCreation DESC",
                    Ticket.class)
                    .getResultList();
        }
    }

    // 5. Vérifier si un code de suivi existe déjà (unicité)
    public boolean existeCodeSuivi(String codeSuivi) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Long nombre = session.createQuery(
                    "SELECT COUNT(t) FROM Ticket t WHERE t.codeSuivi = :code",
                    Long.class)
                    .setParameter("code", codeSuivi)
                    .getSingleResult();

            return nombre != null && nombre > 0;
        }
    }
}
