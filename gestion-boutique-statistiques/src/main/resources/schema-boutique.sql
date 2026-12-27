-- Base commune : gestion_reparation. Exécuter une seule fois par l'administrateur.
-- L'architecture actuelle ne relie pas caisse/ticket à plusieurs boutiques :
-- une boutique unique, dont l'identité propriétaire vient du module authentification.
CREATE TABLE IF NOT EXISTS boutique (
    id_boutique BIGINT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    id_proprietaire BIGINT NOT NULL,
    pourcentage_proprietaire DECIMAL(5,2) NOT NULL,
    CONSTRAINT chk_boutique_unique CHECK (id_boutique = 1),
    CONSTRAINT chk_pourcentage CHECK (pourcentage_proprietaire BETWEEN 0 AND 100)
);
-- Après la création du compte propriétaire, adapter ces valeurs avec l'équipe :
-- INSERT INTO boutique VALUES (1, 'Ma boutique', ID_PROPRIETAIRE_REEL, POURCENTAGE_VALIDE);
-- Aucun FK vers l'authentification : le nom de sa table n'est pas encore publié.

