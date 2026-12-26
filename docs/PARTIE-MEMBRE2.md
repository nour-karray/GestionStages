# Partie membre 2 : API REST, DTO et interface CSR

## Contenu

| Paquetage ou dossier | Rôle |
|---|---|
| `rest` | 14 contrôleurs REST et `GestionErreursRest` (exceptions vers codes HTTP) |
| `dto` | Records d'entrée (`...Requete`, validés) et de sortie (`...Dto`) |
| `securite` | Rôles, utilisateur en session, `SessionInterceptor` |
| `service` | `AuthentificationService` (connexion) et `ProfilService`, ajoutés car aucun service ne les couvrait |
| `config` | `WebConfig`, `InitialisationAdmin`, `DonneesDemo` (profil `demo`) |
| `frontend` | Interface CSR en React + Vite |
| `ApiRestTest` | 21 tests de l'API, du contrôleur à la base H2 |

## Essayer

Avec Docker, dans `.env`, ajouter `SPRING_PROFILES_ACTIVE=demo`, puis `docker compose up --build`.
En local, avec MySQL démarré (adapter le port : il figure sous `[mysqld]` dans `my.ini`) :

```powershell
npm --prefix frontend ci
npm --prefix frontend run build
$env:DB_URL = "jdbc:mysql://localhost:3308/gestion_stages?createDatabaseIfNotExist=true&serverTimezone=Africa%2FTunis"
$env:SPRING_PROFILES_ACTIVE = "demo"
mvn spring-boot:run
```

Pour modifier l'interface avec rechargement immédiat, laisser Spring Boot tourner et lancer, dans un
second terminal, `npm --prefix frontend run dev`, puis ouvrir http://localhost:5173/app/.

Interface : http://localhost:8080/app. Comptes fictifs, mot de passe `0000` :
`admin@gmail.com`, `enseignant@gmail.com` (enseignant), `etudiant@gmail.com` (étudiant).

Sans le profil `demo`, définir `ADMIN_EMAIL` et `ADMIN_PASSWORD` avant le premier démarrage :
le compte administrateur est alors créé, et il crée les autres comptes depuis l'interface.

## Choix de conception

- **CSR en React + Vite.** L'écran est découpé en composants qui gèrent leur propre état (architecture CBA du
  cours) et il est construit dans le navigateur à partir du JSON de l'API.
- **Une seule origine, sans CORS.** En développement, le proxy de Vite transmet `/api` à Spring Boot. En
  production, `npm run build` place les fichiers dans `static/app` et Spring Boot les sert dans le même jar.
- **Aucune donnée en dur dans React.** Les données viennent de la base et les listes de valeurs des énumérations
  Java, par `/api/referentiels`. Les libellés sont dans `messages.properties`.
- **HashRouter.** Les adresses sont de la forme `/app/#/stages/3` : le serveur n'a qu'une page à fournir.
- **DTO.** Les entités ne sont jamais sérialisées : le hash du mot de passe ne sort pas, et les relations
  bidirectionnelles (Stage, Etudiant) ne créent pas de boucle JSON.
- **Contrôleurs sans règle métier.** Ils convertissent et délèguent aux interfaces de service du membre 3.
- **Session HTTP.** L'identifiant de l'acteur vient de la session, jamais du JSON reçu. Les pages Thymeleaf
  peuvent partager cette session avec l'attribut `UtilisateurConnecte.CLE_SESSION`.
- **Droits à deux niveaux.** `@RolesAutorises` contrôle le rôle ; `ControleAcces` (service) contrôle le lien
  avec le stage.
- **Profil.** L'utilisateur modifie son nom, son email, son téléphone ou sa fonction, et son mot de passe. Le matricule,
  la spécialité, le niveau, le grade et le département restent réservés à l'administrateur.
- **Affichage sûr.** React insère les données comme texte ; `dangerouslySetInnerHTML` n'est pas utilisé.

## Lien avec le cours

| Cours | Notion | Où la voir dans cette partie |
|---|---|---|
| 01 Maven | Arborescence standard, `mvn clean test` | `src/main/java`, `src/main/resources`, `src/test/java` |
| 02 Spring | Spring MVC et support REST, starters | Paquetage `rest`, `spring-boot-starter-web` (JSON avec Jackson) |
| 03 IoC | Injection par constructeur avec `@Autowired` | Tous les contrôleurs, `SessionInterceptor` |
| 03 IoC | Stéréotypes `@RestController`, `@Service`, `@Component` | `rest`, `AuthentificationServiceImpl`, `SessionInterceptor` |
| 03 IoC | `@Configuration`, sous-paquetages de la classe principale | `WebConfig` ; aucun `@ComponentScan` nécessaire |
| 04 Architectures | Multi-couches : contrôleurs, services, repositories | `rest` appelle les interfaces de `service`, jamais un repository |
| 04 Architectures | Logique métier séparée de la présentation | Contrôleurs et React n'appliquent aucune règle : le service décide |
| 04 Architectures | CBA (React) | `frontend/src/composants` et `pages` |
| 05 Persistance | Repository Spring Data, `@Transactional` | `AuthentificationServiceImpl` avec `UtilisateurRepository` |

Les cours fournis citent REST sans le détailler : DTO, codes HTTP et gestion des erreurs suivent les usages de
Spring MVC. Les DTO sont des `record` Java : des classes immuables dont le constructeur et les accesseurs sont générés.

## Organisation de `frontend/src`

| Dossier | Rôle |
|---|---|
| `api/api.js` | Tous les appels HTTP (`fetch`) et la traduction des erreurs |
| `contextes` | Utilisateur connecté et messages, partagés avec `useContext` |
| `hooks/useChargement.js` | Chargement et rechargement de données (`useEffect`, `useState`) |
| `composants` | Boutons, formulaires, fenêtres, liste paginée, menu |
| `pages` | Un composant par écran ; `pages/stage` contient les sections du détail d'un stage |

## Points d'accès

A = administrateur, P = enseignant, E = étudiant. Les listes acceptent `page` et `taille` (100 au maximum).

| Méthode et adresse | Rôle | Effet |
|---|---|---|
| POST `/api/auth/connexion`, POST `/api/auth/deconnexion` | tous | Ouvrir, fermer la session |
| GET `/api/auth/moi` | A P E | Utilisateur connecté |
| GET, PUT `/api/profil` | A P E | Consulter, modifier son propre profil |
| PUT `/api/profil/mot-de-passe` | A P E | Changer son mot de passe (l'actuel est exigé) |
| GET, POST `/api/etudiants` | A | Lister (`mc`, `specialite`, `niveau`), créer |
| GET, PUT, DELETE `/api/etudiants/{id}` | A | Consulter, modifier, supprimer |
| PATCH `/api/etudiants/{id}/desactivation` | A | Désactiver le compte |
| Idem `/api/enseignants` | A | Filtres `mc`, `departement`, `actifs` |
| Idem `/api/entreprises` (sans désactivation) | A | Filtres `mc`, `secteur` |
| GET, POST `/api/stages` | A | Lister (`mc` et `critere`, `statut`, `type`, `sansEncadrant`, `entrepriseId`, `enseignantId`), créer |
| PUT `/api/stages/{id}` | A | Modifier |
| POST `/api/stages/{id}/encadrant` ; PUT | A | Affecter l'encadrant ; le remplacer |
| POST `/api/stages/{id}/demarrage`, `/fin`, `/annulation` | A | Démarrer, terminer, annuler |
| GET `/api/stages/{id}`, GET `/api/stages/{id}/progression` | A P E | Détail, pourcentages |
| GET `/api/moi/stages` | P E | Mes stages (`statut`) |
| GET `/api/moi/etudiants`, `/api/moi/reunions`, `/api/moi/observations` | P | Données de l'enseignant |
| GET `/api/stages/{id}/etapes` ; POST | A P E ; P | Lister (`statut`) ; ajouter |
| GET `/api/etapes/{id}` ; PUT | A P E ; P | Consulter ; modifier |
| POST `/api/etapes/{id}/debut`, `/soumission` | E | Commencer, soumettre |
| POST `/api/etapes/{id}/validation`, `/correction` | P | Valider, demander une correction |
| GET `/api/stages/{id}/reunions` ; POST | A P E ; P | Lister (`statut`) ; planifier |
| GET `/api/reunions/{id}` ; PUT | A P E ; P | Consulter ; modifier |
| POST `/api/reunions/{id}/annulation`, `/compte-rendu` | P | Annuler, enregistrer le compte rendu |
| GET `/api/stages/{id}/avancements` ; POST | A P E ; E | Historique ; déclarer |
| GET `/api/stages/{id}/livrables` ; POST | A P E ; E | Lister ; déposer |
| GET `/api/stages/{id}/observations` ; POST | A P E ; P | Lister ; ajouter |
| GET `/api/livrables/{id}`, `/api/observations/{id}` | A P E | Consulter |
| GET `/api/etapes/{id}/livrables`, `/api/etapes/{id}/observations` | A P E | Suivi d'une étape |
| GET `/api/referentiels` | A P E | Statuts, types, rôles et critères avec leurs libellés |
| GET `/api/statistiques` | A | Totaux, répartition par statut et par type |

P et E n'accèdent qu'aux stages qui les concernent.

## Erreurs

Format unique `ErreurDto` : `date`, `statut`, `erreur`, `message`, `chemin`, `champs`.

| Code | Cas |
|---:|---|
| 400 | Champ invalide (détail dans `champs`), JSON illisible, paramètre du mauvais type |
| 401 | Non connecté, identifiants incorrects, compte désactivé |
| 403 | Rôle non autorisé ou stage d'une autre personne |
| 404 | Ressource introuvable |
| 409 | Email ou matricule déjà utilisé, modification concurrente |
| 422 | Règle métier refusée (par exemple démarrer un stage sans encadrant) |

## Tester l'API avec ARC (Advanced REST Client)

Importer `docs/arc/GestionStages-ARC.json` dans ARC : File, Import data, « Postman's data export ». Les 18 requêtes
apparaissent dans Saved ; les envoyer dans l'ordre, sur une base de démonstration neuve. ARC conserve le cookie de
session entre les requêtes, donc la connexion (01, 10, 14) détermine le rôle des suivantes.

| N° | Requête | Code | Ce que cela montre |
|---|---|---:|---|
| 01, 10, 14 | POST `/api/auth/connexion` | 200 | Session de chaque rôle |
| 02 | GET `/api/etudiants` | 200 | Page de DTO, sans mot de passe |
| 03 | POST `/api/entreprises` | 201 | Création |
| 04 | PUT `/api/entreprises/3` | 200 | Modification |
| 05 | DELETE `/api/entreprises/3` | 204 | Suppression |
| 06 | GET `/api/entreprises/3` | 404 | Ressource introuvable |
| 07 | POST `/api/entreprises` sans raison sociale | 400 | Message par champ |
| 08 | POST `/api/stages/3/demarrage` | 422 | Règle métier : encadrant obligatoire |
| 09 | GET `/api/statistiques` | 200 | Tableau de bord |
| 11, 12 | GET `/api/moi/stages`, POST `/api/etapes/2/validation` | 200 | Actions de l'enseignant |
| 13 | GET `/api/etudiants` par un enseignant | 403 | Rôle non autorisé |
| 15, 16 | POST `/api/stages/1/avancements`, GET `/api/stages/1/progression` | 201, 200 | Actions de l'étudiant |
| 17, 18 | POST `/api/auth/deconnexion`, GET `/api/auth/moi` | 204, 401 | Fin de session |

Les requêtes 05 et 17 envoient l'en-tête `Connection: close` : sans lui, ARC attend 60 secondes avant d'afficher une
réponse sans contenu. Le serveur, lui, répond immédiatement.

## Pour les autres membres

- **Membre 1 (Thymeleaf).** L'adresse `/` est libre et l'intercepteur ne concerne que `/api/**` : les pages MVC
  doivent contrôler la session elles-mêmes. `AuthentificationService` peut servir à leur formulaire de connexion.
  `GestionErreursRest` ne traite que les contrôleurs du paquetage `rest`.
- **Membre 3.** Aucun service, repository ni entité existant n'a été modifié. Il manque une méthode de
  réactivation d'un compte ; l'API ne la propose donc pas.

## Limites

- Un seul filtre de liste à la fois, comme dans les services.
- Les livrables sont des liens ou des descriptions : aucun fichier n'est envoyé au serveur.
- Pas de blocage après plusieurs échecs de connexion. En production, HTTPS est nécessaire.

## Diagrammes UML et commentaires

Les sources PlantUML sont dans `docs/`, les images dans `docs/images/`.

### Paquetages

![Paquetages](images/diagramme-paquetages-rest.png)

Le diagramme montre les paquetages et le sens de leurs dépendances. Le navigateur ne parle qu'à `rest`, qui appelle
les interfaces de `service` ; seul `service.impl` connaît `repository`. Ce découpage multi-couches permet de changer
l'interface ou la persistance sans toucher au reste.

### Classes de la couche REST

![Classes REST](images/diagramme-classes-rest.png)

Il y a un contrôleur par ressource, relié à l'interface de son service et non à son implémentation : le couplage
reste faible et Spring injecte l'implémentation. `MonEspaceRestController` regroupe les données de l'utilisateur
connecté. `SessionInterceptor` contrôle la session et le rôle au même endroit, au lieu de répéter ce contrôle partout.

### DTO

![DTO](images/diagramme-dto.png)

Les DTO de sortie et d'entrée sont séparés : un client ne peut pas envoyer un champ réservé au serveur (statut,
identifiant, compte actif) et le mot de passe n'est jamais renvoyé. `ReferenceDto` remplace les entités liées par un
identifiant et un libellé, ce qui évite les boucles JSON.

### Séquence du scénario CSR

![Séquence CSR](images/diagramme-sequence-csr.png)

L'enseignant valide une étape. La page n'est pas rechargée : React envoie la requête, relit le stage puis met à jour
l'écran. Le contrôle du rôle (intercepteur) et celui du lien avec le stage (service) sont distincts, car le second
dépend des données.
