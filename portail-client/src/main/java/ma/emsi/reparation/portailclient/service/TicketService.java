package ma.emsi.reparation.portailclient.service;

import ma.emsi.reparation.portailclient.dao.TicketDao;
import ma.emsi.reparation.portailclient.entity.Appareil;
import ma.emsi.reparation.portailclient.entity.Client;
import ma.emsi.reparation.portailclient.entity.StatutAppareil;
import ma.emsi.reparation.portailclient.entity.Ticket;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/** Portail client : recherche d'un ticket par son code, sans authentification, en lecture seule. */
public class TicketService {

    private static final Pattern FORMAT_CODE = Pattern.compile("^REP-[A-Z0-9]{6}$");

    private final TicketDao ticketDao = new TicketDao();

    /** Cherche un ticket. Le format du code est vérifié AVANT toute requête. */
    public TicketDto rechercherParCode(String saisie) throws CodeInvalideException, TicketIntrouvableException {
        String code = validerCode(saisie);
        Ticket ticket = ticketDao.trouverParCode(code)
                .orElseThrow(() -> new TicketIntrouvableException(code));
        return versDto(ticket);
    }

    /** Retire les espaces, passe en majuscules, vérifie le format. Retourne le code nettoyé. */
    public String validerCode(String saisie) throws CodeInvalideException {
        if (saisie == null || saisie.isBlank()) {
            throw new CodeInvalideException("Veuillez saisir un code de suivi.");
        }
        String code = saisie.strip().toUpperCase(Locale.ROOT);
        if (!FORMAT_CODE.matcher(code).matches()) {
            throw new CodeInvalideException("Code invalide. Il doit ressembler à REP-A1B2C3 "
                    + "(REP- suivi de 6 lettres majuscules ou chiffres).");
        }
        return code;
    }

    /** Coût total = somme des coûts des appareils. */
    public BigDecimal calculerCoutTotal(List<Appareil> appareils) {
        return appareils.stream()
                .map(Appareil::getCout)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Reste à payer = coût total - avance, mais jamais en dessous de 0. */
    public BigDecimal calculerResteAPayer(BigDecimal coutTotal, BigDecimal avance) {
        return coutTotal.subtract(avance).max(BigDecimal.ZERO);
    }

    private TicketDto versDto(Ticket ticket) {
        List<AppareilDto> appareils = ticket.getAppareils().stream()
                .map(a -> new AppareilDto(a.getType(), a.getMarque(), a.getModele(), a.getProbleme(),
                        libelleStatut(a.getStatut()), a.getCout()))
                .toList();

        BigDecimal coutTotal = calculerCoutTotal(ticket.getAppareils());
        BigDecimal avance = ticket.getAvance() == null ? BigDecimal.ZERO : ticket.getAvance();
        Client client = ticket.getClient();

        return new TicketDto(ticket.getCodeSuivi(), client.getPrenom() + " " + client.getNom(),
                ticket.getDateCreation(), appareils,
                coutTotal, avance, calculerResteAPayer(coutTotal, avance));
    }

    private String libelleStatut(StatutAppareil statut) {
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
