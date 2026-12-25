// Pages de l'enseignant et de l'étudiant : l'API /moi ne renvoie que leurs propres données.
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Entete, Statut } from '../composants/Affichage.jsx';
import { Pastilles } from '../composants/Filtres.jsx';
import Liste from '../composants/ListePaginee.jsx';
import { useSession } from '../contextes/SessionContext.jsx';
import { dateHeure } from '../utils/format.js';
import { options } from '../utils/referentiel.js';
import { COLONNES_STAGE as C } from './colonnesStage.jsx';

export function MesStages() {
    const enseignant = useSession().utilisateur.role === 'ENSEIGNANT';
    const [statut, setStatut] = useState('');
    return (
        <>
            <Entete titre={enseignant ? 'Stages encadrés' : 'Mes stages'}
                    sousTitre="Ouvrez un stage pour consulter ses étapes, réunions, livrables et observations." />
            <div className="filtres">
                <Pastilles libelle="Filtrer par statut" valeur={statut} changer={setStatut}
                           options={[{ valeur: '', texte: 'Tous' }, ...options('statutsStage')]} />
            </div>
            <Liste chemin="/moi/stages" parametres={{ statut }}
                   colonnes={[C.sujet, enseignant ? C.etudiant : C.encadrant, C.entreprise, C.type, C.periode, C.statut]}
                   messageVide={enseignant ? 'Aucun stage ne vous est affecté pour ce filtre.'
                       : 'Vous n\'avez pas de stage pour ce filtre.'} />
        </>
    );
}

const COLONNES_ETUDIANT = [
    { titre: 'Matricule', valeur: (e) => e.matricule },
    { titre: 'Nom', valeur: (e) => `${e.prenom} ${e.nom}` },
    { titre: 'Email', valeur: (e) => <a href={'mailto:' + e.email}>{e.email}</a> },
    { titre: 'Spécialité', valeur: (e) => e.specialite },
    { titre: 'Niveau', valeur: (e) => e.niveau }
];

export const MesEtudiants = () => (
    <>
        <Entete titre="Mes étudiants" sousTitre="Étudiants dont vous encadrez au moins un stage." />
        <Liste chemin="/moi/etudiants" colonnes={COLONNES_ETUDIANT} messageVide="Aucun étudiant ne vous est affecté." />
    </>
);

const COLONNES_REUNION = [
    { titre: 'Date', valeur: (r) => dateHeure(r.dateHeure) },
    { titre: 'Objet', valeur: (r) => r.objet },
    { titre: 'Étudiant', valeur: (r) => r.etudiant.libelle },
    { titre: 'Stage', valeur: (r) => <Link to={'/stages/' + r.stageId}>{r.sujetStage}</Link> },
    { titre: 'Lieu', valeur: (r) => r.lieu },
    { titre: 'Statut', valeur: (r) => <Statut code={r.statut} /> }
];

export const MesReunions = () => (
    <>
        <Entete titre="Réunions" sousTitre="Toutes les réunions des stages que vous encadrez." />
        <Liste chemin="/moi/reunions" colonnes={COLONNES_REUNION}
               messageVide="Aucune réunion. Ouvrez un stage pour en planifier une." />
    </>
);
