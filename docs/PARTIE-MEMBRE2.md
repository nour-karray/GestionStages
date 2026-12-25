# Partie membre 2 : API REST, DTO et interface CSR

## Contenu

| Paquetage ou dossier | Rôle |
|---|---|
| `rest` | 12 contrôleurs REST et `GestionErreursRest` (exceptions vers codes HTTP) |
| `dto` | Records d'entrée (`...Requete`, validés) et de sortie (`...Dto`) |
| `securite` | Rôles, utilisateur en session, `SessionInterceptor` |
| `service` | `AuthentificationService` (connexion), ajouté car aucun service ne la couvrait |
| `config` | `WebConfig`, `InitialisationAdmin`, `DonneesDemo` (profil `demo`) |
| `resources/static/app` | Interface CSR : HTML, CSS et modules JavaScript |
| `ApiRestTest` | 15 tests de l'API, du contrôleur à la base H2 |

## Essayer

Avec Docker, dans `.env`, ajouter `SPRING_PROFILES_ACTIVE=demo`, puis `docker compose up --build`.
En local, avec MySQL démarré :

```powershell
$env:SPRING_PROFILES_ACTIVE = "demo"
mvn spring-boot:run
```

Interface : http://localhost:8080/app. Comptes fictifs, mot de passe `Demo2026!` :
`admin@demo.tn`, `ahmed.trabelsi@demo.tn` (enseignant), `sami.benali@demo.tn` (étudiant).

Sans le profil `demo`, définir `ADMIN_EMAIL` et `ADMIN_PASSWORD` avant le premier démarrage :
le compte administrateur est alors créé, et il crée les autres comptes depuis l'interface.

## Choix de conception

- **CSR en JavaScript sans framework.** La page unique appelle l'API avec `fetch` et construit l'affichage
  dans le navigateur. Elle est servie par Spring Boot, donc même origine : ni CORS, ni serveur Node, ni
  changement du Dockerfile. Un framework comme React aurait apporté des composants tout faits, au prix
  d'une deuxième chaîne de construction.
- **DTO.** Les entités ne sont jamais sérialisées : le hash du mot de passe ne sort pas, et les relations
  bidirectionnelles (Stage, Etudiant) ne créent pas de boucle JSON.
- **Contrôleurs sans règle métier.** Ils convertissent et délèguent aux interfaces de service du membre 3.
- **Session HTTP.** L'identifiant de l'acteur vient de la session, jamais du JSON reçu. Les pages Thymeleaf
  peuvent partager cette session avec l'attribut `UtilisateurConnecte.CLE_SESSION`.
- **Droits à deux niveaux.** `@RolesAutorises` contrôle le rôle ; `ControleAcces` (service) contrôle le lien
  avec le stage.
- **Affichage sûr.** Les données sont insérées comme texte, jamais avec `innerHTML`.

## Points d'accès

A = administrateur, P = enseignant, E = étudiant. Les listes acceptent `page` et `taille` (100 au maximum).

| Méthode et adresse | Rôle | Effet |
|---|---|---|
| POST `/api/auth/connexion`, POST `/api/auth/deconnexion` | tous | Ouvrir, fermer la session |
| GET `/api/auth/moi` | A P E | Utilisateur connecté |
| GET, POST `/api/etudiants` | A | Lister (`mc`, `specialite`, `niveau`), créer |
| GET, PUT, DELETE `/api/etudiants/{id}` | A | Consulter, modifier, supprimer |
| PATCH `/api/etudiants/{id}/desactivation` | A | Désactiver le compte |
| Idem `/api/enseignants` | A | Filtres `mc`, `departement`, `actifs` |
| Idem `/api/entreprises` (sans désactivation) | A | Filtres `mc`, `secteur` |
| GET, POST `/api/stages` | A | Lister (`mc` et `critere`, `statut`, `type`, `sansEncadrant`), créer |
| PUT `/api/stages/{id}` | A | Modifier |
| PUT `/api/stages/{id}/encadrant` | A | Affecter ou remplacer l'encadrant |
| PATCH `/api/stages/{id}/statut` | A | Démarrer, terminer, annuler |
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

## Pour les autres membres

- **Membre 1 (Thymeleaf).** L'adresse `/` est libre et l'intercepteur ne concerne que `/api/**` : les pages MVC
  doivent contrôler la session elles-mêmes. `AuthentificationService` peut servir à leur formulaire de connexion.
  `GestionErreursRest` ne traite que les contrôleurs du paquetage `rest`.
- **Membre 3.** Aucun service, repository ni entité existant n'a été modifié. Il manque une méthode de
  réactivation d'un compte et une modification du mot de passe ; l'API ne les propose donc pas.

## Limites

- Un seul filtre de liste à la fois, comme dans les services.
- Les livrables sont des liens ou des descriptions : aucun fichier n'est envoyé au serveur.
- Pas de blocage après plusieurs échecs de connexion. En production, HTTPS est nécessaire.

Diagrammes : [paquetages](diagramme-paquetages-rest.puml), [séquence CSR](diagramme-sequence-csr.puml).
