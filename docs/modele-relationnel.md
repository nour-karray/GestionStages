# Modèle relationnel détaillé

Le schéma ci-dessous est dérivé des annotations JPA et confronté au schéma MySQL
Docker généré le 17/12/2026. `AUTO_INCREMENT` correspond à `GenerationType.IDENTITY`.
Les validations de format, d'URL, de dates et de transitions restent des règles Java;
elles ne sont pas toutes des contraintes SQL.

## Tables

### utilisateur

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant commun des utilisateurs |
| nom | VARCHAR | 100 | Non | Non | — | Non | Non | — | Nom |
| prenom | VARCHAR | 100 | Non | Non | — | Non | Non | — | Prénom |
| email | VARCHAR | 150 | Non | Non | — | Non | Oui | — | Adresse de connexion globale |
| mot_de_passe | VARCHAR | 255 | Non | Non | — | Non | Non | — | Hash BCrypt |
| actif | BIT | 1 | Non | Non | — | Non | Non | — | Compte actif ou désactivé |

### administrateur

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Oui | utilisateur.id | Non | Oui | — | Identifiant hérité JOINED |
| fonction | VARCHAR | 100 | Non | Non | — | Oui | Non | — | Fonction administrative |

### etudiant

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Oui | utilisateur.id | Non | Oui | — | Identifiant hérité JOINED |
| matricule | VARCHAR | 30 | Non | Non | — | Non | Oui | — | Matricule étudiant global |
| specialite | VARCHAR | 100 | Non | Non | — | Non | Non | — | Spécialité |
| niveau | VARCHAR | 100 | Non | Non | — | Non | Non | — | Niveau universitaire |
| telephone | VARCHAR | 20 | Non | Non | — | Oui | Non | — | Téléphone |

### enseignant

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Oui | utilisateur.id | Non | Oui | — | Identifiant hérité JOINED |
| grade | VARCHAR | 100 | Non | Non | — | Oui | Non | — | Grade |
| departement | VARCHAR | 100 | Non | Non | — | Non | Non | — | Département |
| telephone | VARCHAR | 20 | Non | Non | — | Oui | Non | — | Téléphone |

### entreprise

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| raison_sociale | VARCHAR | 150 | Non | Non | — | Non | Non | — | Nom légal |
| adresse | VARCHAR | 255 | Non | Non | — | Oui | Non | — | Adresse |
| email | VARCHAR | 150 | Non | Non | — | Oui | Non | — | Contact |
| telephone | VARCHAR | 20 | Non | Non | — | Oui | Non | — | Téléphone |
| secteur_activite | VARCHAR | 100 | Non | Non | — | Oui | Non | — | Secteur |

### stage

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| sujet | VARCHAR | 255 | Non | Non | — | Non | Non | — | Sujet |
| description | TEXT | — | Non | Non | — | Oui | Non | — | Description |
| date_debut | DATE | — | Non | Non | — | Non | Non | — | Début |
| date_fin | DATE | — | Non | Non | — | Non | Non | — | Fin |
| type_stage | ENUM | 3 valeurs | Non | Non | — | Non | Non | — | INITIATION, PERFECTIONNEMENT, PFE |
| statut | ENUM | 4 valeurs | Non | Non | — | Non | Non | — | EN_ATTENTE, EN_COURS, TERMINE, ANNULE |
| version | BIGINT | — | Non | Non | — | Non | Non | 0 | Verrouillage optimiste |
| etudiant_id | BIGINT | — | Non | Oui | etudiant.id | Non | Non | — | Étudiant propriétaire |
| entreprise_id | BIGINT | — | Non | Oui | entreprise.id | Non | Non | — | Entreprise d'accueil |
| enseignant_id | BIGINT | — | Non | Oui | enseignant.id | Oui | Non | — | Encadrant facultatif à la création |

### reunion

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| objet | VARCHAR | 200 | Non | Non | — | Non | Non | — | Objet |
| date_heure | DATETIME | 6 | Non | Non | — | Non | Non | — | Date et heure |
| lieu | VARCHAR | 500 | Non | Non | — | Oui | Non | — | Lieu |
| compte_rendu | TEXT | — | Non | Non | — | Oui | Non | — | Compte rendu |
| statut | ENUM | 3 valeurs | Non | Non | — | Non | Non | — | PLANIFIEE, REALISEE, ANNULEE |
| version | BIGINT | — | Non | Non | — | Non | Non | 0 | Verrouillage optimiste |
| stage_id | BIGINT | — | Non | Oui | stage.id | Non | Non | — | Stage concerné |

### avancement

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| description | TEXT | — | Non | Non | — | Non | Non | — | Déclaration |
| pourcentage | INT | — | Non | Non | — | Non | Non | — | Progression 0 à 100 |
| date_declaration | DATETIME | 6 | Non | Non | — | Non | Non | — | Date générée à l'insertion |
| stage_id | BIGINT | — | Non | Oui | stage.id | Non | Non | — | Stage suivi |

### livrable

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| titre | VARCHAR | 200 | Non | Non | — | Non | Non | — | Titre |
| description | TEXT | — | Non | Non | — | Oui | Non | — | Contenu descriptif |
| lien | VARCHAR | 2048 | Non | Non | — | Oui | Non | — | URL HTTP/HTTPS validée en Java |
| date_depot | DATETIME | 6 | Non | Non | — | Non | Non | — | Date générée |
| stage_id | BIGINT | — | Non | Oui | stage.id | Non | Non | — | Stage |
| etape_id | BIGINT | — | Non | Oui | etape.id | Oui | Non | — | Étape facultative |

### observation

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| commentaire | TEXT | — | Non | Non | — | Non | Non | — | Retour obligatoire |
| recommandation | TEXT | — | Non | Non | — | Oui | Non | — | Conseil facultatif |
| date_creation | DATETIME | 6 | Non | Non | — | Non | Non | — | Date générée |
| stage_id | BIGINT | — | Non | Oui | stage.id | Non | Non | — | Stage |
| enseignant_id | BIGINT | — | Non | Oui | enseignant.id | Non | Non | — | Auteur historique obligatoire |
| etape_id | BIGINT | — | Non | Oui | etape.id | Oui | Non | — | Étape facultative |

### etape

| Colonne | Type SQL | Taille | PK | FK | Référencée | Nullable | Unique | Défaut | Description métier |
|---|---|---:|:---:|:---:|---|:---:|:---:|---|---|
| id | BIGINT | — | Oui | Non | — | Non | Oui | AUTO_INCREMENT | Identifiant |
| titre | VARCHAR | 200 | Non | Non | — | Non | Non | — | Titre |
| description | TEXT | — | Non | Non | — | Oui | Non | — | Description |
| date_echeance | DATE | — | Non | Non | — | Oui | Non | — | Échéance |
| statut | ENUM | 5 valeurs | Non | Non | — | Non | Non | — | A_FAIRE, EN_COURS, EN_ATTENTE, VALIDEE, A_CORRIGER |
| date_validation | DATETIME | 6 | Non | Non | — | Oui | Non | — | Date de validation |
| version | BIGINT | — | Non | Non | — | Non | Non | 0 | Verrouillage optimiste |
| stage_id | BIGINT | — | Non | Oui | stage.id | Non | Non | — | Stage |
| valide_par_id | BIGINT | — | Non | Oui | enseignant.id | Oui | Non | — | Validateur facultatif |

## Clés étrangères

Les 15 contraintes réellement générées sont :

1. `administrateur.id -> utilisateur.id`
2. `etudiant.id -> utilisateur.id`
3. `enseignant.id -> utilisateur.id`
4. `stage.etudiant_id -> etudiant.id`
5. `stage.entreprise_id -> entreprise.id`
6. `stage.enseignant_id -> enseignant.id`
7. `reunion.stage_id -> stage.id`
8. `avancement.stage_id -> stage.id`
9. `livrable.stage_id -> stage.id`
10. `livrable.etape_id -> etape.id`
11. `observation.stage_id -> stage.id`
12. `observation.enseignant_id -> enseignant.id`
13. `observation.etape_id -> etape.id`
14. `etape.stage_id -> stage.id`
15. `etape.valide_par_id -> enseignant.id`

## JOINED et contraintes Java

Avec `@Inheritance(strategy = JOINED)`, `utilisateur` stocke les attributs communs
et chaque sous-type stocke uniquement ses attributs propres avec le même identifiant,
qui est simultanément PK et FK vers `utilisateur`.

La base applique les `NOT NULL`, longueurs, unicités email/matricule, valeurs enum,
le contrôle SQL `pourcentage BETWEEN 0 AND 100` et les 15 références. Les règles de
propriété, d'accès, de dates, d'URL, de transitions et « un seul stage EN_COURS par
étudiant » sont contrôlées par les services Java et ne sont pas des contraintes SQL
déclarées dans ce modèle.
