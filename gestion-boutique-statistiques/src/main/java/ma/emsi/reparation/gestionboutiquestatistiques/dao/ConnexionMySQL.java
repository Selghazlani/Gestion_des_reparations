package ma.emsi.reparation.gestionboutiquestatistiques.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Même base et port que le docker-compose de l'équipe. Aucun secret stocké dans Git. */
public final class ConnexionMySQL {
    private ConnexionMySQL() {}
    public static Connection ouvrir() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3307/gestion_reparation");
        String user = System.getenv("MYSQL_USER");
        String password = System.getenv("MYSQL_PASSWORD");
        if (user == null || user.isBlank() || password == null)
            throw new SQLException("Configurer MYSQL_USER et MYSQL_PASSWORD dans l'environnement");
        return DriverManager.getConnection(url, user, password);
    }
}

