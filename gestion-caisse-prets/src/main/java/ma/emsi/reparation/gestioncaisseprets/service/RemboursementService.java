
package ma.emsi.reparation.gestioncaisseprets.service;

import java.math.BigDecimal;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.entity.RemboursementPret;
import ma.emsi.reparation.gestioncaisseprets.entity.StatutPret;
import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;
import ma.emsi.reparation.gestioncaisseprets.entity.TypeTransaction;
import ma.emsi.reparation.util.HibernateUtil;
import java.util.List;
import ma.emsi.reparation.gestioncaisseprets.dao.RemboursementPretDao;

public class RemboursementService {


public void rembourser(Long idPret, BigDecimal montant) {

    if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException(
            "Le montant du remboursement doit être positif."
        );
    }

    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

        Transaction transaction = session.beginTransaction();

        try {
            Pret pret = session.get(Pret.class, idPret);

            if (pret == null) {
                throw new IllegalArgumentException("Prêt introuvable.");
            }

            if (pret.getStatutPret() != StatutPret.EN_COURS) {
                throw new IllegalArgumentException(
                    "Ce prêt n'est plus en cours."
                );
            }

            if (montant.compareTo(pret.getMontantRestant()) > 0) {
                throw new IllegalArgumentException(
                    "Le remboursement dépasse la dette restante."
                );
            }

            Caisse caisseEmprunteur = session.createQuery(
                    "FROM Caisse c WHERE c.idReparateur = :id",
                    Caisse.class)
                    .setParameter("id", pret.getIdEmprunteur())
                    .uniqueResult();

            Caisse caissePreteur = session.createQuery(
                    "FROM Caisse c WHERE c.idReparateur = :id",
                    Caisse.class)
                    .setParameter("id", pret.getIdPreteur())
                    .uniqueResult();

            if (caisseEmprunteur == null || caissePreteur == null) {
                throw new IllegalArgumentException(
                    "Une des caisses est introuvable."
                );
            }

            if (caisseEmprunteur.getSoldeActuel().compareTo(montant) < 0) {
                throw new IllegalArgumentException(
                    "Solde insuffisant pour effectuer le remboursement."
                );
            }

            caisseEmprunteur.setSoldeActuel(
                caisseEmprunteur.getSoldeActuel().subtract(montant)
            );

            caissePreteur.setSoldeActuel(
                caissePreteur.getSoldeActuel().add(montant)
            );

            BigDecimal nouveauMontantRembourse =
                pret.getMontantRembourse().add(montant);

            BigDecimal nouveauMontantRestant =
                pret.getMontantRestant().subtract(montant);

            pret.setMontantRembourse(nouveauMontantRembourse);
            pret.setMontantRestant(nouveauMontantRestant);

            if (nouveauMontantRestant.compareTo(BigDecimal.ZERO) == 0) {
                pret.setStatutPret(StatutPret.REMBOURSE);
            }

            RemboursementPret remboursement = new RemboursementPret();
            remboursement.setMontantRembourse(montant);
            remboursement.setIdPret(idPret);

            session.save(remboursement);

            TransactionCaisse mouvementEmprunteur = new TransactionCaisse();
            mouvementEmprunteur.setMontant(montant);
            mouvementEmprunteur.setTypeTransaction(
                TypeTransaction.REMBOURSEMENT_VERSE
            );
            mouvementEmprunteur.setDescription("Remboursement versé");
            mouvementEmprunteur.setIdCaisse(caisseEmprunteur.getIdCaisse());
            mouvementEmprunteur.setIdPret(idPret);

            session.save(mouvementEmprunteur);

            TransactionCaisse mouvementPreteur = new TransactionCaisse();
            mouvementPreteur.setMontant(montant);
            mouvementPreteur.setTypeTransaction(
                TypeTransaction.REMBOURSEMENT_RECU
            );
            mouvementPreteur.setDescription("Remboursement reçu");
            mouvementPreteur.setIdCaisse(caissePreteur.getIdCaisse());
            mouvementPreteur.setIdPret(idPret);

            session.save(mouvementPreteur);

            transaction.commit();

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                "Erreur lors du remboursement : " + e.getMessage(), e
            );
        }
    }
}
public List<RemboursementPret> consulterHistorique(Long idPret) {
    RemboursementPretDao dao = new RemboursementPretDao();
    return dao.trouverParPretId(idPret);
}

}
