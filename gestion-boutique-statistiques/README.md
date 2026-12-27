# Module gestion-boutique-statistiques

Contribution indépendante au projet **Gestion des réparations** (EMSI). Le propriétaire consulte les statistiques et les résultats financiers de sa boutique, sans modifier les tickets, caisses ou prêts.

## Structure
```
gestion-boutique-statistiques/
  pom.xml
  README.md
  conception/
  src/main/java/ma/emsi/reparation/gestionboutiquestatistiques/
    entity/        Boutique, projections de rapport et parts financières
    dao/           accès MySQL et données fictives
    service/       agrégation, répartition et contrôle d'accès
    presentation/  interface Java Swing (deux onglets)
  src/main/resources/schema-boutique.sql
  src/test/java/ma/emsi/reparation/gestionboutiquestatistiques/service/
```

## Technologies et compatibilité
- Java 17, Maven, Swing, MySQL 8 (port hôte **3307**, base **gestion_reparation**).
- Coordonnées Maven : `ma.emsi.reparation:gestion-boutique-statistiques:1.0-SNAPSHOT`.
- Noms des tables et champs vérifiés dans les branches `caisse-pret` et `badr/tickets-repear`.
- Les autres modules emploient Hibernate/JPA. Ici, JDBC avec requêtes préparées et projections évite de redéclarer leurs entités, d'ajouter des dépendances circulaires ou d'interférer avec Hibernate. Les couches restent identiques.
- Pas de modification des fichiers racine ni des modules existants. Le parent Maven n'était pas encore présent sur `develop` lors de l'inspection ; le POM fonctionne donc de manière autonome comme celui de Badr. Lorsque le parent sera publié, ajouter son bloc `parent` avec ses coordonnées exactes, et déclarer ce module dans le POM racine.

## Lancer la démonstration
Dans IntelliJ IDEA, ouvrir le `pom.xml` du module en tant que projet Maven, choisir JDK 17, puis exécuter la classe `GestionBoutiqueApp`.

Ou depuis la racine du dépôt :
```powershell
mvn -f gestion-boutique-statistiques/pom.xml test
mvn -f gestion-boutique-statistiques/pom.xml compile exec:java
```

La démonstration utilise des données fictives en mémoire et n'accède à aucune base. Sur le mois courant : 7 tickets, 10 appareils, recettes 3 200 DH, dépenses 900 DH, résultat net 2 300 DH ; avec 30 % pour le propriétaire, 690 DH et 1 610 DH pour les réparateurs.

## Intégration réelle MySQL (après merge)
1. Démarrer le MySQL partagé de l'équipe et initialiser les schémas des modules caisse et réparations. Exécuter `src/main/resources/schema-boutique.sql` dans cette base.
2. Créer la ligne boutique unique avec l'identifiant réel du propriétaire et le pourcentage validé. Aucun compte ni pourcentage de production n'est fourni par défaut.
3. Fournir les variables d'environnement `MYSQL_USER`, `MYSQL_PASSWORD` et éventuellement `DB_URL` (par défaut : `jdbc:mysql://localhost:3307/gestion_reparation`). Utiliser un compte MySQL qui dispose seulement du droit SELECT sur les tables nécessaires à ce module. Si le fichier .env est utilisé par Docker, exporter aussi ses valeurs dans l'environnement Java ; Java ne lit pas le fichier .env automatiquement.
4. Après l'authentification, ouvrir cet écran en transmettant l'identifiant et le rôle issus de la session vérifiée :
```java
GestionBoutiqueApp.ouvrirPourProprietaire(idProprietaireConnecte, "PROPRIETAIRE");
```
Le rôle doit être traduit depuis l'énumération réelle de l'authentification. Ne pas transmettre une valeur saisie dans un formulaire. Le service vérifie le rôle, puis le DAO vérifie que l'identifiant est celui de la boutique. **Ce contrôle suppose que l'appelant fournit une session déjà authentifiée**, et ne remplace pas le module d'authentification. Le mode réel n'est pas accessible via le main de démonstration.

## Règles de calcul (à valider avec l'équipe)
- Recettes et dépenses = mouvements de type RECETTE et DEPENSE dans la période (dateTransaction). Les prêts et remboursements sont exclus : transferts internes, pas du chiffre d'affaires.
- Le solde total des caisses est un instantané actuel, non un solde historique.
- Tickets = tickets créés dans la période ; appareils = appareils rattachés à ces tickets, ventilés par **statut actuel**, pas historique de transitions.
- Coût total et montant payé proviennent des tickets de cette cohorte. Le montant payé peut inclure des paiements postérieurs à la création : il n'est jamais ajouté aux recettes de caisse, pour éviter le double comptage.
- Commission indicative : pour chaque réparateur, net = recettes - dépenses ; base = max(0, net). Part propriétaire = base × pourcentage / 100, arrondie au centime ; commission réparateur = base - part propriétaire. Une perte produit 0 de part. Les pertes restent incluses dans le net global. Si un réparateur perd de l'argent, le total réparti peut être supérieur au net global : aucune distribution réelle n'est effectuée.
- La boutique est unique, car les tables actuelles de caisse/ticket n'ont pas de clé id_boutique. Une version multi-boutiques nécessite une migration décidée par l'équipe.

## Tests
`mvn test` : 8 méthodes de test JUnit (calcul, arrondis, cas limites, autorisation, agrégations, pertes, période vide et invalide).
Le fichier `VerificationAutonome.java` permet aussi de tester hors ligne sans JUnit.
Les tests ne modifient pas la base ; une validation d'intégration sur la base MySQL commune reste à effectuer.

## Git : ta branche, puis pull request
À partir du répertoire local **du dépôt** :
```powershell
git fetch origin
git switch develop
git pull --ff-only origin develop
git switch -c gestion-boutique-statistiques
```
Copier **uniquement** le dossier gestion-boutique-statistiques au même niveau que les autres modules, puis :
```powershell
git status
git add gestion-boutique-statistiques/
git diff --cached --stat
git commit -m "Ajout du module gestion boutique et statistiques"
git push -u origin gestion-boutique-statistiques
```
Créer une Pull Request vers develop sur GitHub. Si la branche existe déjà, la reprendre plutôt que la recréer. Ne jamais forcer un push ni ajouter les fichiers des autres modules ou les secrets de connexion.

