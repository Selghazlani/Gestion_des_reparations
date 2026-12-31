
package ma.emsi.reparation;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.gestioncaisseprets.dao.CaisseDao;
import ma.emsi.reparation.gestioncaisseprets.dao.PretDao;
import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.service.CaisseService;
import ma.emsi.reparation.gestioncaisseprets.service.ConsultationService;
import ma.emsi.reparation.gestioncaisseprets.service.PretService;
import ma.emsi.reparation.gestioncaisseprets.service.RemboursementService;
import ma.emsi.reparation.util.HibernateUtil;

public class TestModule {

	public static void main(String[] args) {

		try {
			CaisseDao caisseDao = new CaisseDao();

			// Préparer les caisses de test
			for (Long id : List.of(1L, 2L)) {

				Caisse caisse = caisseDao.trouverParReparateurId(id);

				if (caisse == null) {
					caisse = new Caisse();
					caisse.setIdReparateur(id);
					caisse.setSoldeActuel(BigDecimal.ZERO);

					caisseDao.enregistrer(caisse);
				}
			}

			CaisseService caisseService = new CaisseService();

			// 1. Ajouter les recettes
			caisseService.ajouterRecette(
					1L, new BigDecimal("1000.00"), "Recette de test"
					);

			caisseService.ajouterRecette(
					2L, new BigDecimal("300.00"), "Recette de test"
					);

			// 2. Accorder un prêt de 400 DH
			PretService pretService = new PretService();

			pretService.accorderPret(
					1L, 2L, new BigDecimal("400.00")
					);

			// Récupérer le prêt créé
			PretDao pretDao = new PretDao();
			List<Pret> prets = pretDao.trouverPretsAccordes(1L);

			Pret pret = prets.get(prets.size() - 1);

			// 3. Rembourser 150 DH
			RemboursementService remboursementService =
					new RemboursementService();

			remboursementService.rembourser(
			        pret.getIdPret(),
			        2L,
			        new BigDecimal("150.00")
			);

			// 4. Afficher les résultats
			ConsultationService consultation =
					new ConsultationService();

			System.out.println("=== RESULTATS DU TEST ===");

			System.out.println(
					"Solde réparateur 1 : "
							+ consultation.consulterSolde(1L) + " DH"
					);

			System.out.println(
					"Solde réparateur 2 : "
							+ consultation.consulterSolde(2L) + " DH"
					);

			Pret pretActualise = pretDao.trouverParId(pret.getIdPret());

			System.out.println(
					"Montant remboursé : "
							+ pretActualise.getMontantRembourse() + " DH"
					);

			System.out.println(
					"Dette restante : "
							+ pretActualise.getMontantRestant() + " DH"
					);

			System.out.println(
					"Statut : " + pretActualise.getStatutPret()
					);

			// TEST : prêt avec solde insuffisant

			System.out.println("\n=== TEST SOLDE INSUFFISANT ===");

			BigDecimal soldeAvant1 = consultation.consulterSolde(1L);
			BigDecimal soldeAvant2 = consultation.consulterSolde(2L);

			try {
				pretService.accorderPret(
						1L, 2L, new BigDecimal("100000.00")
						);

				System.out.println("ERREUR : le prêt aurait dû être refusé.");

			} catch (RuntimeException e) {
				System.out.println("Prêt refusé : " + e.getMessage());

				if (e.getCause() != null) {
				    System.out.println("Détail : " + e.getCause().getMessage());
				}
			}

			BigDecimal soldeApres1 = consultation.consulterSolde(1L);
			BigDecimal soldeApres2 = consultation.consulterSolde(2L);

			System.out.println("Solde réparateur 1 avant : " + soldeAvant1);
			System.out.println("Solde réparateur 1 après : " + soldeApres1);

			System.out.println("Solde réparateur 2 avant : " + soldeAvant2);
			System.out.println("Solde réparateur 2 après : " + soldeApres2);

		} catch (Exception e) {
			e.printStackTrace();

		} finally {
			HibernateUtil.shutdown();
		}
	}
}
