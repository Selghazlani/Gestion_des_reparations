package ma.emsi.reparation.portailclient.dao;

import ma.emsi.reparation.portailclient.entity.Ticket;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.util.Optional;

/** Accès à la base pour le portail client : lecture seule. */
public class TicketDao {

    // join fetch : le client et les appareils sont chargés avec le ticket (pas de LazyInitializationException)
    private static final String REQUETE_PAR_CODE =
            "select distinct t from Ticket t join fetch t.client left join fetch t.appareils a "
                    + "where t.codeSuivi = :code order by a.id";

    private EntityManagerFactory emf; // ouverte au premier appel (donc hors du thread Swing)

    public Optional<Ticket> trouverParCode(String code) {
        EntityManager em = getEntityManagerFactory().createEntityManager(); // créé à chaque recherche
        try {
            return em.createQuery(REQUETE_PAR_CODE, Ticket.class)
                    .setParameter("code", code)
                    .getResultList()
                    .stream()
                    .findFirst();
        } finally {
            em.close(); // fermé à chaque recherche
        }
    }

    private synchronized EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("UP_Reparation");
        }
        return emf;
    }
}
