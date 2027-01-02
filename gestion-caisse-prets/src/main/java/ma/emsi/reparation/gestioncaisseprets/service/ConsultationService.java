
package ma.emsi.reparation.gestioncaisseprets.service;

import java.math.BigDecimal;
import java.util.List;

import ma.emsi.reparation.gestioncaisseprets.dao.CaisseDao;
import ma.emsi.reparation.gestioncaisseprets.dao.PretDao;
import ma.emsi.reparation.gestioncaisseprets.dao.RemboursementPretDao;
import ma.emsi.reparation.gestioncaisseprets.dao.TransactionCaisseDao;
import ma.emsi.reparation.gestioncaisseprets.entity.Caisse;
import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.entity.RemboursementPret;
import ma.emsi.reparation.gestioncaisseprets.entity.TransactionCaisse;

public class ConsultationService {

	private final CaisseDao caisseDao = new CaisseDao();
	private final TransactionCaisseDao transactionDao =
			new TransactionCaisseDao();
	private final PretDao pretDao = new PretDao();
	private final RemboursementPretDao remboursementDao =
			new RemboursementPretDao();

	// Consulter le solde actuel
	public BigDecimal consulterSolde(Long idReparateur) {

		Caisse caisse = caisseDao.trouverParReparateurId(idReparateur);

		if (caisse == null) {
			throw new IllegalArgumentException("Caisse introuvable.");
		}

		return caisse.getSoldeActuel();
	}

	// Consulter l'historique des transactions
	public List<TransactionCaisse> consulterHistorique(Long idReparateur) {

		Caisse caisse = caisseDao.trouverParReparateurId(idReparateur);

		if (caisse == null) {
			throw new IllegalArgumentException("Caisse introuvable.");
		}

		return transactionDao.trouverParCaisseId(caisse.getIdCaisse());
	}

	// Consulter les prêts accordés
	public List<Pret> consulterPretsAccordes(Long idReparateur) {
		return pretDao.trouverPretsAccordes(idReparateur);
	}

	// Consulter les prêts reçus
	public List<Pret> consulterPretsRecus(Long idReparateur) {
		return pretDao.trouverPretsRecus(idReparateur);
	}

	// Consulter les prêts encore en cours
	public List<Pret> consulterTousLesPrets(Long idReparateur) {
		return pretDao.trouverTousLesPrets(idReparateur);
	}
	

	// Consulter l'historique des remboursements d'un prêt
	public List<RemboursementPret> consulterRemboursements(Long idPret) {
		return remboursementDao.trouverParPretId(idPret);
	}
	// Consultation globale réservée au propriétaire
	public List<Caisse> consulterToutesLesCaisses() {
		return caisseDao.trouverToutesLesCaisses();
	}
}
