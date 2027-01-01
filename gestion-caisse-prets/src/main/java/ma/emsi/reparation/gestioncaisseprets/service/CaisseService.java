
package ma.emsi.reparation.gestioncaisseprets.service;

import java.math.BigDecimal;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;
import ma.emsi.reparation.gestioncaisseprets.entity.TypeTransaction;
import ma.emsi.reparation.util.HibernateUtil;

public class CaisseService {

    // Créer automatiquement une caisse pour un nouveau réparateur
    public void creerCaisse(Long idReparateur) {

        if (idReparateur == null || idReparateur <= 0) {
            throw new IllegalArgumentException(
                "L'identifiant du réparateur est invalide."
            );
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                Caisse caisseExistante = session.createQuery(
                        "FROM Caisse c WHERE c.idReparateur = :id",
                        Caisse.class)
                        .setParameter("id", idReparateur)
                        .uniqueResult();

                if (caisseExistante != null) {
                    throw new IllegalArgumentException(
                        "Ce réparateur possède déjà une caisse."
                    );
                }

                Caisse nouvelleCaisse = new Caisse();

                nouvelleCaisse.setIdReparateur(idReparateur);
                nouvelleCaisse.setSoldeActuel(BigDecimal.ZERO);
                nouvelleCaisse.setDateCreation(
                    java.time.LocalDateTime.now()
                );

                session.save(nouvelleCaisse);

                transaction.commit();

            } catch (Exception e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw new RuntimeException(
                    "Erreur lors de la création de la caisse : "
                    + e.getMessage(), e
                );
            }
        }
    }

    public void ajouterRecette(Long idReparateur,
                               BigDecimal montant,
                               String description) {

        enregistrerMouvement(
            idReparateur, montant, description, TypeTransaction.RECETTE
        );
    }

    public void enregistrerDepense(Long idReparateur,
                                   BigDecimal montant,
                                   String description) {

        enregistrerMouvement(
            idReparateur, montant, description, TypeTransaction.DEPENSE
        );
    }

    private void enregistrerMouvement(Long idReparateur,
                                      BigDecimal montant,
                                      String description,
                                      TypeTransaction type) {

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Le montant doit être strictement positif."
            );
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                Caisse caisse = session.createQuery(
                        "FROM Caisse c WHERE c.idReparateur = :id",
                        Caisse.class)
                        .setParameter("id", idReparateur)
                        .uniqueResult();

                if (caisse == null) {
                    throw new IllegalArgumentException(
                        "Aucune caisse trouvée pour ce réparateur."
                    );
                }

                BigDecimal nouveauSolde;

                if (type == TypeTransaction.RECETTE) {

                    nouveauSolde = caisse.getSoldeActuel().add(montant);

                } else {

                    if (caisse.getSoldeActuel().compareTo(montant) < 0) {
                        throw new IllegalArgumentException(
                            "Solde insuffisant pour effectuer cette dépense."
                        );
                    }

                    nouveauSolde = caisse.getSoldeActuel().subtract(montant);
                }

                caisse.setSoldeActuel(nouveauSolde);

                TransactionCaisse mouvement = new TransactionCaisse();
                mouvement.setMontant(montant);
                mouvement.setTypeTransaction(type);
                mouvement.setDescription(description);
                mouvement.setIdCaisse(caisse.getIdCaisse());

                session.save(mouvement);

                transaction.commit();

            } catch (Exception e) {

                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw new RuntimeException(
                    "Erreur lors de l'enregistrement du mouvement : "
                    + e.getMessage(), e
                );
            }
        }
    }
}
