# Suivi d'avancement : membre 3

| Étape | Contenu | État |
|---|---|---|
| 1 à 4.6 | Projet, entités, repositories, interfaces | VERIFIEE STATIQUEMENT |
| 5.1 | Exceptions métier | TERMINEE |
| 5.2 | Service entreprise | VERIFIEE PAR TESTS |
| 5.3 | Services étudiant et enseignant | VERIFIEE PAR TESTS |
| 5.4 | Service stage | VERIFIEE PAR TESTS |
| 5.5 | Services de suivi pédagogique | VERIFIEE PAR TESTS |
| 5.6 | Service statistiques | VERIFIEE PAR TESTS |
| 6 | Tests unitaires, persistance H2 et rollback | TERMINEE, 96 tests réussis |
| 6 bis | Concurrence MySQL/Testcontainers | TERMINEE, 1 test MySQL réussi |
| 7 | Docker | TERMINEE, build et démarrage vérifiés |
| 8 | Audit | TERMINE, 23 points recontrôlés |
| 9 | Documentation | TERMINEE (diagramme, modèle relationnel, règles, partie) |

Validation finale effectuée : aucune action technique restante dans le périmètre du
membre 3. Les contrôleurs, DTO, frontend et JWT restent hors périmètre.

Contrôle réel effectué le 17/12/2026 : Docker Engine 29.6.1 et Docker Compose
v5.1.4 sont disponibles. La correction locale de session Windows a supprimé les
guillemets parasites de `PATH`, défini `git` et `DOCKER_HOST` sans modifier les
variables globales. Testcontainers 1.21.4 est utilisé pour l'API Docker 29.6.1.

`mvn clean test -Ptests-mysql` : 1 test, 0 échec, 0 erreur, avec MySQL 8.4.13 dans
Testcontainers. Deux transactions ont tenté de démarrer deux stages du même étudiant;
une seule transition a réussi, l'autre a été refusée par la règle de stage déjà en
cours, et un seul stage `EN_COURS` a été constaté.

`mvn clean test` : 96 tests distincts, 0 échec, 0 erreur, 0 test ignoré. Les 61 tests
existants restent réussis; 35 tests ont été ajoutés pour les six services, la
persistance et le rollback transactionnel. `docker compose config --quiet` et
`docker compose up --build -d` réussissent. Les conteneurs `miniprojet-mysql-1` et
`miniprojet-app-1` sont actifs; MySQL est `healthy`, l'application est connectée à
MySQL, détecte 10 repositories, initialise Tomcat sur 8080 et journalise
`Started GestionStagesApplication`. L'inspection SQL confirme 11 tables d'entités et
15 clés étrangères.

La syntaxe PlantUML a été relue et les cardinalités comparées aux annotations JPA;
aucun générateur `plantuml` ou `dot` n'est installé localement, donc aucun SVG n'a
été généré automatiquement.
