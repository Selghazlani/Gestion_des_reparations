
package ma.emsi.reparation.gestioncaisseprets.dao;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import ma.emsi.reparation.gestioncaisseprets.entity.Pret;
import ma.emsi.reparation.gestioncaisseprets.entity.StatutPret;
import ma.emsi.reparation.util.HibernateUtil;

public class PretDao {

	// 1. Enregistrer un prêt
	public void enregistrer(Pret pret) {

		Transaction transaction = null;

		try (Session session = HibernateUtil.getSessionFactory().openSession()) {

			transaction = session.beginTransaction();

			session.save(pret);

			transaction.commit();

		} catch (Exception e) {

			if (transaction != null && transaction.isActive()) {
				transaction.rollback();
			}

			throw new RuntimeException("Erreur lors de l'enregistrement du prêt", e);
		}
	}

	// 2. Rechercher un prêt par son ID
	public Pret trouverParId(Long id) {

		try (Session session = HibernateUtil.getSessionFactory().openSession()) {

			return session.get(Pret.class, id);
		}
	}

	// 3. Consulter les prêts accordés par un réparateur
	public List<Pret> trouverPretsAccordes(Long idPreteur) {

		try (Session session = HibernateUtil.getSessionFactory().openSession()) {

			return session.createQuery(
					"FROM Pret p WHERE p.idPreteur = :id",
					Pret.class)
					.setParameter("id", idPreteur)
					.getResultList();
		}
	}

	// 4. Consulter les prêts reçus par un réparateur
	public List<Pret> trouverPretsRecus(Long idEmprunteur) {

		try (Session session = HibernateUtil.getSessionFactory().openSession()) {

			return session.createQuery(
					"FROM Pret p WHERE p.idEmprunteur = :id",
					Pret.class)
					.setParameter("id", idEmprunteur)
					.getResultList();
		}
	}

	// 5. Consulter les prêts 
	public List<Pret> trouverTousLesPrets(Long idReparateur) {
	    try (Session session = HibernateUtil.getSessionFactory().openSession()) {

	        return session.createQuery(
	            "FROM Pret p WHERE p.idPreteur = :id OR p.idEmprunteur = :id",
	            Pret.class)
	            .setParameter("id", idReparateur)
	            .getResultList();
	    }
	}
}
