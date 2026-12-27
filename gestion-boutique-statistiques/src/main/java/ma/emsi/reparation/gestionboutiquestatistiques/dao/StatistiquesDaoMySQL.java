package ma.emsi.reparation.gestionboutiquestatistiques.dao;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import java.sql.*;
import java.math.BigDecimal;
import java.util.*;

/**
 * Requêtes sur les tables existantes des branches caisse-pret et badr/tickets-repear.
 * Agrégations séparées pour éviter la multiplication des montants par les jointures 1-N.
 */
public final class StatistiquesDaoMySQL implements StatistiquesDao {
    private final BoutiqueDao boutiqueDao = new BoutiqueDao();

    private static final class Ligne {
        BigDecimal recettes = BigDecimal.ZERO, depenses = BigDecimal.ZERO, solde = BigDecimal.ZERO;
        BigDecimal cout = BigDecimal.ZERO, paye = BigDecimal.ZERO;
        long tickets;
        final Map<StatutAppareil, Long> appareils = new EnumMap<>(StatutAppareil.class);
    }

    @Override
    public Donnees charger(long proprietaireId, Periode periode) throws SQLException {
        try (Connection c = ConnexionMySQL.ouvrir()) {
            c.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);
            c.setReadOnly(true);
            c.setAutoCommit(false);
            try {
                Boutique boutique = boutiqueDao.trouver(c, proprietaireId);
                Map<Long, Ligne> lignes = new TreeMap<>();
                // Instantané de tous les soldes, y compris comptes sans mouvement durant la période.
                try (PreparedStatement ps = c.prepareStatement("SELECT id_reparateur, SUM(soldeActuel) FROM caisse GROUP BY id_reparateur");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) ligne(lignes, rs.getLong(1)).solde = rs.getBigDecimal(2);
                }
                // Prêts/remboursements internes exclus des produits et charges.
                String mouvements = """
                    SELECT c.id_reparateur,
                    SUM(CASE WHEN m.typeTransaction='RECETTE' THEN m.montant ELSE 0 END),
                    SUM(CASE WHEN m.typeTransaction='DEPENSE' THEN m.montant ELSE 0 END)
                    FROM transaction_caisse m JOIN caisse c ON c.idCaisse=m.id_caisse
                    WHERE m.dateTransaction >= ? AND m.dateTransaction < ?
                    GROUP BY c.id_reparateur
                    """;
                try (PreparedStatement ps = c.prepareStatement(mouvements)) {
                    dates(ps, periode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Ligne l = ligne(lignes, rs.getLong(1));
                            l.recettes = rs.getBigDecimal(2); l.depenses = rs.getBigDecimal(3);
                        }
                    }
                }
                String tickets = """
                    SELECT id_reparateur, COUNT(*), SUM(coutTotal), SUM(montantPaye)
                    FROM ticket WHERE dateCreation >= ? AND dateCreation < ? GROUP BY id_reparateur
                    """;
                try (PreparedStatement ps = c.prepareStatement(tickets)) {
                    dates(ps, periode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Ligne l = ligne(lignes, rs.getLong(1));
                            l.tickets = rs.getLong(2); l.cout = rs.getBigDecimal(3); l.paye = rs.getBigDecimal(4);
                        }
                    }
                }
                String appareils = """
                    SELECT t.id_reparateur, a.statut, COUNT(*)
                    FROM appareil a JOIN ticket t ON t.idTicket=a.id_ticket
                    WHERE t.dateCreation >= ? AND t.dateCreation < ?
                    GROUP BY t.id_reparateur, a.statut
                    """;
                try (PreparedStatement ps = c.prepareStatement(appareils)) {
                    dates(ps, periode);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            StatutAppareil statut;
                            try { statut = StatutAppareil.valueOf(rs.getString(2)); }
                            catch (IllegalArgumentException ex) { throw new SQLException("Statut appareil non reconnu", ex); }
                            ligne(lignes, rs.getLong(1)).appareils.put(statut, rs.getLong(3));
                        }
                    }
                }
                List<StatistiquesReparateur> resultat = new ArrayList<>();
                lignes.forEach((id, l) -> resultat.add(new StatistiquesReparateur(id, l.recettes, l.depenses,
                        l.solde, l.tickets, l.cout, l.paye, l.appareils)));
                c.commit();
                return new Donnees(boutique, resultat);
            } catch (SQLException | RuntimeException ex) {
                try { c.rollback(); } catch (SQLException rollback) { ex.addSuppressed(rollback); }
                throw ex;
            }
        }
    }

    private static Ligne ligne(Map<Long, Ligne> lignes, long id) {
        return lignes.computeIfAbsent(id, k -> new Ligne());
    }
    private static void dates(PreparedStatement ps, Periode periode) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(periode.debut().atStartOfDay()));
        ps.setTimestamp(2, Timestamp.valueOf(periode.fin().plusDays(1).atStartOfDay()));
    }
}

