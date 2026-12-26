// Gestion des étudiants, des enseignants et des entreprises : même écran, décrit par une configuration.
import { Briefcase, Pencil, Plus, Trash2, UserX } from 'lucide-react';
import { useState } from 'react';
import { api } from '../api/api.js';
import { Entete } from '../composants/Affichage.jsx';
import { BoutonConfirmation, BoutonFormulaire } from '../composants/Boutons.jsx';
import Fenetre from '../composants/Fenetre.jsx';
import { Recherche } from '../composants/Filtres.jsx';
import Liste from '../composants/ListePaginee.jsx';
import { COLONNES_STAGE as C } from './colonnesStage.jsx';

const nomComplet = (e) => `${e.prenom} ${e.nom}`;

const COLONNE_COMPTE = {
    titre: 'Compte',
    valeur: (e) => <span className={'statut ' + (e.actif ? 'statut-valide' : 'statut-annule')}>
        {e.actif ? 'Actif' : 'Désactivé'}</span>
};

// Le mot de passe n'est demandé qu'à la création : l'API l'ignore en modification
const champsCompte = (e) => [
    { nom: 'nom', libelle: 'Nom', requis: true, max: 100, valeur: e?.nom },
    { nom: 'prenom', libelle: 'Prénom', requis: true, max: 100, valeur: e?.prenom },
    { nom: 'email', libelle: 'Email', type: 'email', requis: true, max: 150, valeur: e?.email },
    ...(e ? [] : [{ nom: 'motDePasse', libelle: 'Mot de passe initial', type: 'password', requis: true,
        aide: '8 caractères au minimum', autocomplete: 'new-password' }])
];

const champTelephone = (e) => ({ nom: 'telephone', libelle: 'Téléphone', type: 'tel', max: 20, valeur: e?.telephone });

const ETUDIANTS = {
    titre: 'Étudiants', sousTitre: 'Comptes des étudiants en stage.', chemin: '/etudiants', ajout: 'Ajouter un étudiant', edition: 'Modifier l\'étudiant',
    recherche: 'Nom, prénom ou matricule', aucun: 'Aucun étudiant trouvé.', compte: true, nom: nomComplet,
    colonnes: [
        { titre: 'Matricule', valeur: (e) => e.matricule },
        { titre: 'Nom', valeur: nomComplet },
        { titre: 'Spécialité', valeur: (e) => e.specialite },
        { titre: 'Niveau', valeur: (e) => e.niveau },
        COLONNE_COMPTE
    ],
    champs: (e) => [...champsCompte(e),
        { nom: 'matricule', libelle: 'Matricule', requis: true, max: 30, valeur: e?.matricule },
        { nom: 'specialite', libelle: 'Spécialité', requis: true, max: 100, valeur: e?.specialite },
        { nom: 'niveau', libelle: 'Niveau', requis: true, max: 100, valeur: e?.niveau },
        champTelephone(e)]
};

const ENSEIGNANTS = {
    titre: 'Enseignants', sousTitre: 'Comptes des enseignants encadrants.', chemin: '/enseignants', ajout: 'Ajouter un enseignant', edition: 'Modifier l\'enseignant',
    recherche: 'Nom ou prénom', aucun: 'Aucun enseignant trouvé.', compte: true, nom: nomComplet,
    filtreStages: 'enseignantId', colonnesStages: [C.sujet, C.etudiant, C.entreprise, C.statut],
    colonnes: [
        { titre: 'Nom', valeur: nomComplet },
        { titre: 'Email', valeur: (e) => e.email },
        { titre: 'Grade', valeur: (e) => e.grade },
        { titre: 'Département', valeur: (e) => e.departement },
        COLONNE_COMPTE
    ],
    champs: (e) => [...champsCompte(e),
        { nom: 'grade', libelle: 'Grade', max: 100, valeur: e?.grade },
        { nom: 'departement', libelle: 'Département', requis: true, max: 100, valeur: e?.departement },
        champTelephone(e)]
};

const ENTREPRISES = {
    titre: 'Entreprises', sousTitre: 'Entreprises d\'accueil des stagiaires.', chemin: '/entreprises', ajout: 'Ajouter une entreprise', edition: 'Modifier l\'entreprise',
    recherche: 'Raison sociale', aucun: 'Aucune entreprise trouvée.', compte: false, nom: (e) => e.raisonSociale,
    filtreStages: 'entrepriseId', colonnesStages: [C.sujet, C.etudiant, C.encadrant, C.statut],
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
        { nom: 'email', libelle: 'Email', type: 'email', max: 150, valeur: e?.email },
        champTelephone(e)]
};

// key : React repart d'un écran neuf (recherche vidée) quand on passe d'une page à l'autre
export const Etudiants = () => <Gestion key="etudiants" config={ETUDIANTS} />;
export const Enseignants = () => <Gestion key="enseignants" config={ENSEIGNANTS} />;
export const Entreprises = () => <Gestion key="entreprises" config={ENTREPRISES} />;

function Gestion({ config }) {
    const [motCle, setMotCle] = useState('');
    const [version, setVersion] = useState(0);
    // Entreprise ou enseignant dont on affiche les stages
    const [stagesDe, setStagesDe] = useState(null);
    const recharger = () => setVersion((v) => v + 1);
    const { chemin } = config;

    const colonneActions = {
        titre: 'Actions', classe: 'actions',
        valeur: (e) => (
            <div className="actions">
                {config.filtreStages && (
                    <button type="button" className="bouton" onClick={() => setStagesDe(e)}>
                        <Briefcase className="icone" />Stages
                    </button>
                )}
                <BoutonFormulaire titre={config.edition} champs={() => config.champs(e)} libelleAction="Enregistrer"
                                  succes="Modification enregistrée" Icone={Pencil}
                                  envoyer={async (donnees) => { await api.put(`${chemin}/${e.id}`, donnees); recharger(); }}>
                    Modifier
                </BoutonFormulaire>
                {config.compte && e.actif && (
                    <BoutonConfirmation titre="Désactiver ce compte ?" libelleAction="Désactiver"
                                        texte={`${config.nom(e)} ne pourra plus se connecter. Son historique est conservé. `
                                            + 'La réactivation n\'est pas disponible dans l\'application.'}
                                        succes="Compte désactivé" Icone={UserX}
                                        action={async () => { await api.patch(`${chemin}/${e.id}/desactivation`); recharger(); }}>
                        Désactiver
                    </BoutonConfirmation>
                )}
                <BoutonConfirmation titre="Supprimer définitivement ?" libelleAction="Supprimer" classe="danger" Icone={Trash2}
                                    texte={`${config.nom(e)} sera supprimé de la base.`} succes="Suppression effectuée"
                                    action={async () => { await api.supprimer(`${chemin}/${e.id}`); recharger(); }}>
                    Supprimer
                </BoutonConfirmation>
            </div>
        )
    };

    return (
        <>
            <Entete titre={config.titre} sousTitre={config.sousTitre}>
                <BoutonFormulaire titre={config.ajout} champs={() => config.champs()} libelleAction="Enregistrer"
                                  classe="principal" Icone={Plus} succes="Ajout enregistré"
                                  envoyer={async (donnees) => { await api.post(chemin, donnees); recharger(); }}>
                    {config.ajout}
                </BoutonFormulaire>
            </Entete>
            <div className="filtres"><Recherche libelle={config.recherche} rechercher={setMotCle} /></div>
            <Liste chemin={chemin} parametres={{ mc: motCle }} version={version}
                   colonnes={[...config.colonnes, colonneActions]} messageVide={config.aucun} />
            {stagesDe && (
                <Fenetre titre={'Stages : ' + config.nom(stagesDe)} fermer={() => setStagesDe(null)}>
                    <Liste chemin="/stages" parametres={{ [config.filtreStages]: stagesDe.id }}
                           colonnes={config.colonnesStages} messageVide="Aucun stage." />
                </Fenetre>
            )}
        </>
    );
}
