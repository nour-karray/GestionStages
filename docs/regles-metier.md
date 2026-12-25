# Règles métier et preuves de test

Les résultats ci-dessous correspondent à l'exécution réelle de `mvn clean test` du
17/12/2026. La suite contient 95 tests, sans échec, erreur ni test ignoré. Les noms
de méthodes sont ceux présents dans les classes de test du dépôt.

| N° | Règle | Service / méthode | Classe et méthode de test | Résultat |
|---:|---|---|---|---|
| 1 | Champs obligatoires et identifiants valides | Tous / contrôles communs | `EntrepriseServiceTest.consultationInexistanteEtEntreesInvalides`, `EtudiantServiceTest.refuseLesIdentifiantsInvalidesSansToucherLaBase` | Réussi |
| 2 | Email et matricule normalisés et uniques | `EtudiantService`, `EnseignantService` / création | `EtudiantServiceTest.refuseUnEmailDejaUtilise`, `EtudiantServiceTest.refuseUnMatriculeDuplique`, `EtudiantServiceTest.normaliseEmailEtMatriculeAvantLesControlesDUnicite`, `RepositoryTest.imposeUniciteGlobaleEmailEtMatricule` | Réussi |
| 3 | BCrypt uniquement à la création | Services comptes / création | `EtudiantServiceTest.hacheLeMotDePasse`, `EnseignantServiceTest.hacheLeMotDePasseEtNormaliseLEmail` | Réussi |
| 4 | Modification sans perte du hash, identité ni associations | Services comptes / modification | `EtudiantServiceTest.conserveLeHashLorsDeLaModification`, `EtudiantServiceTest.accepteUneModificationSansMotDePasse`, `EnseignantServiceTest.conserveLeHashLorsDeLaModification` | Réussi |
| 5 | Un étudiant désactivé ne reçoit pas de stage ouvert | `StageService` / ajout et affectation | `StageServiceTest.refuseDeCreerUnStagePourUnEtudiantDesactive`, `StageServiceTest.refuseDAffecterUnEncadrantQuandLEtudiantEstDesactive` | Réussi |
| 6 | Un seul stage `EN_COURS` par étudiant | `StageService.demarrerStage` | `StageServiceTest.refuseUnDoubleDemarrageDuMemeEtudiant`, `StageConcurrencyMysqlTest.unSeulStageDemarreQuandDeuxDemandesSontSimultanees` | Réussi, dont MySQL réel |
| 7 | Un stage clos ne reçoit plus d'écriture pédagogique | Services de suivi / écritures | `LivrableServiceTest.refuseEtapeEtrangereEtEtudiantOuStageInvalide`, `AvancementServiceTest.refuseEtudiantNonProprietaireDesactiveEtStageClos`, `ObservationServiceTest.refuseCommentaireAbsentEnseignantNonAffecteDesactiveOuStageClos`, `EtapeServiceTest.refuseModificationValideeOuEnAttenteEtStageClos` | Réussi |
| 8 | Les réunions planifiées sont annulées à la clôture | `StageService.terminerStage`, `annulerStage` | `StageServiceTest.termineUnStageEnAnnulantSesReunionsPlanifieesDansLaMemeTransaction`, `StageServiceTest.annuleUnStageEnAttenteEtSesReunionsPlanifiees` | Réussi |
| 9 | L'auteur d'une observation est conservé | `ObservationService.ajouterObservation` | `ObservationServiceTest.refuseEtapeDunAutreStageEtConserveAuteur`, `RepositoryTest.persisteSuiviEtVerifieOrdresDernierAvancementEtEtapesValidees` | Réussi |
| 10 | Les livrables acceptent seulement HTTP/HTTPS avec hôte | `LivrableService.deposerLivrable` | `LivrableServiceTest.accepteDescriptionLienEtEtapeFacultative`, `LivrableServiceTest.refuseSansContenuEtLiensDangereux` | Réussi |
| 11 | Une étape soumise ou validée n'est plus modifiable | `EtapeService.modifierEtape` | `EtapeServiceTest.refuseModificationValideeOuEnAttenteEtStageClos` | Réussi |
| 12 | Demander une correction est atomique | `EtapeService.demanderCorrection` | `EtapeTransactionTest.annuleLeStatutDeLEtapeSiObservationEchoueApresFlush`, `EtapeServiceTest.demandeCorrectionCreeObservationEtExigeCommentaire` | Réussi, rollback JPA vérifié |
| 13 | Les statistiques incluent les comptes désactivés | `StatistiqueService.compterEtudiants`, `compterEnseignants` | `StatistiqueServiceTest.compteLesTotauxYComprisComptesDesactives` | Réussi |
| 14 | Pagination valide et tris déterministes | Tous / méthodes de consultation | `EtudiantServiceTest.refuseUnePaginationIncorrecte`, `ReunionServiceTest.consulteEtPagine`, `RepositoryTest.filtreStatutTypePaginationEtStagesSansEncadrant` | Réussi |

La réactivation n'est pas exposée dans les 85 signatures publiques : cette décision
reste documentée. Aucun contrôleur, DTO, frontend ou JWT n'appartient à cette partie.
