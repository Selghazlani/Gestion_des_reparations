package ma.emsi.reparation.gestionreparations.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import ma.emsi.reparation.gestionreparations.entity.Appareil;
import ma.emsi.reparation.gestionreparations.entity.Client;
import ma.emsi.reparation.gestionreparations.entity.StatutAppareil;
import ma.emsi.reparation.gestionreparations.entity.Ticket;
import ma.emsi.reparation.gestionreparations.dao.TicketDao;

/**
 * Logique métier de la partie « Tickets de réparation + multi-appareils » :
 * création des tickets, relation 1-N avec les appareils, workflow des statuts.
 * L'interface graphique ne passe que par ce service.
 */
public class TicketService {

    private final TicketDao ticketDao;
    private final GenerateurCodeSuivi generateur;

    /** Utilisation normale : accès MySQL via TicketDao (Hibernate). */
    public TicketService() {
        this(new TicketDao(), new GenerateurCodeSuivi());
    }

    /** Pour les tests : on peut passer un DAO en mémoire et un générateur contrôlé. */
    public TicketService(TicketDao ticketDao, GenerateurCodeSuivi generateur) {
        this.ticketDao = Objects.requireNonNull(ticketDao);
        this.generateur = Objects.requireNonNull(generateur);
    }

    /** Données saisies pour un appareil dans le formulaire. */
    public record SaisieAppareil(String type, String marque, String modele, String numeroSerie,
                                 String typeProbleme, String problemeSignale) {
        Appareil versAppareil() {
            return new Appareil(type, marque, modele, numeroSerie, typeProbleme, problemeSignale);
        }
    }

    /** Crée un ticket avec un ou plusieurs appareils, génère le code de suivi et l'enregistre. */
    public Ticket creerTicket(Client client, Long reparateurId, List<SaisieAppareil> appareils,
                              BigDecimal coutTotal, BigDecimal avance) {
        if (appareils == null || appareils.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un appareil au ticket");
        }
        String code = generateur.genererUnique(ticketDao::existeCodeSuivi);
        Ticket ticket = new Ticket(code, client, reparateurId, LocalDateTime.now(),
                coutTotal, avance == null ? BigDecimal.ZERO : avance);
        for (SaisieAppareil s : appareils) {
            ticket.ajouterAppareil(s.versAppareil());
        }
        return ticketDao.enregistrer(ticket);
    }

    public Ticket ajouterAppareil(String codeSuivi, SaisieAppareil saisie) {
        Ticket t = rechercherParCode(codeSuivi);
        t.ajouterAppareil(saisie.versAppareil());
        return ticketDao.enregistrer(t);
    }

    public Ticket retirerAppareil(String codeSuivi, String appareilId) {
        Ticket t = rechercherParCode(codeSuivi);
        t.retirerAppareil(appareilId);
        return ticketDao.enregistrer(t);
    }

    public Ticket modifierAppareil(String codeSuivi, String appareilId, SaisieAppareil s) {
        Ticket t = rechercherParCode(codeSuivi);
        Appareil a = appareil(t, appareilId);
        boolean doublon = !s.numeroSerie().isBlank() && t.getAppareils().stream()
                .anyMatch(x -> x != a && x.getNumeroSerie().equalsIgnoreCase(s.numeroSerie().trim()));
        if (doublon) {
            throw new IllegalArgumentException("Le n° de série " + s.numeroSerie() + " est déjà dans ce ticket");
        }
        a.modifierInformations(s.type(), s.marque(), s.modele(), s.numeroSerie(), s.typeProbleme(), s.problemeSignale());
        return ticketDao.enregistrer(t);
    }

    /** Met à jour le statut d'un appareil en respectant le workflow. */
    public Ticket changerStatut(String codeSuivi, String appareilId, StatutAppareil nouveau, String commentaire) {
        Ticket t = rechercherParCode(codeSuivi);
        Appareil a = appareil(t, appareilId);
        if (nouveau == StatutAppareil.BLOQUE && (commentaire == null || commentaire.isBlank())) {
            throw new IllegalArgumentException("Indiquez la raison du blocage (ex : attente de pièce)");
        }
        if (nouveau == StatutAppareil.LIVRE && t.calculerMontantRestant().signum() > 0) {
            throw new IllegalStateException("Livraison impossible : il reste " + t.calculerMontantRestant()
                    + " DH à payer. Encaissez d'abord le solde.");
        }
        a.changerStatut(nouveau, commentaire);
        return ticketDao.enregistrer(t);
    }

    public Ticket enregistrerPaiement(String codeSuivi, BigDecimal montant) {
        Ticket t = rechercherParCode(codeSuivi);
        t.enregistrerPaiement(montant);
        return ticketDao.enregistrer(t);
    }

    public Ticket modifierCoutTotal(String codeSuivi, BigDecimal nouveauCout) {
        Ticket t = rechercherParCode(codeSuivi);
        t.definirCoutTotal(nouveauCout);
        return ticketDao.enregistrer(t);
    }

    /** Annule tous les appareils encore annulables du ticket. */
    public Ticket annulerTicket(String codeSuivi, String raison) {
        Ticket t = rechercherParCode(codeSuivi);
        for (Appareil a : t.getAppareils()) {
            if (a.verifierTransition(StatutAppareil.ANNULE)) {
                a.changerStatut(StatutAppareil.ANNULE, raison);
            }
        }
        return ticketDao.enregistrer(t);
    }

    public Ticket rechercherParCode(String codeSuivi) {
        if (codeSuivi == null || codeSuivi.isBlank()) {
            throw new IllegalArgumentException("Code de suivi vide");
        }
        String code = GenerateurCodeSuivi.normaliser(codeSuivi);
        if (!GenerateurCodeSuivi.estValide(code)) {
            throw new IllegalArgumentException("Code de suivi invalide : " + codeSuivi);
        }
        return ticketDao.trouverParCodeSuivi(code)
                .orElseThrow(() -> new IllegalArgumentException("Aucun ticket pour le code " + code));
    }

    /** Tickets dont le réparateur est responsable (« Consulter ses tickets »), filtrables par statut. */
    public List<Ticket> consulterMesTickets(Long reparateurId, StatutAppareil filtre) {
        return ticketDao.trouverParReparateur(reparateurId).stream()
                .filter(t -> filtre == null || t.getAppareils().stream().anyMatch(a -> a.getStatut() == filtre))
                .toList();
    }

    public List<Ticket> listerTous() {
        return ticketDao.trouverTous();
    }

    private static Appareil appareil(Ticket t, String appareilId) {
        return t.trouverAppareil(appareilId)
                .orElseThrow(() -> new IllegalArgumentException("Appareil introuvable dans le ticket " + t.getCodeSuivi()));
    }
}
