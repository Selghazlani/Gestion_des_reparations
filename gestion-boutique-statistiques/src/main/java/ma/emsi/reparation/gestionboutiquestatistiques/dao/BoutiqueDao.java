package ma.emsi.reparation.gestionboutiquestatistiques.dao;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.Boutique;
import java.sql.*;

public class BoutiqueDao {
    public Boutique trouver(Connection connexion, long proprietaireId) throws SQLException {
        String sql = "SELECT id_boutique, nom, id_proprietaire, pourcentage_proprietaire FROM boutique WHERE id_boutique=1 AND id_proprietaire=?";
        try (PreparedStatement ps = connexion.prepareStatement(sql)) {
            ps.setLong(1, proprietaireId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SecurityException("Aucune boutique autorisée pour ce propriétaire");
                return new Boutique(rs.getLong(1), rs.getString(2), rs.getLong(3), rs.getBigDecimal(4));
            }
        }
    }
}

