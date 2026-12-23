package dao;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Insère un client et un ticket avec 3 appareils de statuts différents, puis affiche le code de suivi.
 * À exécuter avant le portail : mvn compile exec:java -Dexec.mainClass=dao.DonneesDemo
 * Chaque exécution ajoute un nouveau client et un nouveau ticket (nouveau code).
 */
public final class DonneesDemo {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom ALEA = new SecureRandom();

    private DonneesDemo() {
    }

    public static void main(String[] args) {
        EntityManager em = JpaUtil.getEntityManagerFactory().createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Client client = new Client("Benali", "Youssef", "0612345678");
            em.persist(client);

            Ticket ticket = new Ticket();
            ticket.setCodeSuivi(genererCodeUnique(em));
            ticket.setClient(client);
            ticket.setAvance(new BigDecimal("400.00"));
            ticket.setDateCreation(LocalDateTime.now());
            em.persist(ticket);

            List<Appareil> appareils = List.of(
                    nouvelAppareil("Ordinateur portable", "Dell", "Inspiron 15",
                            "Ne démarre plus, écran noir", StatutAppareil.EN_COURS, "600.00"),
                    nouvelAppareil("Smartphone", "Samsung", "Galaxy A52",
                            "Écran cassé", StatutAppareil.TERMINE, "300.00"),
                    nouvelAppareil("Imprimante", "HP", "LaserJet Pro M15",
                            "Bourrage papier, pièce en attente", StatutAppareil.BLOQUE, "150.00"));
            for (Appareil appareil : appareils) {
                appareil.setTicket(ticket);
                ticket.getAppareils().add(appareil);
                em.persist(appareil);
            }

            tx.commit();

            BigDecimal total = appareils.stream().map(Appareil::getCout).reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println("=== Données de démonstration insérées ===");
            System.out.println("Client        : " + client.getPrenom() + " " + client.getNom());
            System.out.println("Appareils     : " + appareils.size() + " (EN_COURS, TERMINE, BLOQUE)");
            System.out.println("Coût total    : " + total + " | avance : " + ticket.getAvance()
                    + " | reste à payer attendu : " + total.subtract(ticket.getAvance()));
            System.out.println("Code de suivi : " + ticket.getCodeSuivi());
            System.out.println("Saisissez ce code dans le portail client.");
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e; // jamais avalée : l'erreur remonte et s'affiche dans la console
        } finally {
            em.close();
            JpaUtil.fermer();
        }
    }

    private static Appareil nouvelAppareil(String type, String marque, String modele, String probleme,
                                           StatutAppareil statut, String cout) {
        Appareil appareil = new Appareil();
        appareil.setType(type);
        appareil.setMarque(marque);
        appareil.setModele(modele);
        appareil.setProbleme(probleme);
        appareil.setStatut(statut);
        appareil.setCout(new BigDecimal(cout));
        return appareil;
    }

    // TEMPORAIRE : la génération officielle du code (F09) est écrite par Badr.
    private static String genererCodeUnique(EntityManager em) {
        for (int essai = 0; essai < 20; essai++) {
            StringBuilder code = new StringBuilder("REP-");
            for (int i = 0; i < 6; i++) {
                code.append(ALPHABET.charAt(ALEA.nextInt(ALPHABET.length())));
            }
            Long existants = em.createQuery("select count(t) from Ticket t where t.codeSuivi = :code", Long.class)
                    .setParameter("code", code.toString())
                    .getSingleResult();
            if (existants == 0) {
                return code.toString();
            }
        }
        throw new IllegalStateException("Impossible de générer un code de suivi unique.");
    }
}
