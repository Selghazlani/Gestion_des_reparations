package service;

import dao.Appareil;
import dao.Client;
import dao.JpaUtil;
import dao.StatutAppareil;
import dao.Ticket;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import java.util.List;
import java.util.Objects;

/** Implémentation du portail : recherche en lecture seule, un EntityManager par recherche. */
public class GestionSuiviImpl implements IGestionSuivi {

    // join fetch : ticket, client et appareils sont chargés en une requête (pas de LazyInitializationException).
    // left join fetch : un ticket sans appareil reste trouvable.
    private static final String JPQL_TICKET_PAR_CODE =
            "select distinct t from Ticket t "
                    + "join fetch t.client "
                    + "left join fetch t.appareils a "
                    + "where t.codeSuivi = :code "
                    + "order by a.id";

    private final EntityManagerFactory emf;

    /** Ouvre la connexion à la base (peut prendre quelques secondes au premier appel). */
    public GestionSuiviImpl() {
        this(JpaUtil.getEntityManagerFactory());
    }

    public GestionSuiviImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public TicketDTO rechercherParCode(String codeSaisi) throws CodeInvalideException, TicketIntrouvableException {
        // 1. Format vérifié AVANT toute requête.
        String code = ValidateurCode.normaliserEtValider(codeSaisi);

        // 2. EntityManager créé et fermé à chaque recherche. Aucune exception avalée : elles remontent à l'appelant.
        EntityManager em = Objects.requireNonNull(emf, "EntityManagerFactory manquante").createEntityManager();
        try {
            List<Ticket> resultats = em.createQuery(JPQL_TICKET_PAR_CODE, Ticket.class)
                    .setParameter("code", code)
                    .getResultList();
            if (resultats.isEmpty()) {
                throw new TicketIntrouvableException(code);
            }
            return versDto(resultats.get(0));
        } finally {
            em.close();
        }
    }

    private static TicketDTO versDto(Ticket ticket) {
        List<AppareilDTO> appareils = ticket.getAppareils().stream()
                .map(a -> new AppareilDTO(a.getType(), a.getMarque(), a.getModele(), a.getProbleme(),
                        libelle(a.getStatut()), CalculateurCouts.normaliser(a.getCout())))
                .toList();

        CalculateurCouts.Montants montants = CalculateurCouts.calculer(ticket);

        return new TicketDTO(ticket.getCodeSuivi(), nomComplet(ticket.getClient()), ticket.getDateCreation(),
                appareils, montants.coutTotal(), montants.avance(), montants.resteAPayer());
    }

    private static String nomComplet(Client client) {
        if (client == null) {
            return "";
        }
        return (Objects.toString(client.getPrenom(), "") + " " + Objects.toString(client.getNom(), "")).strip();
    }

    // Si l'enum de Badr change de nom ou de valeurs, ce switch ne compile plus : c'est voulu.
    private static String libelle(StatutAppareil statut) {
        if (statut == null) {
            return "Inconnu";
        }
        return switch (statut) {
            case EN_COURS -> "En cours";
            case BLOQUE -> "Bloqué";
            case TERMINE -> "Terminé";
            case LIVRE -> "Livré";
            case ANNULE -> "Annulé";
        };
    }
}
