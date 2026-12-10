
package ma.emsi.reparation.service;

import java.math.BigDecimal;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.HibernateUtil;
import ma.emsi.reparation.entity.Caisse;
import ma.emsi.reparation.entity.Pret;
import ma.emsi.reparation.entity.StatutPret;
import ma.emsi.reparation.entity.TransactionCaisse;
import ma.emsi.reparation.entity.TypeTransaction;

public class PretService {


public void accorderPret(Long idPreteur,
                         Long idEmprunteur,
                         BigDecimal montant) {

    if (idPreteur.equals(idEmprunteur)) {
        throw new IllegalArgumentException(
            "Un réparateur ne peut pas se prêter de l'argent à lui-même."
        );
    }

    if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
            "Le montant du prêt doit être positif."
        );
    }

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

        Transaction transaction = session.beginTransaction();

        try {
            Caisse caissePreteur = session.createQuery(
                    "FROM Caisse c WHERE c.idReparateur = :id",
                    Caisse.class)
                    .setParameter("id", idPreteur)
                    .uniqueResult();

            Caisse caisseEmprunteur = session.createQuery(
                    "FROM Caisse c WHERE c.idReparateur = :id",
                    Caisse.class)
                    .setParameter("id", idEmprunteur)
                    .uniqueResult();

            if (caissePreteur == null || caisseEmprunteur == null) {
                throw new IllegalArgumentException(
                    "Une des caisses n'existe pas."
                );
            }

            if (caissePreteur.getSoldeActuel().compareTo(montant) < 0) {
                throw new IllegalArgumentException(
                    "Solde insuffisant pour accorder ce prêt."
                );
            }

            caissePreteur.setSoldeActuel(
                caissePreteur.getSoldeActuel().subtract(montant)
            );

            caisseEmprunteur.setSoldeActuel(
                caisseEmprunteur.getSoldeActuel().add(montant)
            );

            Pret pret = new Pret();
            pret.setMontantInitial(montant);
            pret.setMontantRembourse(BigDecimal.ZERO);
            pret.setMontantRestant(montant);
            pret.setStatutPret(StatutPret.EN_COURS);
            pret.setIdPreteur(idPreteur);
            pret.setIdEmprunteur(idEmprunteur);

            session.save(pret);

            TransactionCaisse mouvementPreteur = new TransactionCaisse();
            mouvementPreteur.setMontant(montant);
            mouvementPreteur.setTypeTransaction(TypeTransaction.PRET_ACCORDER);
            mouvementPreteur.setDescription("Prêt accordé");
            mouvementPreteur.setIdCaisse(caissePreteur.getIdCaisse());
            mouvementPreteur.setIdPret(pret.getIdPret());

            session.save(mouvementPreteur);

            TransactionCaisse mouvementEmprunteur = new TransactionCaisse();
            mouvementEmprunteur.setMontant(montant);
            mouvementEmprunteur.setTypeTransaction(TypeTransaction.PRET_RECU);
            mouvementEmprunteur.setDescription("Prêt reçu");
            mouvementEmprunteur.setIdCaisse(caisseEmprunteur.getIdCaisse());
            mouvementEmprunteur.setIdPret(pret.getIdPret());

            session.save(mouvementEmprunteur);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                "Erreur lors de l'accord du prêt : " + e.getMessage(), e
            );
        }
    }
}

}
