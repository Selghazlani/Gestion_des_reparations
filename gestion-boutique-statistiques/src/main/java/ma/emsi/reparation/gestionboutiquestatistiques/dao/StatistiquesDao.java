package ma.emsi.reparation.gestionboutiquestatistiques.dao;

import ma.emsi.reparation.gestionboutiquestatistiques.entity.*;
import java.sql.SQLException;
import java.util.List;

/** Contrat de lecture : aucune écriture sur les tickets, appareils ou caisses. */
public interface StatistiquesDao {
    record Donnees(Boutique boutique, List<StatistiquesReparateur> reparateurs) {
        public Donnees { reparateurs = List.copyOf(reparateurs); }
    }
    Donnees charger(long proprietaireId, Periode periode) throws SQLException;
}

