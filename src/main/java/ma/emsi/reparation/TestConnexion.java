
package ma.emsi.reparation;

public class TestConnexion {

    public static void main(String[] args) {

        try {
            HibernateUtil.getSessionFactory();

            System.out.println("Connexion Hibernate réussie !");
            
        } catch (Exception e) {
            System.out.println("Échec de la connexion !");
            e.printStackTrace();

        } finally {
            HibernateUtil.shutdown();
        }
    }
}
