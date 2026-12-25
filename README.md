# GestionStages

Backend académique de gestion et de suivi des stages universitaires. Le projet modélise les étudiants, enseignants, administrateurs et entreprises, ainsi que le cycle de vie des stages et leur suivi pédagogique.

## Fonctionnalités

- Gestion des comptes étudiants et enseignants, avec hachage BCrypt des mots de passe.
- Gestion des stages, affectation d'un encadrant et contrôle des transitions de statut.
- Suivi des étapes, réunions, avancements, livrables et observations.
- Contrôles d'accès dans les services métier et statistiques de suivi.

## Technologies et architecture

Java 17, Spring Boot 3.5.7, Spring Data JPA, Hibernate, MySQL, Maven, Jakarta Validation et BCrypt. Les tests utilisent Spring Boot Test, H2 et Testcontainers pour MySQL. L'interface CSR utilise React et Vite (dossier `frontend`). Docker et Docker Compose permettent de lancer l'application et la base.

Sous `src/main/java/tn/iit/gestionstages/`, les packages sont organisés ainsi

- `model` contient les entités et énumérations.
- `repository` contient les interfaces Spring Data.
- `service` et `service/impl` contiennent les contrats et règles métier.
- `rest` contient les contrôleurs REST et `dto` les objets échangés en JSON.
- `securite` contrôle la session et les rôles de l'API.
- `exception` et `config` regroupent les exceptions et la configuration.

Les sous-types d'Utilisateur sont Étudiant, Enseignant et Administrateur, avec une stratégie d'héritage JOINED. Un stage appartient à un étudiant et une entreprise et peut avoir un enseignant encadrant. Les étapes, réunions, avancements, livrables et observations sont liés au stage. Le détail des relations figure dans [le modèle relationnel](docs/modele-relationnel.md).

## Prérequis

Installer Java 17, Maven 3.9 ou compatible et Node.js 22.12 ou plus récent. Pour un lancement local, disposer d'un serveur MySQL accessible. Docker avec Compose est nécessaire pour le lancement conteneurisé et les tests MySQL.

## Lancement local

Créer la base `gestion_stages` et configurer un compte MySQL autorisé à y accéder. Dans un terminal PowerShell, définir les variables de connexion puis lancer Maven

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3308/gestion_stages?serverTimezone=Africa%2FTunis"
$env:DB_USERNAME = "votre_utilisateur"
$env:DB_PASSWORD = Read-Host "Mot de passe MySQL"
npm --prefix frontend ci
npm --prefix frontend run build
mvn spring-boot:run
```

Adapter l'adresse et le port à votre installation. Par défaut, Hibernate met à jour le schéma au démarrage. L'application écoute sur le port 8080.

## Docker Compose

Copier `.env.example` vers `.env` et remplacer les valeurs d'exemple par des mots de passe locaux. Le fichier `.env` est ignoré par Git.

```powershell
Copy-Item .env.example .env
docker compose config --quiet
docker compose up --build -d
docker compose ps
docker compose logs app mysql
```

Le port MySQL publié par défaut est 3309. Les variables `MYSQL_HOST_PORT` et `APP_PORT` permettent de modifier les ports hôtes. Pour arrêter les services en conservant les données, utiliser `docker compose down`.

## Tests

```powershell
mvn clean test
mvn clean test -Ptests-mysql
```

La première commande exécute la suite ordinaire. Le profil `tests-mysql` lance les tests marqués MySQL avec Testcontainers et nécessite un moteur Docker accessible.

## État actuel

Le dépôt contient les modèles, repositories, services, l'API REST sous `/api`, l'interface CSR sous http://localhost:8080/app et les tests. Les pages Thymeleaf (SSR) restent à intégrer : la racine HTTP peut donc répondre 404.

Le profil `demo` charge des comptes et un stage fictifs. Voir [la partie membre 2](docs/PARTIE-MEMBRE2.md) pour les comptes, les points d'accès et les choix de conception.

Consulter [les règles métier](docs/regles-metier.md) et [le suivi de la partie membre 3](docs/PARTIE-MEMBRE3.md) pour les choix et limites d'intégration.
