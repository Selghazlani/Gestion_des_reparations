package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import dao.TicketDao;
import entity.Appareil;
import entity.Client;
import entity.StatutAppareil;
import entity.Ticket;

/**
 * Logique métier de la partie « Tickets de réparation + multi-appareils » :
 * création des tickets, relation 1-N avec les appareils, workflow des statuts.
 * L'interface graphique ne passe que par ce service.
 */
public class TicketService {

    private final TicketDao ticketDao;
    private final GenerateurCodeSuivi generateur;
    private final EnregistreurRecette caisse;

    /** Accès MySQL, sans caisse branchée. */
    public TicketService() {
        this(EnregistreurRecette.AUCUNE);
    }

    /**
     * Utilisation normale dans le projet complet : accès MySQL + caisse du réparateur.
     * Exemple : new TicketService(new CaisseService()::ajouterRecette)
     */
    public TicketService(EnregistreurRecette caisse) {
        this(new TicketDao(), new GenerateurCodeSuivi(), caisse);
    }

    /** Pour les tests : on peut passer un DAO en mémoire et un générateur contrôlé. */
    public TicketService(TicketDao ticketDao, GenerateurCodeSuivi generateur) {
        this(ticketDao, generateur, EnregistreurRecette.AUCUNE);
    }

    public TicketService(TicketDao ticketDao, GenerateurCodeSuivi generateur, EnregistreurRecette caisse) {
        this.ticketDao = Objects.requireNonNull(ticketDao);
        this.generateur = Objects.requireNonNull(generateur);
        this.caisse = Objects.requireNonNull(caisse);
    }

    /** Données saisies pour un appareil dans le formulaire. */
    public record SaisieAppareil(String type, String marque, String modele, String numeroSerie,
                                 String typeProbleme, String problemeSignale, BigDecimal prix) {
        Appareil versAppareil() {
            return new Appareil(type, marque, modele, numeroSerie, typeProbleme, problemeSignale, prix);
        }
    }

    /** Crée un ticket avec un ou plusieurs appareils, génère le code de suivi et l'enregistre. */
    public Ticket creerTicket(Client client, Long reparateurId, List<SaisieAppareil> appareils,
                              BigDecimal avance) {
        if (appareils == null || appareils.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un appareil au ticket");
        }
        String code = generateur.genererUnique(ticketDao::existeCodeSuivi);
        Ticket ticket = new Ticket(code, client, reparateurId, LocalDateTime.now());
        for (SaisieAppareil s : appareils) {
            ticket.ajouterAppareil(s.versAppareil());   // le coût total se calcule au fur et à mesure
        }
        if (avance != null && avance.signum() > 0) {
            if (avance.compareTo(ticket.getCoutTotal()) > 0) {
                throw new IllegalArgumentException("L'avance (" + avance + " DH) dépasse le coût total ("
                        + ticket.getCoutTotal() + " DH)");
            }
            ticket.enregistrerPaiement(avance);
        }
        Ticket enregistre = ticketDao.enregistrer(ticket);
        // L'avance versée entre dans la caisse du réparateur associé au ticket
        BigDecimal avanceVersee = enregistre.getMontantPaye();
        if (avanceVersee.signum() > 0) {
            try {
                caisse.ajouterRecette(enregistre.getReparateurId(), avanceVersee, "Avance ticket " + code);
            } catch (RuntimeException e) {
                // Opération cohérente : pas de recette en caisse → l'avance n'est pas comptée non plus
                enregistre.annulerPaiement(avanceVersee);
                ticketDao.enregistrer(enregistre);
                throw new IllegalStateException("Ticket " + code + " créé, mais l'avance de " + avanceVersee
                        + " DH n'a pas pu être enregistrée dans la caisse : " + e.getMessage()
                        + ". L'avance n'a pas été comptée, encaissez-la à nouveau.", e);
            }
        }
        return enregistre;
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
        a.modifierInformations(s.type(), s.marque(), s.modele(), s.numeroSerie(), s.typeProbleme(), s.problemeSignale(), s.prix());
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

    /**
     * Encaisse un paiement client : met à jour montantPaye du ticket ET crée une recette
     * dans la caisse du réparateur associé au ticket.
     *
     * Opération cohérente : soit les deux sont enregistrés, soit aucun.
     *   1. le montant est vérifié (positif, pas plus que le reste à payer) ;
     *   2. le ticket est enregistré avec le nouveau montantPaye ;
     *   3. la recette est ajoutée à la caisse ;
     *   4. si la caisse refuse ou échoue, le paiement est retiré du ticket (compensation)
     *      et l'erreur est remontée : rien n'est compté.
     */
    public Ticket enregistrerPaiement(String codeSuivi, BigDecimal montant) {
        Ticket t = rechercherParCode(codeSuivi);
        t.enregistrerPaiement(montant);                       // 1. validation
        Ticket enregistre = ticketDao.enregistrer(t);         // 2. ticket
        try {
            caisse.ajouterRecette(enregistre.getReparateurId(), montant,   // 3. caisse
                    "Paiement ticket " + enregistre.getCodeSuivi());
        } catch (RuntimeException e) {
            enregistre.annulerPaiement(montant);              // 4. compensation
            ticketDao.enregistrer(enregistre);
            throw new IllegalStateException("Paiement non enregistré : la caisse a refusé la recette ("
                    + e.getMessage() + "). Le ticket n'a pas été modifié.", e);
        }
        return enregistre;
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
