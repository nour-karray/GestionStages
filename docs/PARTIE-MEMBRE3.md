# Partie membre 3 : données, services métier, tests et Docker

## Contenu
- 11 entités, 4 énumérations, 10 repositories (méthodes dérivées, aucune requête manuelle).
- 10 services (`service/`) et leurs implémentations (`service/impl/`), `ControleAcces` pour les droits.
- 4 exceptions métier, `PasswordConfig` (BCrypt).

## Lancer
- Tests unitaires et persistance H2 : `mvn clean test` — 96/96 réussis lors de la validation finale (61 tests existants conservés, 35 tests ajoutés).
- Test de concurrence MySQL : nettoyer localement la session PowerShell (`$env:Path=$env:Path.Replace('"','')`, définir `$env:git` et `$env:DOCKER_HOST`), puis `mvn clean test -Ptests-mysql`.
- En local (MySQL sur le port 3308) : `mvn spring-boot:run`
- Avec Docker : copier `.env.example` en `.env`, puis `docker compose up --build`
  (application sur 8080, MySQL sur 3309).

Il n'y a pas encore de contrôleur ni de page : l'adresse http://localhost:8080 répond 404.

## Pour les membres qui écrivent les contrôleurs
- Injecter les interfaces de service, pas les repositories.
- Les services lèvent `RessourceIntrouvableException`, `DonneeDupliqueeException`,
  `RegleMetierException` et `AccesMetierRefuseException` : à traiter côté web.
- En modification d'un étudiant ou d'un enseignant, un mot de passe vide conserve l'ancien.
- Les identifiants `utilisateurId`, `etudiantId`, `enseignantId` doivent venir de la session,
  jamais d'un champ du formulaire. Les méthodes d'administration (affectation, cycle de vie,
  suppression, statistiques) et les listes par acteur ne contrôlent pas l'appelant.

## Règles métier appliquées
Les règles marquées (choix) ne figuraient pas dans les interfaces : à confirmer avec le groupe.

| Domaine | Règle |
|---|---|
| Comptes | Email et matricule uniques, mot de passe haché |
| Accès | Consultation : administrateur, étudiant ou encadrant du stage ; compte actif (choix) |
| Stage | Date de fin après la date de début (choix) |
| Stage | Un encadrant est requis pour démarrer (choix) |
| Stage | Un seul stage en cours par étudiant |
| Stage | Un stage terminé ou annulé n'est plus modifiable (choix) |
| Enseignant | Désactivation refusée s'il a des stages en attente ou en cours (choix) |
| Étape | A_FAIRE ou A_CORRIGER, puis EN_COURS, EN_ATTENTE, VALIDEE ; stage en cours requis (choix) |
| Réunion | Planifiée dans le futur (choix) ; seule une réunion PLANIFIEE est modifiable |
| Avancement, livrable | Déposés par l'étudiant du stage, stage en cours (choix) |
| Livrable | Description ou lien obligatoire (choix) |
| Observation | Par l'encadrant, stage non annulé (choix) |

## Limites et intégration

La création et la modification des comptes sont volontairement séparées dans les
services: une modification générale ne reçoit pas de nouveau mot de passe et conserve
le hash existant. Les contrôleurs devront fournir l'identité depuis la session ou le
mécanisme d'authentification retenu, puis traduire les quatre exceptions métier.
Il n'existe pas de réactivation dans les 85 signatures demandées. Les colonnes
`version` de `Stage`, `Etape` et `Reunion` protègent les mises à jour concurrentes;
une base existante doit être migrée avant de passer en validation stricte.

Le fuseau métier est `Africa/Tunis` dans Spring Boot, Hibernate et Docker. Les tests
rapides utilisent H2. Le test `StageConcurrencyMysqlTest`, marqué `mysql`, utilise
Testcontainers et ne s'exécute que lorsque Docker est disponible. Testcontainers
1.21.4 est fixé dans Maven pour rester compatible avec le moteur Docker 29.6.1.

Les classes de test dédiées ajoutées sont `ReunionServiceTest`, `AvancementServiceTest`,
`LivrableServiceTest`, `ObservationServiceTest`, `EtapeServiceTest` et
`StatistiqueServiceTest`. `RepositoryTest` couvre désormais l'héritage JOINED, les
unicités, les associations, les recherches, les tris, la pagination et les entités
de suivi. `EtapeTransactionTest` vérifie le rollback JPA après un échec suivant le
`saveAndFlush` de l'étape.

## Validation Docker du 17/12/2026

`docker compose config --quiet` et `docker compose up --build -d` ont réussi avec des
variables locales de validation non écrites dans le dépôt. MySQL 8.4.13 est
`healthy` sur `127.0.0.1:3309`; l'application est `running` sur 8080 et se connecte
à MySQL. Les logs confirment les 10 repositories, Hikari, Hibernate, Tomcat et
`Started GestionStagesApplication`, sans erreur Hibernate/JPA bloquante.

L'inspection de `information_schema` confirme les 11 tables `administrateur`,
`avancement`, `enseignant`, `entreprise`, `etape`, `etudiant`, `livrable`,
`observation`, `reunion`, `stage`, `utilisateur`, ainsi que les 15 clés étrangères
attendues. Les clés primaires sont présentes sur chaque table; les contraintes
d'unicité de l'email utilisateur et du matricule étudiant sont également créées.
