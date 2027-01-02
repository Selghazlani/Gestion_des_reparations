package ma.emsi.reparation.portailclient.dao;

import java.util.Optional;

import javax.persistence.EntityManager;

import entity.Ticket;
import ma.emsi.reparation.util.HibernateUtil;

public class TicketDao {

    public Optional<Ticket> trouverParCode(String code) {
        EntityManager em = HibernateUtil.getSessionFactory().openSession();
        try {
            return em.createQuery("from Ticket t where t.codeSuivi = :code", Ticket.class)
                    .setParameter("code", code)
                    .getResultList()
                    .stream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}
