package test;

import ma.emsi.reparation.util.HibernateUtil;

/**
 * Vérifie la connexion à MySQL via Hibernate (lancer « docker compose up -d » avant).
 * Clic droit → Run As → Java Application.
 */
public class TestConnexion {

    public static void main(String[] args) {

        try {
            HibernateUtil.getSessionFactory();

            System.out.println("Connexion Hibernate réussie !");

        } catch (Throwable e) {
            System.out.println("Échec de la connexion !");
            e.printStackTrace();

        } finally {
            HibernateUtil.shutdown();
        }
    }
}
