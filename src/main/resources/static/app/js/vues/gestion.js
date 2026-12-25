// Gestion des étudiants, des enseignants et des entreprises : même écran, décrit par une configuration.
import { api } from '../api.js';
import { h, bouton, champRecherche, confirmer, entete, formulaire, listePaginee, notifier } from '../ui.js';

const etat = (compte) => h('span', { class: 'statut ' + (compte.actif ? 'statut-valide' : 'statut-annule') },
    compte.actif ? 'Actif' : 'Désactivé');

const identite = (e) => [
    { nom: 'nom', libelle: 'Nom', requis: true, max: 100, valeur: e?.nom },
    { nom: 'prenom', libelle: 'Prénom', requis: true, max: 100, valeur: e?.prenom },
    { nom: 'email', libelle: 'Email', type: 'email', requis: true, max: 150, valeur: e?.email },
    // Le mot de passe n'est demandé qu'à la création : l'API l'ignore en modification
    !e && { nom: 'motDePasse', libelle: 'Mot de passe initial', type: 'password', requis: true,
        aide: '8 caractères au minimum', autocomplete: 'new-password' }
].filter(Boolean);

const telephone = (e) => ({ nom: 'telephone', libelle: 'Téléphone', type: 'tel', max: 20, valeur: e?.telephone });

export const vueEtudiants = () => ecran({
    titre: 'Étudiants', chemin: '/etudiants', ajout: 'Ajouter un étudiant', edition: 'Modifier l\'étudiant',
    recherche: 'Nom, prénom ou matricule', aucun: 'Aucun étudiant trouvé.', compte: true,
    nom: (e) => `${e.prenom} ${e.nom}`,
    colonnes: [
        { titre: 'Matricule', valeur: (e) => e.matricule },
        { titre: 'Nom', valeur: (e) => `${e.prenom} ${e.nom}` },
        { titre: 'Spécialité', valeur: (e) => e.specialite },
        { titre: 'Niveau', valeur: (e) => e.niveau },
        { titre: 'Compte', valeur: etat }
    ],
    champs: (e) => [...identite(e),
        { nom: 'matricule', libelle: 'Matricule', requis: true, max: 30, valeur: e?.matricule },
        { nom: 'specialite', libelle: 'Spécialité', requis: true, max: 100, valeur: e?.specialite },
        { nom: 'niveau', libelle: 'Niveau', requis: true, max: 100, valeur: e?.niveau }, telephone(e)]
});

export const vueEnseignants = () => ecran({
    titre: 'Enseignants', chemin: '/enseignants', ajout: 'Ajouter un enseignant', edition: 'Modifier l\'enseignant',
    recherche: 'Nom ou prénom', aucun: 'Aucun enseignant trouvé.', compte: true,
    nom: (e) => `${e.prenom} ${e.nom}`,
    colonnes: [
        { titre: 'Nom', valeur: (e) => `${e.prenom} ${e.nom}` },
        { titre: 'Email', valeur: (e) => e.email },
        { titre: 'Grade', valeur: (e) => e.grade },
        { titre: 'Département', valeur: (e) => e.departement },
        { titre: 'Compte', valeur: etat }
    ],
    champs: (e) => [...identite(e),
        { nom: 'grade', libelle: 'Grade', max: 100, valeur: e?.grade },
        { nom: 'departement', libelle: 'Département', requis: true, max: 100, valeur: e?.departement }, telephone(e)]
});

export const vueEntreprises = () => ecran({
    titre: 'Entreprises', chemin: '/entreprises', ajout: 'Ajouter une entreprise', edition: 'Modifier l\'entreprise',
    recherche: 'Raison sociale', aucun: 'Aucune entreprise trouvée.', compte: false,
    nom: (e) => e.raisonSociale,
    colonnes: [
        { titre: 'Raison sociale', valeur: (e) => e.raisonSociale },
        { titre: 'Secteur', valeur: (e) => e.secteurActivite },
        { titre: 'Email', valeur: (e) => e.email },
        { titre: 'Adresse', valeur: (e) => e.adresse }
    ],
    champs: (e) => [
        { nom: 'raisonSociale', libelle: 'Raison sociale', requis: true, max: 150, valeur: e?.raisonSociale },
        { nom: 'secteurActivite', libelle: 'Secteur d\'activité', max: 100, valeur: e?.secteurActivite },
        { nom: 'adresse', libelle: 'Adresse', max: 255, valeur: e?.adresse },
        { nom: 'email', libelle: 'Email', type: 'email', max: 150, valeur: e?.email }, telephone(e)]
});

function ecran(config) {
    let motCle = '';
    const actions = {
        titre: 'Actions', classe: 'actions',
        valeur: (e) => h('div', { class: 'actions' },
            bouton('Modifier', () => editer(e)),
            config.compte && e.actif && bouton('Désactiver', () => desactiver(e)),
            bouton('Supprimer', () => supprimer(e), 'danger'))
    };
    const liste = listePaginee(config.chemin, [...config.colonnes, actions], config.aucun, () => ({ mc: motCle }));

    function editer(e) {
        formulaire(e ? config.edition : config.ajout, config.champs(e), 'Enregistrer', async (donnees) => {
            await (e ? api.put(`${config.chemin}/${e.id}`, donnees) : api.post(config.chemin, donnees));
            notifier('Enregistrement effectué');
            liste.charger();
        });
    }

    function desactiver(e) {
        confirmer('Désactiver ce compte ?',
            `${config.nom(e)} ne pourra plus se connecter. Son historique est conservé. ` +
            'La réactivation n\'est pas disponible dans l\'application.',
            'Désactiver', async () => {
                await api.patch(`${config.chemin}/${e.id}/desactivation`);
                notifier('Compte désactivé');
                liste.charger();
            });
    }

    function supprimer(e) {
        confirmer('Supprimer définitivement ?', `${config.nom(e)} sera supprimé de la base.`, 'Supprimer', async () => {
            await api.supprimer(`${config.chemin}/${e.id}`);
            notifier('Suppression effectuée');
            liste.charger();
        });
    }

    return [
        entete(config.titre, bouton(config.ajout, () => editer(null), 'principal')),
        h('div', { class: 'filtres' }, champRecherche(config.recherche, (texte) => {
            motCle = texte;
            liste.charger(0);
        })),
        liste.element
    ];
}
