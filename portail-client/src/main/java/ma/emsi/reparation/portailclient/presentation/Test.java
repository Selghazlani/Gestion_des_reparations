package ma.emsi.reparation.portailclient.presentation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import javax.persistence.EntityManager;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import entity.Appareil;
import entity.Client;
import entity.Ticket;
import service.GenerateurCodeSuivi;

// À lancer une fois : crée les tables et un ticket d'essai
public class Test {
    public static void main(String[] args) {
        SessionFactory factory = new Configuration().configure()
                .setProperty("hibernate.hbm2ddl.auto", "update")
                .buildSessionFactory();
        EntityManager em = factory.createEntityManager();

        Client client = new Client("Benali", "Youssef", "0612345678");
        Ticket t = new Ticket(new GenerateurCodeSuivi().generer(), client, 1L, LocalDateTime.now());
        // Le dernier paramètre est le prix : le coût total du ticket est calculé tout seul
        t.ajouterAppareil(new Appareil("Smartphone", "Samsung", "A52", "SN-001",
                "Autre", "Écran cassé", new BigDecimal("1000")));
        t.enregistrerPaiement(new BigDecimal("400"));

        em.getTransaction().begin();
        em.persist(t);
        em.getTransaction().commit();

        System.out.println("Code de suivi : " + t.getCodeSuivi());
        em.close();
        factory.close();
    }
}