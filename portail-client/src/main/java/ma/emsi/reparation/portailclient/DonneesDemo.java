package ma.emsi.reparation.portailclient;

import ma.emsi.reparation.portailclient.entity.Appareil;
import ma.emsi.reparation.portailclient.entity.Client;
import ma.emsi.reparation.portailclient.entity.StatutAppareil;
import ma.emsi.reparation.portailclient.entity.Ticket;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Insère un client et un ticket avec 3 appareils de statuts différents, puis affiche le code de suivi.
 * À lancer UNE fois avant le portail (chaque lancement crée un nouveau ticket).
 */
public class DonneesDemo {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("UP_Reparation");
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Client client = new Client();
            client.setNom("Benali");
            client.setPrenom("Youssef");
            client.setTelephone("0612345678");
            em.persist(client);

            Ticket ticket = new Ticket();
            // TEMPORAIRE : la vraie génération du code est faite par Badr
            ticket.setCodeSuivi("REP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase());
            ticket.setClient(client);
            ticket.setAvance(new BigDecimal("400"));
            ticket.setDateCreation(LocalDateTime.now());
            em.persist(ticket);

            ajouterAppareil(em, ticket, "Ordinateur portable", "Dell", "Inspiron 15",
                    "Ne démarre plus", StatutAppareil.EN_COURS, "600");
            ajouterAppareil(em, ticket, "Smartphone", "Samsung", "Galaxy A52",
                    "Écran cassé", StatutAppareil.TERMINE, "300");
            ajouterAppareil(em, ticket, "Imprimante", "HP", "LaserJet M15",
                    "Bourrage papier, pièce en attente", StatutAppareil.BLOQUE, "150");

            em.getTransaction().commit();
            System.out.println("Code de suivi : " + ticket.getCodeSuivi()
                    + "   (coût total 1050, avance 400, reste à payer 650)");
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e; // l'erreur reste visible dans la console
        } finally {
            em.close();
            emf.close();
        }
    }

    private static void ajouterAppareil(EntityManager em, Ticket ticket, String type, String marque,
                                        String modele, String probleme, StatutAppareil statut, String cout) {
        Appareil appareil = new Appareil();
        appareil.setType(type);
        appareil.setMarque(marque);
        appareil.setModele(modele);
        appareil.setProbleme(probleme);
        appareil.setStatut(statut);
        appareil.setCout(new BigDecimal(cout));
        appareil.setTicket(ticket);
        ticket.getAppareils().add(appareil);
        em.persist(appareil);
    }
}
