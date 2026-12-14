package ma.emsi.reparation.tickets.repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import ma.emsi.reparation.tickets.domain.Ticket;

/**
 * Persistance MySQL via Hibernate (base commune du groupe : gestion_reparation).
 *
 * Tables créées par Hibernate (hbm2ddl.auto = update) :
 *   client(idClient, nom, prenom, telephone)
 *   ticket(idTicket, codeSuivi UNIQUE, dateCreation, coutTotal, montantPaye, id_client → client, id_reparateur)
 *   appareil(idAppareil, id_ticket → ticket, type, marque, modele, numeroSerie, typeProbleme,
 *            problemeSignale, statut, dateReception)
 *   historique_statut(idHistorique, id_appareil → appareil, ancienStatut, nouveauStatut, dateChangement, commentaire)
 *
 * Utilisation :  new HibernateTicketRepository(TicketsHibernateUtil.getSessionFactory())
 */
public class HibernateTicketRepository implements TicketRepository {

    private final SessionFactory sessionFactory;

    public HibernateTicketRepository(SessionFactory sessionFactory) {
        this.sessionFactory = Objects.requireNonNull(sessionFactory, "sessionFactory");
    }

    /**
     * Enregistre le ticket complet (client, appareils, historiques) en une transaction.
     * merge() gère à la fois la création et la mise à jour, y compris la suppression
     * des appareils retirés (orphanRemoval). On renvoie l'instance fusionnée, qui porte les ids générés.
     */
    @Override
    public Ticket enregistrer(Ticket ticket) {
        return enTransaction(session -> (Ticket) session.merge(ticket));
    }

    @Override
    public Optional<Ticket> trouverParCodeSuivi(String codeSuivi) {
        return enLecture(session -> session
                .createQuery("from Ticket t where t.codeSuivi = :code", Ticket.class)
                .setParameter("code", codeSuivi)
                .uniqueResultOptional());
    }

    @Override
    public List<Ticket> trouverParReparateur(Long reparateurId) {
        return enLecture(session -> session
                .createQuery("from Ticket t where t.reparateurId = :rep order by t.dateCreation desc", Ticket.class)
                .setParameter("rep", reparateurId)
                .getResultList());
    }

    @Override
    public List<Ticket> trouverTous() {
        return enLecture(session -> session
                .createQuery("from Ticket t order by t.dateCreation desc", Ticket.class)
                .getResultList());
    }

    @Override
    public boolean existeCodeSuivi(String codeSuivi) {
        Long n = enLecture(session -> session
                .createQuery("select count(t) from Ticket t where t.codeSuivi = :code", Long.class)
                .setParameter("code", codeSuivi)
                .getSingleResult());
        return n != null && n > 0;
    }

    // ---------------- Gestion des sessions ----------------

    private <R> R enLecture(Function<Session, R> travail) {
        try (Session session = sessionFactory.openSession()) {
            return travail.apply(session);
        }
    }

    private <R> R enTransaction(Function<Session, R> travail) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                R resultat = travail.apply(session);
                tx.commit();
                return resultat;
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
