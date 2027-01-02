
package ma.emsi.reparation.gestioncaisseprets.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.entity.RemboursementPret;
import ma.emsi.reparation.gestioncaisseprets.entity.StatutPret;
import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;
import ma.emsi.reparation.gestioncaisseprets.entity.TypeTransaction;
import ma.emsi.reparation.util.HibernateUtil;

public class RemboursementService {

    public void rembourser(
            Long idPret,
            Long idReparateurConnecte,
            BigDecimal montant) {

        // 1. Vérification des paramètres
        if (idPret == null) {
            throw new IllegalArgumentException("Prêt non identifié.");
        }

        if (idReparateurConnecte == null) {
            throw new IllegalArgumentException("Réparateur non identifié.");
        }

        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant du remboursement doit être positif.");
        }

        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            transaction = session.beginTransaction();

            // 2. Récupérer le prêt
            Pret pret = session.get(Pret.class, idPret);

            if (pret == null) {
                throw new IllegalArgumentException("Prêt introuvable.");
            }

            // 3. Vérifier que le réparateur connecté est l'emprunteur
            if (!pret.getIdEmprunteur().equals(idReparateurConnecte)) {
                throw new IllegalArgumentException(
                        "Vous ne pouvez rembourser que vos propres emprunts.");
            }

            // 4. Vérifier que le prêt est encore en cours
            if (pret.getStatutPret() != StatutPret.EN_COURS) {
                throw new IllegalArgumentException(
                        "Ce prêt n'est plus en cours.");
            }

            // 5. Vérifier que le montant ne dépasse pas la dette restante
            if (montant.compareTo(pret.getMontantRestant()) > 0) {
                throw new IllegalArgumentException(
                        "Le montant dépasse la dette restante de "
                                + pret.getMontantRestant() + " DH.");
            }

            // 6. Récupérer les caisses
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
                        "Une des caisses concernées est introuvable.");
            }

            // 7. Vérifier le solde de l'emprunteur
            if (caisseEmprunteur.getSoldeActuel().compareTo(montant) < 0) {
                throw new IllegalArgumentException(
                        "Solde insuffisant pour effectuer ce remboursement.");
            }

            // 8. Mettre à jour les deux caisses
            caisseEmprunteur.setSoldeActuel(
                    caisseEmprunteur.getSoldeActuel().subtract(montant));

            caissePreteur.setSoldeActuel(
                    caissePreteur.getSoldeActuel().add(montant));

            // 9. Mettre à jour le prêt
            pret.setMontantRembourse(
                    pret.getMontantRembourse().add(montant));

            pret.setMontantRestant(
                    pret.getMontantRestant().subtract(montant));

            if (pret.getMontantRestant().compareTo(BigDecimal.ZERO) == 0) {
                pret.setStatutPret(StatutPret.REMBOURSE);
            }

            // 10. Enregistrer le remboursement
            RemboursementPret remboursement = new RemboursementPret();

            remboursement.setIdPret(idPret);
            remboursement.setMontantRembourse(montant);
            remboursement.setDateRemboursement(LocalDateTime.now());

            session.persist(remboursement);

            // 11. Enregistrer la sortie d'argent chez l'emprunteur
            TransactionCaisse transactionVersement = new TransactionCaisse();

            transactionVersement.setIdCaisse(caisseEmprunteur.getIdCaisse());
            transactionVersement.setIdPret(idPret);
            transactionVersement.setMontant(montant);
            transactionVersement.setTypeTransaction(
                    TypeTransaction.REMBOURSEMENT_VERSE);
            transactionVersement.setDescription(
                    "Remboursement du prêt #" + idPret);
            transactionVersement.setDateTransaction(LocalDateTime.now());

            session.persist(transactionVersement);

            // 12. Enregistrer l'entrée d'argent chez le prêteur
            TransactionCaisse transactionReception = new TransactionCaisse();

            transactionReception.setIdCaisse(caissePreteur.getIdCaisse());
            transactionReception.setIdPret(idPret);
            transactionReception.setMontant(montant);
            transactionReception.setTypeTransaction(
                    TypeTransaction.REMBOURSEMENT_RECU);
            transactionReception.setDescription(
                    "Remboursement reçu du prêt #" + idPret);
            transactionReception.setDateTransaction(LocalDateTime.now());

            session.persist(transactionReception);

            // 13. Valider toutes les opérations ensemble
            transaction.commit();

            System.out.println("Remboursement effectué avec succès.");

        } catch (Exception e) {

            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
        
    }
    public java.util.List<RemboursementPret> consulterHistorique(Long idPret) {

        if (idPret == null) {
            throw new IllegalArgumentException("Prêt non identifié.");
        }

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM RemboursementPret r WHERE r.idPret = :id "
                    + "ORDER BY r.dateRemboursement DESC",
                    RemboursementPret.class)
                    .setParameter("id", idPret)
                    .getResultList();
        }
    }
}
