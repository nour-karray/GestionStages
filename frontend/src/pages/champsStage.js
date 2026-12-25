import { api } from '../api/api.js';
import { options, TYPES_STAGE } from '../utils/format.js';

const CHOISIR = { valeur: '', texte: 'Choisir…' };

// Champs du formulaire de stage ; sans argument, pour une création
export async function champsStage(stage) {
    const entreprises = await api.tout('/entreprises');
    // L'étudiant est choisi à la création uniquement ; un compte désactivé serait refusé par l'API
    const etudiants = stage ? [] : (await api.tout('/etudiants')).filter((e) => e.actif);
    const champEtudiant = {
        nom: 'etudiantId', libelle: 'Étudiant', type: 'select', requis: true,
        options: [CHOISIR, ...etudiants.map((e) => ({ valeur: e.id, texte: `${e.prenom} ${e.nom} (${e.matricule})` }))]
    };
    return [
        { nom: 'sujet', libelle: 'Sujet', requis: true, max: 255, valeur: stage?.sujet },
        { nom: 'description', libelle: 'Description', type: 'textarea', valeur: stage?.description },
        ...(stage ? [] : [champEtudiant]),
        { nom: 'entrepriseId', libelle: 'Entreprise', type: 'select', requis: true, valeur: stage?.entreprise.id,
            options: [CHOISIR, ...entreprises.map((e) => ({ valeur: e.id, texte: e.raisonSociale }))] },
        { nom: 'typeStage', libelle: 'Type', type: 'select', requis: true, valeur: stage?.typeStage ?? 'PFE',
            options: options(TYPES_STAGE) },
        { nom: 'dateDebut', libelle: 'Date de début', type: 'date', requis: true, valeur: stage?.dateDebut },
        { nom: 'dateFin', libelle: 'Date de fin', type: 'date', requis: true, valeur: stage?.dateFin }
    ];
}

export async function champsAffectation(stage) {
    const enseignants = (await api.tout('/enseignants', { actifs: true }))
        .filter((e) => e.id !== stage.enseignant?.id);
    return [{
        nom: 'enseignantId', libelle: 'Enseignant', type: 'select', requis: true,
        options: [CHOISIR, ...enseignants.map((e) => ({ valeur: e.id, texte: `${e.prenom} ${e.nom} (${e.departement})` }))]
    }];
}
