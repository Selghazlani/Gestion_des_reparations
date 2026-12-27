# Conception du module — Gestion boutique & statistiques

## 1. Objectif et périmètre
Piloter l'ensemble d'une boutique de réparation informatique. Le propriétaire doit pouvoir consulter les performances opérationnelles et financières, pour une période sélectionnée, ainsi que la répartition indicative des revenus entre propriétaire et réparateurs. Le module lit les données des autres domaines mais ne crée ni ne modifie leurs entités.

## 2. Acteur et cas d'utilisation
| Cas | Acteur | Précondition | Résultat |
|---|---|---|---|
| Ouvrir tableau de bord | Propriétaire | Session authentifiée et propriétaire de la boutique | Indicateurs de toutes les caisses, tickets et appareils |
| Filtrer par dates | Propriétaire | Dates valides | Rapport recalculé sur la période inclusive |
| Consulter rapport financier | Propriétaire | Rapport disponible | Résultats par réparateur, taux et parts |
| Consulter répartition | Propriétaire | Taux boutique valide | Part du propriétaire et commissions |
| Actualiser | Propriétaire | Base accessible | Nouvel instantané cohérent |

Diagramme de cas d'utilisation : voir `cas-utilisation.puml`.

```mermaid
flowchart LR
   P([Propriétaire])
   subgraph Boutique ["Gestion boutique et statistiques"]
      A([Consulter tableau de bord])
      B([Filtrer par période])
      C([Consulter rapport financier])
      D([Calculer parts financières])
      E([Actualiser données])
      F([Vérifier accès propriétaire])
   end
   P --> A & B & C & E
   A -. include .-> F
   C -. include .-> D & F
   E -. include .-> F
```

## 3. Architecture en couches
| Couche | Responsabilités |
|---|---|
| entity | Boutique, période, rapport, projections statistiques, parts financières et enum StatutAppareil |
| dao | Projections SQL en lecture seule ; connexion et configuration boutique ; mode mémoire pour test |
| service | Contrôle de rôle, calculs et agrégations ; arrondi monétaire avec BigDecimal |
| presentation | Swing JFrame + onglets ; sélection des dates et affichage ; chargement asynchrone |

Diagramme de classes : voir `classes.puml`.

```mermaid
classDiagram
    class Boutique {
        long idBoutique
        String nom
        long idProprietaire
        BigDecimal pourcentageProprietaire
    }
    class StatistiquesReparateur {
        long idReparateur
        BigDecimal recettes
        BigDecimal depenses
        BigDecimal soldeActuel
        long tickets
        BigDecimal resultatNet()
    }
    class RapportBoutique {
        BigDecimal recettes
        BigDecimal depenses
        long tickets
        BigDecimal resultatNet()
    }
    class PartFinanciere {
        BigDecimal baseRepartition
        BigDecimal partProprietaire
        BigDecimal partReparateur
    }
    class StatistiquesService
    class CalculateurParts
    class StatistiquesDao {
        <<interface>>
    }
    class StatistiquesDaoMySQL
    class StatistiquesDaoMemoire
    class BoutiqueDao
    class GestionBoutiqueFrame
    class TableauDeBordPanel
    class RapportFinancierPanel
    class Periode
    class StatutAppareil {
        <<enumeration>>
    }
    RapportBoutique --> "1" Boutique
    RapportBoutique --> "1" Periode
    RapportBoutique *-- "0..*" StatistiquesReparateur
    RapportBoutique *-- "0..*" PartFinanciere
    StatistiquesReparateur --> StatutAppareil
    StatistiquesDao <|.. StatistiquesDaoMySQL
    StatistiquesDao <|.. StatistiquesDaoMemoire
    StatistiquesDaoMySQL --> BoutiqueDao
    StatistiquesService --> StatistiquesDao
    StatistiquesService --> CalculateurParts
    StatistiquesService ..> RapportBoutique
    CalculateurParts ..> PartFinanciere
    GestionBoutiqueFrame --> StatistiquesService
    GestionBoutiqueFrame *-- TableauDeBordPanel
    GestionBoutiqueFrame *-- RapportFinancierPanel
```

## 4. Modèle logique et intégration
- boutique(id_boutique PK, nom, id_proprietaire, pourcentage_proprietaire).
- caisse(idCaisse PK, id_reparateur, soldeActuel, dateCreation) — Soukaina.
- transaction_caisse(idTransaction PK, id_caisse, id_pret, montant, typeTransaction, dateTransaction) — Soukaina.
- ticket(idTicket PK, id_reparateur, id_client, codeSuivi, dateCreation, coutTotal, montantPaye) — Badr.
- appareil(idAppareil PK, id_ticket, statut, ...) — Badr.
- Propriétaire et Réparateur : identifiants fournis par l'authentification, tables à préciser après publication. Pas de FK inventée.
- Le lien boutique–caisses/tickets est une agrégation logique pour une seule boutique. Les modules sources ne permettent pas encore de filtrer par plusieurs boutiques.

Les DAO exécutent les requêtes séparément, groupées par réparateur ; les agrégats sont fusionnés par identifiant. En ne joignant pas tickets, appareils et transactions dans une même requête, un ticket contenant plusieurs appareils ne multiplie pas les montants.

## 5. Règles de gestion et exemple
Période : [début à 00:00, jour suivant la fin à 00:00[.

| Réparateur | Recettes | Dépenses | Net | Part propriétaire 30 % | Commission 70 % |
|---|---:|---:|---:|---:|---:|
| 1 | 1200 | 300 | 900 | 270 | 630 |
| 2 | 2000 | 600 | 1400 | 420 | 980 |
| Total | 3200 | 900 | 2300 | 690 | 1610 |

Toutes les valeurs sont en DH. Le propriétaire fixe le taux de partage en base. Le net positif est choisi comme base de calcul, à confirmer avec l'équipe ; si un net est négatif, aucune part n'est calculée pour ce réparateur. Ce rapport n'est pas une instruction de virement.

Statistiques : nombre de tickets, nombre d'appareils, nombre par statut (EN_COURS, BLOQUE, TERMINE, LIVRE, ANNULE), coûts, payé et restant, recettes, dépenses et solde actuel. Les prêts et remboursements internes ne sont pas intégrés aux recettes/dépenses. Aucun double comptage des avances.

## 6. Séquence principale
Voir `sequence.puml`. Le tableau de bord envoie une période au service ; le service contrôle le rôle et charge les données cohérentes via le DAO ; le calculateur retourne les parts par réparateur ; le service renvoie le rapport ; la vue affiche les indicateurs et tableaux. En cas d'erreur, aucun faux résultat n'est généré et l'écran signale que l'ancien rapport n'a pas été actualisé.

## 7. Tests à réaliser avec l'équipe
- Pourcentage à 0, à 100, invalide ; arrondis à deux décimales, conservation du montant.
- Période inversée ou sans données, statut inconnu, accès réparateur refusé, mauvais propriétaire.
- Tickets à plusieurs appareils : les montants doivent être comptés une seule fois.
- Prêt/remboursement entre deux caisses : résultat net inchangé.
- Tester le mode MySQL avec les schémas finaux, notamment si les noms de champs ou la stratégie de nommage Hibernate changent.
- Vérifier l'ouverture depuis le module authentification avec une session propriétaire et le refus pour un réparateur.

