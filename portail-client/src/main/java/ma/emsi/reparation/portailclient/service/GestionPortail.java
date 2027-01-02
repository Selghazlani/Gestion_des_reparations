package ma.emsi.reparation.portailclient.service;

import javax.persistence.EntityManager;

import entity.Ticket;
import ma.emsi.reparation.util.HibernateUtil;

public class GestionPortail implements IGestionPortail {

    @Override
    public Ticket rechercher(String code) throws Exception {
        EntityManager em = HibernateUtil.getSessionFactory().openSession();
        try {
            return em.createQuery("from Ticket t where t.codeSuivi = :code", Ticket.class)
                    .setParameter("code", code.trim().toUpperCase())
                    .getResultList()
                    .stream()
                    .findFirst()
                    .orElseThrow(() -> new Exception("Ticket n'existe pas !"));
        } finally {
            em.close();
        }
    }
}
