
package ma.emsi.reparation;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.gestioncaisseprets.dao.PretDao;
import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.entity.StatutPret;
import ma.emsi.reparation.gestioncaisseprets.service.CaisseService;
import ma.emsi.reparation.gestioncaisseprets.service.ConsultationService;
import ma.emsi.reparation.gestioncaisseprets.service.PretService;
import ma.emsi.reparation.gestioncaisseprets.service.RemboursementService;
import ma.emsi.reparation.util.HibernateUtil;

public class TestErreurs {

    public static void main(String[] args) {

        try {

            PretDao pretDao = new PretDao();

            RemboursementService remboursementService =
                    new RemboursementService();

            ConsultationService consultation =
                    new ConsultationService();

            CaisseService caisseService =
                    new CaisseService();

            // =========================================
            // TEST 1 : REMBOURSEMENT EXCESSIF
            // =========================================

            System.out.println(
                "\n=== TEST REMBOURSEMENT EXCESSIF ==="
            );

            List<Pret> prets =
                    pretDao.trouverPretsAccordes(1L);

            if (prets.isEmpty()) {

                System.out.println("Aucun prêt trouvé.");

            } else {

                // Récupérer le dernier prêt
                Pret pret = prets.get(prets.size() - 1);

                System.out.println("Dette restante : "
                        + pret.getMontantRestant() + " DH");

                try {

                	remboursementService.rembourser(
                		    pret.getIdPret(),
                		    pret.getIdEmprunteur(),
                		    pret.getMontantRestant().add(
                		        new BigDecimal("100.00")
                		    )
                		);

                    System.out.println(
                        "ERREUR : remboursement accepté."
                    );

                } catch (RuntimeException e) {

                    System.out.println(
                        "Remboursement refusé : " + e.getMessage()
                    );
                }

                // =========================================
                // TEST 2 : REMBOURSEMENT COMPLET
                // =========================================

                System.out.println(
                    "\n=== TEST REMBOURSEMENT COMPLET ==="
                );

                Pret pretAvant =
                        pretDao.trouverParId(pret.getIdPret());

                if (pretAvant.getStatutPret() == StatutPret.EN_COURS
                        && pretAvant.getMontantRestant()
                            .compareTo(BigDecimal.ZERO) > 0) {

                	remboursementService.rembourser(
                		    pretAvant.getIdPret(),
                		    pretAvant.getIdEmprunteur(),
                		    pretAvant.getMontantRestant()
                		);

                    System.out.println(
                        "Remboursement complet effectué."
                    );

                } else {

                    System.out.println(
                        "Ce prêt est déjà remboursé."
                    );
                }

                Pret pretApres =
                        pretDao.trouverParId(pret.getIdPret());

                System.out.println("Montant remboursé : "
                        + pretApres.getMontantRembourse());

                System.out.println("Dette restante : "
                        + pretApres.getMontantRestant());

                System.out.println("Statut : "
                        + pretApres.getStatutPret());
            }

            // =========================================
            // TEST 3 : PRÊT À SOI-MÊME
            // =========================================

            System.out.println(
                "\n=== TEST PRÊT À SOI-MÊME ==="
            );

            try {

                new PretService().accorderPret(
                    1L,
                    1L,
                    new BigDecimal("100.00")
                );

                System.out.println(
                    "ERREUR : prêt accepté."
                );

            } catch (RuntimeException e) {

                System.out.println(
                    "Prêt refusé : " + e.getMessage()
                );
            }

            // =========================================
            // TEST 4 : DÉPENSE AVEC SOLDE INSUFFISANT
            // =========================================

            System.out.println(
                "\n=== TEST DEPENSE SOLDE INSUFFISANT ==="
            );

            BigDecimal soldeAvant =
                    consultation.consulterSolde(1L);

            try {

                caisseService.enregistrerDepense(
                    1L,
                    new BigDecimal("100000.00"),
                    "Dépense de test"
                );

                System.out.println(
                    "ERREUR : dépense acceptée."
                );

            } catch (RuntimeException e) {

                System.out.println(
                    "Dépense refusée : " + e.getMessage()
                );
            }

            BigDecimal soldeApres =
                    consultation.consulterSolde(1L);

            System.out.println("Solde avant : "
                    + soldeAvant + " DH");

            System.out.println("Solde après : "
                    + soldeApres + " DH");

            // =========================================
            // TEST 5 : CONSULTATION
            // =========================================

            System.out.println(
                "\n=== TEST CONSULTATION ==="
            );

            // 1. Consulter le solde
            System.out.println("\nSolde du réparateur 1 : "
                    + consultation.consulterSolde(1L) + " DH");

            // 2. Consulter l'historique des transactions
            System.out.println(
                "\nHistorique des transactions :"
            );

            consultation.consulterHistorique(1L).forEach(t ->
                System.out.println(
                    t.getDateTransaction() + " | "
                    + t.getTypeTransaction() + " | "
                    + t.getMontant() + " DH"
                )
            );

            // 3. Consulter les prêts accordés
            System.out.println("\nPrêts accordés :");

            consultation.consulterPretsAccordes(1L).forEach(p ->
                System.out.println(
                    "Prêt n°" + p.getIdPret()
                    + " | Emprunteur : " + p.getIdEmprunteur()
                    + " | Montant restant : "
                    + p.getMontantRestant() + " DH"
                )
            );

            // 4. Consulter les prêts reçus
            System.out.println("\nPrêts reçus :");

            consultation.consulterPretsRecus(1L).forEach(p ->
                System.out.println(
                    "Prêt n°" + p.getIdPret()
                    + " | Prêteur : " + p.getIdPreteur()
                    + " | Montant restant : "
                    + p.getMontantRestant() + " DH"
                )
            );

            // 5. Consulter les prêts en cours
            System.out.println("\nPrêts en cours :");

            consultation.consulterTousLesPrets(1L).forEach(p ->
                System.out.println(
                    "Prêt n°" + p.getIdPret()
                    + " | Dette restante : "
                    + p.getMontantRestant() + " DH"
                    + " | Statut : " + p.getStatutPret()
                )
            );

            // 6. Consulter les remboursements du dernier prêt
            System.out.println("\nHistorique des remboursements :");

            if (!prets.isEmpty()) {

                Pret dernierPret =
                        pretDao.trouverParId(
                            prets.get(prets.size() - 1).getIdPret()
                        );

                consultation.consulterRemboursements(
                    dernierPret.getIdPret()
                ).forEach(r ->
                    System.out.println(
                        r.getDateRemboursement() + " | "
                        + r.getMontantRembourse() + " DH"
                    )
                );
            }

            // 7. Consulter toutes les caisses (propriétaire)
            System.out.println("\nToutes les caisses :");

            consultation.consulterToutesLesCaisses().forEach(c ->
                System.out.println(
                    "Caisse n°" + c.getIdCaisse()
                    + " | Réparateur : " + c.getIdReparateur()
                    + " | Solde : " + c.getSoldeActuel() + " DH"
                )
            );

        } catch (Exception e) {

            e.printStackTrace();

        } finally {

            HibernateUtil.shutdown();
        }
    }
}
